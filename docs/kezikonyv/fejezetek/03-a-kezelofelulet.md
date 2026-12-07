# A kezelőfelület

Az ablak felülről lefelé haladva négy részből áll: a **fejlécből**, a **kijelzőből**, a
**memóriasorból** és a **billentyűzetből**. Az alábbi ábrán a számok az egyes elemeket jelölik.

![A kezelőfelület részei](../kepek/kezelofelulet-reszei.png)

| # | Elem | Leírás |
|---|---|---|
| 1 | Menü gomb (☰) | Megnyitja a menüt, amelyben a **visszavonás** (*Undo*) és az **ismétlés** (*Redo*) érhető el. Súgószövege: *Open navigation*. |
| 2 | Üzemmód neve | A *Standard* felirat a számológép üzemmódját jelzi. A program csak ezt az egy üzemmódot ismeri. |
| 3 | Mindig felül gomb | Bekapcsolva az ablak a többi ablak fölött marad. Súgószövege: *Keep on top*. |
| 4 | Előzmények gomb (óra ikon) | Megnyitja vagy bezárja az előzmények listáját. Súgószövege: *Open history flyout (Ctrl+H)*. |
| 5 | Kifejezéssor | Kis, szürke betűkkel mutatja a folyamatban lévő számítást, például `1 234,5 +`. |
| 6 | Fő kijelző | Nagy betűkkel mutatja az éppen beírt számot, a legutóbbi eredményt vagy a hibaüzenetet. |
| 7 | Memóriasor | A memóriagombok: **MC**, **MR**, **M+**, **M−**, **MS**, valamint a memórialista gombja (**M∨**). |
| 8 | Billentyűzet | A számjegyek, a műveleti jelek, a függvények és a törlőgombok. |

## A fejléc

A fejléc bal oldalán a menü gomb, mellette az üzemmód neve és a *Mindig felül* gomb, a jobb szélén
pedig az előzmények gombja látható.

### Mindig felül

A *Standard* felirat melletti gombbal az ablak „mindig felül” helyzetbe kapcsolható. Ilyenkor akkor is
látható marad, ha egy másik alkalmazásra kattint. Ez hasznos, ha például egy táblázatból vagy
weboldalról másol át számokat a számológépbe.

Bekapcsolt állapotban a gomb ikonja megváltozik, súgószövege pedig *Back to full view* (vissza a
normál nézetbe) lesz. Újabb kattintásra az ablak ismét a szokásos módon viselkedik.

> **Megjegyzés:** A Windows Számológéptől eltérően a program ilyenkor nem vált kompakt nézetre:
> az ablak mérete és tartalma változatlan marad.

## A kijelző

A kijelző két sorból áll:

- a felső, **kifejezéssor** mutatja, milyen műveleten dolgozik éppen a számológép, például
  `5 + √(sqr(3))`. Egy számítás befejezése után a teljes kifejezést mutatja egyenlőségjellel,
  például `1 234,5 + 678 =`;
- az alsó, **fő kijelző** mutatja a beírt számot vagy az eredményt.

Ha egy szám vagy hibaüzenet nem fér el a fő kijelzőn, a betűméret automatikusan csökken. Ha a
kifejezéssor túl hosszú, az eleje lemarad, és a helyét három pont (`…`) jelzi, mert mindig a kifejezés
vége, vagyis az éppen szerkesztett rész a fontosabb.

## A billentyűzet

![A billentyűzet egy folyamatban lévő összeadás közben](../kepek/folyamatban-levo-muvelet.png)

A billentyűzet 6 sorban, soronként 4 gombbal helyezkedik el:

| 1. oszlop | 2. oszlop | 3. oszlop | 4. oszlop |
|---|---|---|---|
| **%** – százalék | **CE** – bejegyzés törlése | **C** – teljes törlés | **⌫** – utolsó számjegy törlése |
| **¹⁄ₓ** – reciprok | **x²** – négyzet | **²√x** – négyzetgyök | **÷** – osztás |
| **7** | **8** | **9** | **×** – szorzás |
| **4** | **5** | **6** | **−** – kivonás |
| **1** | **2** | **3** | **+** – összeadás |
| **+/−** – előjelváltás | **0** | **,** – tizedesvessző | **=** – egyenlő |

A gombok színe a szerepüket jelzi:

- a **fehér** gombok a számjegyek, a tizedesvessző és az előjelváltás;
- a **világosszürke** gombok a műveletek, a függvények és a törlőgombok;
- a **kiemelt, sötét türkiz** gomb az egyenlőségjel.

Ha az egérmutatót egy gomb fölé viszi, rövid idő múlva megjelenik a gomb **súgószövege** (angolul),
zárójelben a hozzá tartozó billentyűparanccsal, például *Square root (@)*.

### Letiltott gombok

Egyes gombok bizonyos helyzetekben **szürkén, halványan** jelennek meg. Ezek ilyenkor nem
használhatók, és a billentyűparancsuk sem működik:

- **MC**, **MR** és **M∨** csak akkor használható, ha a memóriában van tárolt érték;
- hibaüzenet megjelenésekor a műveleti és függvénygombok, a tizedesvessző, az előjelváltás és a
  memóriagombok le vannak tiltva. A hiba utáni teendőket a [11. fejezet](11-hibauzenetek-es-hibaelharitas.md)
  írja le.

## Lenyíló panelek

Az előzmények, a memórialista és a menü egy-egy **panelen** jelenik meg, amely ideiglenesen a
billentyűzet helyére kerül. Egyszerre mindig csak egy panel lehet nyitva. A panel bezárható:

- a megnyitó gomb ismételt megnyomásával,
- az <kbd>Esc</kbd> billentyűvel,
- egy listaelem vagy menüpont kiválasztásával: ilyenkor a panel a választás végrehajtása előtt
  automatikusan bezárul.

A billentyűparancsok nyitott panel mellett is működnek, így például számokat akkor is be lehet írni,
amikor az előzmények listája látható.
