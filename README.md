# Лаборатори №12: Загварт суурилсан тест ба мини model checker

**F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)**

| | |
|---|---|
| **Овог нэр** | З.Жаргалмаа |
| **Оюутны код** | B232270005 |

### Ажлын орчин (`java -version`, `mvn -version`)

```
openjdk version "17.0.21.0.3" 2026-10-24
OpenJDK Runtime Environment (build 17.0.21.0.3+1-1-24.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.0.3+1-1-24.04.1-Ubuntu, mixed mode, sharing)
[1mApache Maven 3.8.7[m
Maven home: /usr/share/maven
Java version: 17.0.21.0.3, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.6.87.2-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

---

## A. Бохь зарагч машины FSM (Mermaid)

Төлөвүүд: `IDLE` (зоосгүй), `READY` (зоос орсон), `SOLD_OUT` (бохь дууссан).
Шилжилт: эхлэлийн 2 + 13 (IDLE 4, READY 5, SOLD_OUT 4). Хэлбэр: `event [guard] / activity (буцаах утга)`.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    %% IDLE (4)
    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n (true)

    %% READY (5)
    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n) [n > 0] / gumballs+=n (true)

    %% SOLD_OUT (4)
    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n (true)
```

Дурын төлөвт `refill(n)` [n <= 0] → өөрчлөлтгүй (false). Энэ шилжилтийг доорх хүснэгтэд нэг мөрөөр тэмдэглэсэн.

---

## B. Шилжилтийн 100% хамралттай тестүүд

Тест файл: `src/test/java/mn/edu/must/sqat/GumballMachineTest.java`. Шилжилт бүрд нэг тусдаа тест бичсэн. Тест бүр зорилтот төлөвт хүргэх богино бэлтгэл хийгээд event-ийг дуудаж, дараа нь очих төлөв, буцаах утга, үлдэгдэл/`dispensed`-ийг assert хийнэ.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| S1 | [*] | new(n) | n > 0 | IDLE | `s1_init_positive_goesToIdle` |
| S2 | [*] | new(n) | n == 0 | SOLD_OUT | `s2_init_zero_goesToSoldOut` |
| 1 | IDLE | insertCoin | — | READY | `t1_idle_insertCoin_toReady` |
| 2 | IDLE | ejectCoin | — | IDLE | `t2_idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | — | IDLE | `t3_idle_turnCrank_ignored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `t4_idle_refill_staysIdle` |
| 5 | READY | insertCoin | — | READY | `t5_ready_insertCoin_ignored` |
| 6 | READY | ejectCoin | — | IDLE | `t6_ready_ejectCoin_toIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `t7_ready_turnCrank_manyLeft_toIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `t8_ready_turnCrank_lastOne_toSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `t9_ready_refill_staysReady` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT | `t10_soldOut_insertCoin_ignored` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `t11_soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT | `t12_soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `t13_soldOut_refill_toIdle` |
| — | дурын | refill(n) | n <= 0 | өөрчлөлтгүй | `t14_any_refillNonPositive_ignored` |

**Үр дүн** (`results/mvn-test-B.txt`): `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0` → **BUILD SUCCESS**. Бүх тест ногоон гарсан тул алдаа энэ шатанд илрээгүй.

**Юу батлав / юу батлаж чадахгүй:** Эдгээр тест FSM-ийн шилжилт бүр дор хаяж нэг удаа ажиллаж байгааг баталсан. Мөн очих төлөв, буцаах утга, бохины үлдэгдэл, `dispensed` тоолуур спецификацид нийцэж байгааг харуулсан. Гэвч шилжилт бүрийг зөвхөн нэг бэлтгэлтэй, нэг удаа шалгадаг, мөн зөвхөн assert хийсэн талбаруудыг хардаг. Тиймээс шилжилтүүдийн дарааллаас үүсэх эсвэл шалгаагүй талбарт (`hasCoin`) нуугдсан алдааг эдгээр тест батлах боломжгүй. «100% шилжилтийн хамралт» нь «алдаагүй» гэсэн үг биш.

---

## C. Мини bounded model checker

Checker файл: `src/test/java/mn/edu/must/sqat/ExplorerTest.java`. Энэ нь JUnit тест хэлбэртэй.

- Event-үүд: `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`. Эхний бохины тоо: `0, 1, 3`.
- Гүнийг 0-ээс 5 хүртэл өсгөж хайна (iterative deepening). Ингэснээр анх олдсон зөрчил нь хамгийн богино сөрөг жишээ болно.
- Дараалал бүрийн дараа I1 (`gumballs >= 0`), I2 (`SOLD_OUT ⇔ gumballs == 0`), I3 (`hasCoin ⇔ READY`) гурван инвариантыг шалгана. Зөрчил олдсон ч хайлтыг зогсоохгүй, бүх зөрчлийг тоолно.
- Нийт дараалал: (4⁰ + 4¹ + … + 4⁵) × 3 = 1365 × 3 = **4095**. Хоосон дарааллыг (эхлэлийн төлөвийг) тоонд оруулсан.

**Үр дүн** (`results/checker-bug.txt`, BUILD FAILURE):

```
Checked executions (depth 0..5, 3 initials): 4095
Violating executions: 196
Shortest counterexample: init=1 seq=[insertCoin, turnCrank] -> I3 (hasCoin <=> READY) [state=SOLD_OUT, hasCoin=true, gumballs=0]
```

**Хамгийн богино сөрөг жишээ:** эхний бохь = **1**, дараалал **[insertCoin, turnCrank]** (2 алхам). Энэ дарааллын дараа машин `state=SOLD_OUT`, `hasCoin=true` төлөвт орж **I3** зөрчигдсөн. Сүүлчийн бохь гарсан ч зоос машинд «үлдсэн» гэсэн үг. Үүний дараа `refill` хийвэл машин `IDLE` төлөвт `hasCoin=true`-тэй болж, зөрчил цааш үргэлжилнэ. 196 зөрчилтэй дараалал гарсны шалтгаан энэ.

**Хэсэг B яагаад алдсан бэ:** `t8_ready_turnCrank_lastOne_toSoldOut` тест яг энэ дарааллыг (`new(1)` → `insertCoin` → `turnCrank`) ажиллуулсан. Гэхдээ зөвхөн `state == SOLD_OUT`, буцаах утга `true`, `gumballs == 0`, `dispensed == 1`-ийг assert хийсэн бөгөөд `hasCoin`-ийг шалгаагүй. Тест алдаатай кодыг ажиллуулсан ч алдааг «хараагүй». Checker харин инвариантыг төлөв бүр дээр, гурван талбарын хоорондын хамаарлаар шалгадаг тул алдааг автоматаар илрүүлсэн.

---

## D. Алдааг засах ба дахин баталгаажуулах

**Алдаа:** `turnCrank()` дотор `hasCoin = false;` мөр зөвхөн `gumballs > 0` салбарт байсан. Сүүлчийн бохь гарч `SOLD_OUT` төлөвт шилжихэд `hasCoin` талбар «мартагдаж» байсан.

**D1: регресс тест (засахаас өмнө).** Сөрөг жишээг энгийн JUnit тест болгосон: `regression_init1_insertCoin_turnCrank_coinCleared`. `results/mvn-test-regression-red.txt` файлд энэ тест улаан гарсан:

```
GumballMachineTest.regression_init1_insertCoin_turnCrank_coinCleared:158 expected: <false> but was: <true>
Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
```

**D2: засвар.** `src/main`-ийг зөвхөн энэ commit-д өөрчилсөн (`git diff Starter HEAD -- src/main`):

```diff
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;            // зоос ямар ч тохиолдолд "идэгдэнэ"
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

