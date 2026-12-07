# Hibaüzenetek és hibaelhárítás

## A hibaüzenetek

Ha egy számítás nem végezhető el, a fő kijelzőn az eredmény helyett egy angol nyelvű hibaüzenet
jelenik meg. A kifejezéssorban a hibát okozó kifejezés látható.

![Hibaüzenet nullával való osztás után](../kepek/hibauzenet.png)

| Üzenet | Magyar jelentése | Mikor jelenik meg? | Példa |
|---|---|---|---|
| *Cannot divide by zero* | Nullával nem lehet osztani | Egy nem nulla számot nullával oszt, vagy a nulla reciprokát kéri. | `5` `÷` `0` `=`; `0` **¹⁄ₓ** |
| *Result is undefined* | Az eredmény nem értelmezett | A nullát nullával osztja. | `0` `÷` `0` `=` |
| *Invalid input* | Érvénytelen bemenet | Negatív számból von négyzetgyököt. | `9` **+/−** **²√x** |
| *Overflow* | Túlcsordulás | Az eredmény abszolút értéke eléri a 10¹⁰⁰⁰⁰-t. Ez a memóriaműveleteknél is előfordulhat. | `10` után tizennégyszer **x²** |

## Mi történik hiba esetén?

Amíg a hibaüzenet látható:

- a műveleti és függvénygombok, a **%**, a **+/−**, a tizedesvessző és a memóriagombok **le vannak
  tiltva** (szürkék), és a billentyűparancsuk sem működik;
- a számjegyek, a **CE**, a **C**, az **⌫** és az **=** gomb használható;
- a menü, az előzmények és a *Mindig felül* gomb továbbra is használható;
- a memória és az előzmények tartalma nem változik.

## Továbblépés hiba után

A hibaüzenetből többféleképpen lehet továbblépni:

| Teendő | Eredmény |
|---|---|
| Írjon be egy számjegyet. | A hibaüzenet eltűnik, és új szám beírása kezdődik. |
| Nyomja meg a **C**, **CE**, **⌫** vagy **=** gombot, illetve az <kbd>Esc</kbd>, <kbd>Delete</kbd>, <kbd>Backspace</kbd> vagy <kbd>Enter</kbd> billentyűt. | A számológép alaphelyzetbe áll, a kijelzőn `0` jelenik meg. |
| Válasszon egy bejegyzést az előzmények közül. | A kiválasztott eredmény jelenik meg a kijelzőn. |
| Nyomja meg a <kbd>Ctrl</kbd>+<kbd>Z</kbd> billentyűkombinációt. | Visszaáll a hiba előtti állapot, és a számítás kijavítható. |

> **Tipp:** A legkényelmesebb a <kbd>Ctrl</kbd>+<kbd>Z</kbd>: például egy `5` `÷` `0` `=` után
> visszakapja az `5 ÷ 0` állapotot, és elég a helyes osztót beírnia.

## Hibaelhárítás

| Jelenség | Lehetséges ok | Megoldás |
|---|---|---|
| A program nem indul el, a `java` parancs ismeretlen. | Nincs telepítve Java, vagy nem szerepel az elérési útban (`PATH`). | Telepítsen Java 21-es vagy újabb futtatókörnyezetet, majd nyisson új parancssort. |
| Indításkor `UnsupportedClassVersionError` hibaüzenet jelenik meg. | A telepített Java túl régi. | Telepítsen Java 21-es vagy újabb verziót. Ellenőrzés: `java -version`. |
| A `.jar` fájlra duplán kattintva nem történik semmi, vagy egy tömörítőprogram nyílik meg. | A `.jar` fájltípus nincs a Javához rendelve. | Indítsa a programot parancssorból: `java -jar calculator-1.0.0-SNAPSHOT.jar`. |
| A betűk és ikonok másképp néznek ki, mint a kézikönyv képein. | A *Segoe UI* betűtípus nem érhető el (például nem Windows rendszeren). | Ez nem hiba, a program a rendszer betűtípusával is helyesen működik. |
| Egy gomb szürke, és nem lehet megnyomni. | A gomb az adott helyzetben nem használható (üres memória vagy hibaüzenet). | Lásd: [Letiltott gombok](03-a-kezelofelulet.md#letiltott-gombok). Hiba esetén nyomja meg a **C** gombot. |
| A billentyűzetről nem lehet számokat beírni. | A számológép ablaka nem aktív. | Kattintson a számológép ablakára, majd próbálja újra. |
| A szám nem lesz hosszabb, további számjegyek nem kerülnek be. | Egy szám legfeljebb 16 értékes jegyből állhat. | Ez a program szándékos korlátja. |
| Az eredmény `e` betűt tartalmaz, például `1,e+16`. | A szám normálalakban jelenik meg. | Lásd: [Normálalak](06-a-kijelzo-es-a-szamformatum.md#normalalak-tudomanyos-jeloles). |
| A `2 + 3 × 4` eredménye `20`, nem `14`. | A program azonnali végrehajtással, a beírás sorrendjében számol. | Lásd: [A végrehajtás sorrendje](04-szamok-bevitele-es-alapmuveletek.md#a-vegrehajtas-sorrendje). |
| Újraindítás után eltűnt a memória vagy az előzmények tartalma. | A program semmit sem ment el. | Ez a program szándékos működése. |
