# Лаборатори №12: Загварт суурилсан тест ба мини model checker

**F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)**

- **Овог нэр:** Х.Дэлгэр
- **Оюутны код:** B222270835

### `java -version`

```text
java version "24.0.2" 2025-07-15
Java(TM) SE Runtime Environment (build 24.0.2+12-54)
Java HotSpot(TM) 64-Bit Server VM (build 24.0.2+12-54, mixed mode, sharing)
```

### `mvn -version`

```text
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: C:\tools\apache-maven-3.9.16
Java version: 24.0.2, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-24
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 10", version: "10.0", arch: "amd64", family: "windows"
```

---

## Хэсэг A: FSM (Mermaid)

Диаграмыг `GumballMachine.java`-ийн толгой дахь спецификациас (кодын биеэс биш) гаргасан.
Шошго бүр `event [guard] / activity (буцаах утга)` хэлбэртэй.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    %% IDLE — 4 шилжилт
    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    %% READY — 5 шилжилт
    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    %% SOLD_OUT — 4 шилжилт
    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

Нийт: эхлэлийн 2 + 13 шилжилт (IDLE 4, READY 5, SOLD_OUT 4).
Үүнээс гадна дурын төлөвт `refill(n) [n <= 0]` нь юуг ч өөрчлөхгүй, `false` буцаана — диаграмыг ачаалахгүйн тулд үүнийг Хэсэг B-гийн хүснэгтэд тусдаа мөрөөр тэмдэглэв.

---

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Тест файл: [`src/test/java/mn/edu/must/sqat/GumballMachineTest.java`](src/test/java/mn/edu/must/sqat/GumballMachineTest.java).
Тест бүр: богино бэлтгэл (`idle(n)`, `ready(n)`, `soldOut()`) → нэг event → assert (очих төлөв, буцаах утга, `gumballs`, `dispensed`).

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| E1 | [*] | `new GumballMachine(n)` | `n > 0` | IDLE | `init01_new_withGumballs_goesToIdle` |
| E2 | [*] | `new GumballMachine(n)` | `n == 0` | SOLD_OUT | `init02_new_withZero_goesToSoldOut` |
| 1 | IDLE | `insertCoin` | — | READY | `t01_idle_insertCoin_goesToReady` |
| 2 | IDLE | `ejectCoin` | — | IDLE (false) | `t02_idle_ejectCoin_ignored` |
| 3 | IDLE | `turnCrank` | — | IDLE (false) | `t03_idle_turnCrank_ignored` |
| 4 | IDLE | `refill(n)` | `n > 0` | IDLE | `t04_idle_refillPositive_staysIdle` |
| 5 | READY | `insertCoin` | — | READY (false) | `t05_ready_insertCoin_ignoredExtraCoinReturned` |
| 6 | READY | `ejectCoin` | — | IDLE | `t06_ready_ejectCoin_goesToIdle` |
| 7 | READY | `turnCrank` | `gumballs > 1` | IDLE | `t07_ready_turnCrank_moreThanOne_goesToIdle` |
| 8 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `t08_ready_turnCrank_lastOne_goesToSoldOut` |
| 9 | READY | `refill(n)` | `n > 0` | READY | `t09_ready_refillPositive_staysReady` |
| 10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT (false) | `t10_soldOut_insertCoin_coinReturned` |
| 11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT (false) | `t11_soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT (false) | `t12_soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `t13_soldOut_refillPositive_goesToIdle` |
| + | дурын | `refill(n)` | `n <= 0` | өөрчлөлтгүй (false) | `t14_any_refillNonPositive_noChange` |

**Үр дүн** ([`results/mvn-test-B.txt`](results/mvn-test-B.txt)): `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0` — BUILD SUCCESS
(эхлэлийн 2 + 13 шилжилт + `refill(n <= 0)` 1 = 16 тест).

**Юу баталж байна, юу баталж чадахгүй вэ?**
Эдгээр тест диаграмын шилжилт бүрийг (100% шилжилтийн хамралт) нэг удаа ажиллуулж, тухайн шилжилт зөв төлөвт очиж, зөв утга буцааж, `gumballs`/`dispensed`-ийг зөв өөрчилж буйг баталж байна.
Гэхдээ шилжилт бүрийг ганц тодорхой бэлтгэлээс, ганц алхмаар шалгаж байгаа тул assert хийгээгүй талбар (жишээ нь `hasCoin`) болон шилжилтүүд дараалан явагдахад үүсэх төлөвийн хослолыг шалгахгүй.
Иймд «бүх шилжилт ногоон» гэдэг нь I1–I3 инвариант ямар ч дарааллын дараа үнэн хэвээр байна гэсэн үг БИШ — үүнийг Хэсэг C-ийн checker шалгана.

