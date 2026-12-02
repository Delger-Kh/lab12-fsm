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
