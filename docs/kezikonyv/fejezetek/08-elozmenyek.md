# Előzmények

A program megjegyzi a befejezett számításokat, így később visszanézhetők, és az eredményük újra
felhasználható.

## Mi kerül az előzmények közé?

Minden olyan számítás, amelyet az **=** gombbal zártak le, és amelyben ténylegesen történt művelet.
Az előzmények közé kerül például a `2` `+` `3` `×` `4` `=`, de nem kerül be az, ha egy számot csak
beír, és megnyomja az **=** gombot (`5` `=`), vagy ha a számítás hibával végződik.

A program a **legutóbbi 100** számítást őrzi meg. Egy újabb számításnál a legrégebbi bejegyzés
törlődik. Az előzmények a program bezárásakor elvesznek.

## Az előzmények megnyitása

Az előzményeket a fejléc jobb oldalán lévő **óra ikonnal** vagy a <kbd>Ctrl</kbd>+<kbd>H</kbd>
billentyűkombinációval lehet megnyitni. A lista a billentyűzet helyén jelenik meg, a legutóbbi
számítással kezdve. Minden bejegyzés két sorból áll: felül kis, szürke betűkkel a kifejezés, alatta
nagy betűkkel az eredmény.

![Az előzmények listája három számítással](../kepek/elozmenyek.png)

A fenti képen a következő három számítás látható (alulról felfelé, időrendben):

| Gombnyomások | Kifejezés | Eredmény |
|---|---|---|
| `2` `+` `3` `×` `4` `=` | `5 × 4 =` | `20` |
| `100` `−` `15` `%` `=` | `100 − 15 =` | `85` |
| `1` `÷` `3` `=` | `1 ÷ 3 =` | `0,3333333333333333` |

> **Megjegyzés:** A bejegyzés mindig az utolsó lépést mutatja. Láncolt számításnál (`2 + 3 × 4`) ezért
> a kifejezés `5 × 4 =`, mert a program az összeadást már a szorzás előtt elvégezte.

## Egy korábbi eredmény felhasználása

Kattintson a kívánt bejegyzésre. Az eredmény a kijelzőre kerül, a lista bezárul, és a számot ugyanúgy
lehet tovább használni, mintha most írta volna be: lehet vele műveletet végezni, el lehet tárolni a
memóriában stb.

Egy korábbi eredményt hibaüzenet után is vissza lehet hívni: ilyenkor a hibaüzenet eltűnik, és a
kiválasztott eredmény jelenik meg.

## Az előzmények törlése

A lista jobb alsó sarkában lévő **kuka ikonnal** (*Clear history*) az összes bejegyzés törölhető. Az
üres lista helyén a *There's no history yet* (még nincsenek előzmények) felirat látható.

> **Tipp:** Ha véletlenül törölte az előzményeket, a [visszavonás](09-visszavonas-es-ismetles.md)
> (<kbd>Ctrl</kbd>+<kbd>Z</kbd>) visszaállítja őket.

## Az előzmények bezárása

A listát az óra ikon ismételt megnyomásával, a <kbd>Ctrl</kbd>+<kbd>H</kbd> billentyűkombinációval vagy
az <kbd>Esc</kbd> billentyűvel lehet bezárni.