---

## Хэсэг C: Мини bounded model checker

Checker: [`src/test/java/mn/edu/must/sqat/ExplorerTest.java`](src/test/java/mn/edu/must/sqat/ExplorerTest.java) — JUnit тест (`mvn test`-ээр ажиллана).

- 4 event: `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`; эхний бохь: 0, 1, 3; гүн 0..5.
- Гүн `d`-ийн дараалал бүрийг 0..4^d−1 тоог 4-тын системд задалж үүсгэнэ, ингэснээр дараалал бүр яг нэг удаа гарна.
- Гүнийг 0, 1, 2, … гэж өсгөж хайдаг (iterative deepening) тул анх олдсон зөрчил нь хамгийн богино сөрөг жишээ. Зөрчил олдсон ч хайлт зогсохгүй, бүгдийг тоолно.
- Дараалал бүрийн төгсгөлд I1–I3-ыг шалгана. Дунд алхмын зөрчил алдагдахгүй: дарааллын угтвар бүр өөрөө богино дараалал тул өмнөх гүнд аль хэдийн шалгагдсан.
- Төгсгөлд `assertEquals(0, violations)` — зөрчил байвал тест УНАНА.

**Гаралт** ([`results/checker-bug.txt`](results/checker-bug.txt)) — `BUILD FAILURE`:

```text
[checker] depth 0: 3 sequences checked, 0 violating
[checker] depth 1: 12 sequences checked, 0 violating
[checker] depth 2: 48 sequences checked, 1 violating
[checker] depth 3: 192 sequences checked, 7 violating
[checker] depth 4: 768 sequences checked, 35 violating
[checker] depth 5: 3072 sequences checked, 153 violating
[checker] TOTAL sequences checked: 4095 (4092 without the empty sequence)
[checker] Violating sequences: 196
[checker] Shortest counterexample: start gumballs = 1, sequence = [insertCoin, turnCrank] (length 2), final: state=SOLD_OUT, hasCoin=true, gumballs=0, violated: I3 (hasCoin <=> state == READY)
```

Нийт **4095** дараалал (хоосныг тооцохгүй бол 4092) шалгаж, **196** нь зөрчилтэй.

**Хамгийн богино сөрөг жишээ:** эхний бохь = **1**, дараалал = **`[insertCoin, turnCrank]`** (урт 2).
Үр дүнд `state = SOLD_OUT` боловч `hasCoin = true` үлдэж, **I3** (`hasCoin <=> state == READY`) зөрчигдөв.

**Хэсэг B яагаад алдсан бэ?**
`t08_ready_turnCrank_lastOne_goesToSoldOut` яг энэ дарааллыг (`ready(1)` = бохь 1 + `insertCoin`, дараа нь `turnCrank`) ажиллуулдаг ч төлөв, буцаах утга, `gumballs`, `dispensed`-ийг л assert хийсэн — `hasCoin`-ийг шалгаагүй тул ногоон гарсан.
Өөрөөр хэлбэл шилжилтийн хамралт 100% байсан ч тест «зөв шилжилтийг явсан уу» гэдгийг асууж, «явсны дараа машины БҮХ төлөв инвариантыг хангаж байна уу» гэдгийг асуугаагүй; ганц `assertFalse(m.hasCoin())` нэмсэн бол t08 улаан болох байсан.
Checker харин ямар ч шилжилтэд хамаарахгүйгээр I1–I3-ыг дараалал бүрийн дараа шалгадаг тул тестийн зохиогчийн юуг assert хийхээ мартсанаас үл хамааран алдааг олсон.
Мөн 196 зөрчилтэй дарааллын олонх нь урт (жишээ нь SOLD_OUT болсны дараа `refill(2)` хийхэд IDLE + `hasCoin=true` үлддэг) — алдаа дараагийн шилжилтүүдэд «тархаж» байгааг харуулна.
