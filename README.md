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
