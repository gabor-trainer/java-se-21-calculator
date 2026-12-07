# Műszaki adatok

## A program jellemzői

| Jellemző | Érték |
|---|---|
| Program neve | Calculator |
| Verzió | 1.0.0-SNAPSHOT |
| Üzemmód | Standard (normál) |
| Programozási nyelv, felület | Java 21, Swing |
| Futtatható fájl | `calculator-1.0.0-SNAPSHOT.jar` |
| Ablak kezdeti és legkisebb mérete | 320 × 470 képpont (a keret nélkül) |
| Kezelőfelület nyelve | angol |
| Számformátum | magyar (`hu-HU`): tizedesvessző, szóközzel tagolt ezres csoportok |
| Adatmentés | nincs; a program nem ír fájlba |

## Számábrázolás

| Jellemző | Érték |
|---|---|
| Belső számábrázolás | decimális (tízes számrendszerbeli), lebegőpontos kerekítési hibák nélkül |
| Belső pontosság | 34 értékes jegy, kerekítés a legközelebbi páros jegyre („bankári kerekítés”) |
| Megjelenített jegyek száma | legfeljebb 16 értékes jegy, kerekítés felfelé 5-től |
| Beírható jegyek száma | legfeljebb 16 értékes jegy |
| Normálalak | 10¹⁶-tól, illetve 16-nál több tizedesjegy esetén |
| Legnagyobb abszolút érték | 10¹⁰⁰⁰⁰ alatt (felette *Overflow*) |
| Legkisebb nem nulla abszolút érték | 10⁻¹⁰⁰⁰⁰ (alatta nulla) |

## Kapacitások

| Jellemző | Érték |
|---|---|
| Memóriában tárolható értékek | korlátlan (a rendelkezésre álló memóriától függ) |
| Előzmények | a legutóbbi 100 számítás |
| Visszavonási lépések | a legutóbbi 100 módosítás |

## A program előállítása forráskódból

A forráskódból a program a Maven Wrapper segítségével állítható elő. Ehhez csak a Java 21-es vagy újabb
fejlesztői készletére (JDK) van szükség, a Maven az első futtatáskor automatikusan letöltődik.

| Parancs (Windows: `mvnw.cmd`, egyéb rendszeren: `./mvnw`) | Hatás |
|---|---|
| `mvnw.cmd verify` | Fordítás, tesztek futtatása, minőségi ellenőrzések és a `.jar` fájl elkészítése. |
| `mvnw.cmd package` | A `.jar` fájl elkészítése a `target` mappába. |
| `mvnw.cmd compile exec:java` | A program indítása közvetlenül a forráskódból. |

## A kézikönyv előállítása

A kézikönyv forrása Markdown formátumú. A forrás a projekt `docs/kezikonyv` mappájában található,
fejezetenként külön fájlban. A PDF változatot a `docs/tools/pdf` mappában lévő eszköz készíti el.
Ennek leírása a `docs/README.md` fájlban olvasható.
