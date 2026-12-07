# Gyakori kérdések

### Miért nem a matematikai műveleti sorrend szerint számol a program?

A program a Windows Számológép *Standard* üzemmódját követi, amely a hagyományos zsebszámológépekhez
hasonlóan minden műveletet azonnal, a beírás sorrendjében hajt végre. Így minden lépés után látható a
részeredmény. Részletesen: [A végrehajtás sorrendje](04-szamok-bevitele-es-alapmuveletek.md#a-vegrehajtas-sorrendje).

### Miért eredményez `0`-t a `50` `%`?

A százalékgombnak csak egy megkezdett művelet mellett van értelme, mert ilyenkor tudja, minek a
százalékát kell kiszámolnia. Művelet nélkül az eredmény `0`, ahogy a Windows Számológépben is.
Részletesen: [Százalékszámítás](05-fuggvenyek-es-szazalekszamitas.md#szazalekszamitas).

### Mi a különbség a C és a CE gomb között?

A **CE** (*Clear entry*) csak az éppen beírt számot törli, így egy elgépelt szám kijavítható a
megkezdett számítás elvesztése nélkül. A **C** (*Clear*) mindent töröl, és új számítást kezd. A
memóriát és az előzményeket egyik sem törli.

### Hány értéket tárolhatok a memóriában?

Gyakorlatilag korlátlan számút: minden **MS** egy új értéket tesz a lista tetejére. Az **M+**, az
**M−** és az **MR** mindig a legfelső (legutóbbi) értékkel dolgozik, a többi a memórialistából
(**M∨**) hívható vissza.

### Megmaradnak-e az adataim a program bezárása után?

Nem. A memória, az előzmények és a visszavonási lépések csak a program futása alatt léteznek.

### Át lehet-e állítani a programot magyar nyelvűre?

A kezelőfelület feliratai (súgószövegek, menüpontok, hibaüzenetek) jelenleg csak angolul érhetők el. A
számok formátuma viszont magyar: tizedesvessző és szóközzel tagolt ezres csoportok.

### Hogyan tudok egy eredményt átmásolni egy másik programba?

A program jelenleg nem támogatja a vágólap használatát. Az eredményt kézzel kell átírni. Ehhez
hasznos lehet a *Mindig felül* funkció, amellyel a számológép a másik program ablaka fölött marad.

### Miért jelenik meg `0,6666666666666667` a `2` `÷` `3` eredményeként, ha a pontos érték végtelen tizedes tört?

A kijelzőn legfeljebb 16 értékes jegy fér el, ezért a program kerekít. A belső számítások ennél
pontosabbak (34 jegy), így a kerekítés a további számításokat nem rontja el: a `2` `÷` `3` `×` `3` `=`
eredménye pontosan `2`.

### Van-e tudományos vagy programozói üzemmód?

Nincs. A program kizárólag a *Standard* üzemmódot valósítja meg.

### Lehet-e nagyobbra húzni az ablakot?

Igen. Az ablak nagyítható, a gombok ilyenkor arányosan megnőnek. A kezdeti méretnél kisebbre azonban
nem lehet összehúzni.