**Дахин баталгаажуулалт:**

- `results/checker-clean.txt`: `Checked executions: 4095`, `Violating executions: 0`, `Shortest counterexample: none` → **BUILD SUCCESS**. Гүн 5 хүртэл зөрчил олдоогүй.
- `results/mvn-test-final.txt`: `GumballMachineTest` 17 тест, `ExplorerTest` 1 тест, нийт `Tests run: 18, Failures: 0, Errors: 0, Skipped: 0` → **BUILD SUCCESS**. Регресс тест улаанаас ногоон болсон.

**«Гүн 5-д зөрчилгүй» нь баталгаа мөн үү?** Үгүй. Энэ нь зөвхөн бидний сонгосон 3 эхний утга, 4 event (`refill`-ийг зөвхөн `n = 2`-оор), 5 хүртэлх урттай дарааллын хүрээнд инвариант зөрчигдөхгүйг харуулж байна. Илүү урт дараалал, бусад эхний утга, сөрөг эсвэл маш том `n` (жишээ нь `int` overflow) зэрэг хайлтын хүрээнээс гадуурх тохиолдлыг хамрахгүй. Гэхдээ энэ машины төлөвийн орон зай жижиг. Ихэнх алдаа богино дараалалд илэрдэг («small scope hypothesis») тул энэ үр дүн нь өндөр итгэл өгөх боловч математик баталгаа биш.

---

## Дүгнэлт

Загвараас тест гаргах арга нь FSM-ийн 13 шилжилт тус бүрийг нэрлэж, баримтжуулсан, уншихад ойлгомжтой тест багц өгсөн. Энэ багц буцаах утга, `dispensed` зэрэг тодорхой гаралтыг шалгадаг бөгөөд цаашид регресс хамгаалалт болж үлдэнэ. Гэвч тест зөвхөн бидний урьдчилан бодож assert хийсэн зүйлийг, сонгосон ганц замаар шалгадаг тул 100% шилжилтийн хамралттай байсан ч `hasCoin`-ийн алдааг алдсан. Инвариант шалгалт эсрэгээрээ «юу үргэлж үнэн байх ёстой вэ»-г нэг удаа тодорхойлоод хязгаарын доторх бүх 4095 замаар автоматаар туршсан. Ингэснээр бидний бодоогүй хослолыг олж, хамгийн богино сөрөг жишээг гаргасан. Хоёр арга бие биеэ нөхдөг: checker алдааг олсон, тест түүнийг регресс болгон мөнхөлсөн. TLA+ (TLC model checker) шиг багаж энэ лабын Хэсэг C-г «том» болгоно. Бидний гараар бичсэн 30 мөрийн бүрэн хайлтын оронд TLC төлөвүүдийг давхардалгүй хадгалж (state hashing) илүү том төлөвийн орон зайг судалдаг. Мөн зэрэгцээ олон процесс, «эцэст нь бохь гарна» гэх мэт liveness шинжийг шалгах боломжтой. Түүнчлэн загварыг кодоос тусад нь албан ёсны спецификацаар бичдэг тул Хэсэг A-гийн диаграм зураг байхаа больж, машинаар шалгагдах загвар болно.
