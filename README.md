# Лаборатори 12. Загварт суурилсан тест ба мини model checker

О. Доржсамбуу · B232270071

```text
> java -version
openjdk version "25.0.2" 2026-01-20 LTS
OpenJDK Runtime Environment Temurin-25.0.2+10 (build 25.0.2+10-LTS)
OpenJDK 64-Bit Server VM Temurin-25.0.2+10 (build 25.0.2+10-LTS, mixed mode, sharing)

> mvn -version
Access is denied.
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: C:\Program Files\Apache\Maven\apache-maven-3.9.16
Java version: 25.0.2, vendor: Eclipse Adoptium, runtime: C:\Users\User\AppData\Local\Programs\Eclipse Adoptium\jdk-25.0.2.10-hotspot
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## A. Бохь зарагч машины төлөвийн диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]
    IDLE --> READY : insertCoin / hasCoin=true, true
    IDLE --> IDLE : ejectCoin / false
    IDLE --> IDLE : turnCrank / false
    IDLE --> IDLE : refill(n) [n > 0] / n-ээр нэмнэ, true
    READY --> READY : insertCoin / нэмэлт зоос буцаана, false
    READY --> IDLE : ejectCoin / hasCoin=false, true
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false, true
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false, true
    READY --> READY : refill(n) [n > 0] / n-ээр нэмнэ, true
    SOLD_OUT --> SOLD_OUT : insertCoin / зоос буцаана, false
    SOLD_OUT --> SOLD_OUT : ejectCoin / false
    SOLD_OUT --> SOLD_OUT : turnCrank / false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / n-ээр нэмнэ, true
```

`refill(n)` нь `n <= 0` үед аль ч төлөвт `false` буцааж, машиныг хэвээр үлдээнэ.

## B. Шилжилтийн тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | JUnit метод |
| --- | --- | --- | --- | --- | --- |
| Э1 | — | constructor | n > 0 | IDLE | `positiveStockStartsIdle` |
| Э2 | — | constructor | n == 0 | SOLD_OUT | `zeroStockStartsSoldOut` |
| 1 | IDLE | insertCoin | — | READY | `idleAcceptsCoin` |
| 2 | IDLE | ejectCoin | — | IDLE | `idleIgnoresEject` |
| 3 | IDLE | turnCrank | — | IDLE | `idleIgnoresCrank` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `idleRefillAddsStock` |
| 5 | READY | insertCoin | — | READY | `readyRejectsExtraCoin` |
| 6 | READY | ejectCoin | — | IDLE | `readyReturnsCoin` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `readyCrankWithStockLeftReturnsToIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `readyCrankWithLastGumballSellsOut` |
| 9 | READY | refill(n) | n > 0 | READY | `readyRefillKeepsReadyState` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT | `soldOutRejectsCoin` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `soldOutIgnoresEject` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT | `soldOutIgnoresCrank` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOutRefillReturnsToIdle` |
| Нэмэлт | Бүх төлөв | refill(n) | n <= 0 | Эх төлөв | `nonPositiveRefillLeavesMachineUnchanged` |

`Tests run: 16, Failures: 0, Errors: 0, Skipped: 0`. Тестүүд хүснэгтийн бүх шилжилтийн сонгосон жишээн дээр очих төлөв, буцаах утга, үлдэгдэл, гаргасан бохины тоог шалгав. Шилжилт тус бүрийн эдгээр шалгалтаар бүх дараалал дахь `hasCoin`-ийн инвариантын талаар дүгнэлт гаргах боломжгүй. [Maven гаралт](results/mvn-test-B.txt)

## C. Хязгаарлагдмал гүнтэй инвариант шалгалт

Checker нь 0, 1, 3 гэсэн гурван эхний нөөцөөс `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` үйлдлүүдийн 0–5 урттай бүх дарааллыг шалгасан. Урт бүрийг өсөх дарааллаар шалгасан тул анхны зөрчил хамгийн богино бөгөөд хайлт түүн дээр зогсоогүй.

```text
Checked sequences: 4095
Violating sequences: 196
Shortest counterexample: initial stock=1, sequence=[insertCoin, turnCrank], violated=[I3]
```

Нэг бохьтой машинд зоос хийгээд бариул эргүүлэхэд машин `SOLD_OUT` болж, `hasCoin` нь `true` хэвээр үлдэнэ. B хэсгийн `readyCrankWithLastGumballSellsOut` тест энэ дарааллыг ашигласан ч `hasCoin`-ийг шалгаагүй тул I3-ын зөрчлийг илрүүлээгүй. [Checker-ийн гаралт](results/checker-bug.txt)

## D. Регрессийн тест ба засвар

`dispensingLastGumballClearsCoin` тест нь нэг бохьтой машинд `insertCoin → turnCrank` үйлдлүүдийг хийж, `hasCoin` нь `false` болсныг шалгана. Засварын өмнө уг assert `expected: <false> but was: <true>` гэсэн шалтгаанаар уналаа. `Tests run: 17, Failures: 1, Errors: 0, Skipped: 0`. [Регрессийн улаан гаралт](results/mvn-test-regression-red.txt)
