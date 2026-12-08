package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Хэсэг C: мини bounded model checker (iterative deepening, гүн 0..5). */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIALS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            case 3 -> m.refill(2);
            default -> throw new IllegalArgumentException();
        }
    }

    /** Зөрчигдсөн инвариантын нэр, эсвэл null. */
    static String violated(GumballMachine m) {
        if (!(m.getGumballs() >= 0)) return "I1 (gumballs >= 0)";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0))
            return "I2 (SOLD_OUT <=> gumballs == 0)";
        if (m.hasCoin() != (m.getState() == State.READY))
            return "I3 (hasCoin <=> READY)";
        return null;
    }

    @Test
    void allSequencesUpToDepth5SatisfyInvariants() {
        long checked = 0, violations = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int total = (int) Math.pow(EVENTS.length, depth);
            for (int init : INITIALS) {
                for (int code = 0; code < total; code++) {
                    int[] seq = new int[depth];
                    for (int i = 0, c = code; i < depth; i++, c /= EVENTS.length)
                        seq[i] = c % EVENTS.length;

                    GumballMachine m = new GumballMachine(init);
                    for (int e : seq) apply(m, e);
                    checked++;

                    String bad = violated(m);
                    if (bad != null) {
                        violations++;
                        if (shortest == null) {
                            List<String> names = new ArrayList<>();
                            for (int e : seq) names.add(EVENTS[e]);
                            shortest = "init=" + init + " seq=" + names + " -> " + bad
                                    + " [state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + "]";
                        }
                    }
                }
            }
        }

        System.out.println("Checked executions (depth 0.." + MAX_DEPTH + ", 3 initials): " + checked);
        System.out.println("Violating executions: " + violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));

        assertEquals(4095, checked, "Not all sequences were checked");
        assertEquals(0, violations, "Invariant violated: " + shortest);
    }
}
