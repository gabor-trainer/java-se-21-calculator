# Visszavonás és ismétlés

A program minden módosítást megjegyez, így bármelyik lépés visszavonható. Ez nemcsak a beírt
számokra és a műveletekre vonatkozik, hanem a memória és az előzmények változásaira is.

## Használat

| Művelet | Billentyű | Menüpont | Hatás |
|---|---|---|---|
| Visszavonás | <kbd>Ctrl</kbd>+<kbd>Z</kbd> | *Undo* | Visszaállítja a legutóbbi módosítás előtti állapotot. |
| Ismétlés | <kbd>Ctrl</kbd>+<kbd>Y</kbd> | *Redo* | Újra végrehajtja a legutóbb visszavont módosítást. |

A két művelet a fejléc bal szélén lévő **menü gombbal** (☰) megnyitható menüből is elérhető. A
menüpontok mellett szürkén a billentyűparancsuk látható. A nem használható menüpont halványan jelenik
meg. Például indításkor még nincs mit visszavonni, és ismételni is csak visszavonás után lehet.

![A menü a visszavonással és az ismétléssel](../kepek/menu.png)

Egy menüpont kiválasztásakor a menü bezárul, és a program végrehajtja a műveletet.

## Mit lehet visszavonni?

Minden olyan gombnyomást, amely megváltoztatta a számológép állapotát, például:

- számjegyek és a tizedesvessző beírását, a törlést (**⌫**, **CE**, **C**);
- a műveleteket, a függvényeket és az **=** megnyomását;
- a memóriaműveleteket (**MS**, **M+**, **M−**, **MC**), a teljes memória törlését is;
- az előzmények törlését;
- egy előzmény- vagy memóriabejegyzés visszahívását.

A visszavonás a teljes állapotot állítja vissza: a kijelzőt, a kifejezéssort, a megkezdett műveletet,
a memóriát és az előzményeket is.

**Nem** vonhatók vissza azok a lépések, amelyek nem a számítást érintik: a panelek megnyitása és
bezárása, valamint a *Mindig felül* be- és kikapcsolása. A hatás nélküli gombnyomások (például egy
17. számjegy beírása vagy a **⌫** egy már nulla értékű kijelzőn) nem számítanak külön lépésnek, így
nem kell őket egyenként visszavonni.

## Korlátok

- A program a **legutóbbi 100** lépést jegyzi meg, ennél régebbre nem lehet visszalépni.
- Ha egy visszavonás után új módosítást végez, a visszavont lépések már nem ismételhetők meg.
- A program bezárásakor a visszavonási előzmények elvesznek.

## Példa

| Lépés | Gombnyomás | Kijelző | Memória |
|---|---|---|---|
| 1. | `42` **MS** | `42` | 42 |
| 2. | **MC** (véletlenül) | `42` | üres |
| 3. | <kbd>Ctrl</kbd>+<kbd>Z</kbd> | `42` | 42 |
| 4. | <kbd>Ctrl</kbd>+<kbd>Y</kbd> | `42` | üres |
