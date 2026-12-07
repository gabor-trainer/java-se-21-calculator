# Memória

A memóriában számokat lehet félretenni, hogy később újra felhasználhassa őket. A program memóriája
nem egyetlen rekesz, hanem egy **lista**: tetszőleges számú érték tárolható benne. A legutóbb tárolt
érték mindig a lista tetején áll.

## A memóriagombok

A memóriagombok a kijelző alatti sorban találhatók.

| Gomb | Billentyű | Angol név | Hatás |
|---|---|---|---|
| **MC** | <kbd>Ctrl</kbd>+<kbd>L</kbd> | *Clear all memory* | Törli a memória összes értékét. |
| **MR** | <kbd>Ctrl</kbd>+<kbd>R</kbd> | *Memory recall* | A legutóbb tárolt értéket a kijelzőre hozza. |
| **M+** | <kbd>Ctrl</kbd>+<kbd>P</kbd> | *Memory add* | A kijelzőn látható számot hozzáadja a legutóbb tárolt értékhez. |
| **M−** | <kbd>Ctrl</kbd>+<kbd>Q</kbd> | *Memory subtract* | A kijelzőn látható számot levonja a legutóbb tárolt értékből. |
| **MS** | <kbd>Ctrl</kbd>+<kbd>M</kbd> | *Memory store* | A kijelzőn látható számot új értékként a memória tetejére teszi. |
| **M∨** | – | *Memory* | Megnyitja vagy bezárja a memórialistát. |

További tudnivalók:

- Ha a memória üres, az **M+** a kijelzőn látható számot, az **M−** pedig annak ellentettjét tárolja
  el új értékként.
- Az **MC**, az **MR** és az **M∨** gomb csak akkor használható, ha a memóriában van érték.
- Egy memóriaművelet után beírt számjegy **új számot** kezd, nem a kijelzőn lévőt folytatja.
- A memória tartalmát a **C** és a **CE** gomb nem törli, de a program bezárásakor elvész.
- Hibaüzenet megjelenésekor a memóriagombok le vannak tiltva.

## A memórialista

A memóriasor jobb szélén lévő **M∨** gomb megnyitja a memórialistát, amely a billentyűzet helyén jelenik
meg. A lista a tárolt értékeket mutatja, a legutóbbival kezdve.

![A memórialista három tárolt értékkel](../kepek/memorialista.png)

A fenti képen látható állapot a következő gombnyomásokkal jött létre:

| Gombnyomások | Memória tartalma (felülről lefelé) |
|---|---|
| `25` **MS** | 25 |
| `100` **MS** | 100, 25 |
| `42` **MS** | 42, 100, 25 |
| `8` **M+** | 50, 100, 25 |

A listában:

- **egy értékre kattintva** az érték a kijelzőre kerül, a lista pedig bezárul. Így nem csak a
  legutóbbi, hanem bármelyik tárolt érték visszahívható;
- a jobb alsó sarokban lévő **kuka ikonnal** (*Clear all memory*) a teljes memória törölhető;
- ha a memória üres, a *There's nothing saved in memory* (a memória üres) felirat jelenik meg.

A listát az **M∨** gomb ismételt megnyomásával vagy az <kbd>Esc</kbd> billentyűvel lehet bezárni. A
lista akkor is bezárul, ha a memória kiürül, vagy hibaüzenet jelenik meg.

## Példa: részösszegek gyűjtése

Egy bevásárlás végösszegét szeretnénk kiszámolni, miközben az egyes tételek darabszámmal szorzott
árát külön-külön számoljuk ki:

| Lépés | Gombnyomások | Kijelző | Memória |
|---|---|---|---|
| 1. tétel: 3 db × 450 Ft | `3` `×` `450` `=` **M+** | `1 350` | 1 350 |
| 2. tétel: 2 db × 1 290 Ft | `2` `×` `1290` `=` **M+** | `2 580` | 3 930 |
| Visszáru: 1 db × 450 Ft | `450` **M−** | `450` | 3 480 |
| Végösszeg | **MR** | `3 480` | 3 480 |

## Hiba memóriaművelet közben

Ha egy **M+** vagy **M−** művelet eredménye túl nagy lenne, az *Overflow* hibaüzenet jelenik meg, és a
memória tartalma **változatlan** marad.
