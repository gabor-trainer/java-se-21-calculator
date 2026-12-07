# Függvények és százalékszámítás

## Egyváltozós függvények

A billentyűzet második sorában és bal alsó sarkában található gombok mindig a **kijelzőn látható
számra** hatnak, és azonnal kiszámolják az eredményt.

| Gomb | Billentyű | Függvény | Megjelenés a kifejezéssorban | Példa |
|---|---|---|---|---|
| **¹⁄ₓ** | <kbd>R</kbd> | reciprok (1 osztva a számmal) | `1/(4)` | `4` → `0,25` |
| **x²** | <kbd>Q</kbd> | négyzetre emelés | `sqr(3)` | `3` → `9` |
| **²√x** | <kbd>@</kbd> | négyzetgyök | `√(9)` | `9` → `3` |
| **+/−** | <kbd>F9</kbd> | előjelváltás | `negate(8)` | `8` → `-8` |

A függvények a kifejezéssorban az angol rövidítésükkel jelennek meg: a `sqr` a *square* (négyzet), a
`negate` pedig a *negation* (ellentett) rövidítése.

### Függvény egy megkezdett műveleten belül

Ha egy művelet már folyamatban van, a függvény a **második számra** hat. A kifejezéssor mutatja,
pontosan mi történt:

| Gombnyomások | Kifejezéssor | Kijelző |
|---|---|---|
| `5` `+` `3` **x²** | `5 + sqr(3)` | `9` |
| `=` | `5 + sqr(3) =` | `14` |

A függvények egymásba is ágyazhatók. Az `5` `+` `3` **x²** **²√x** gombnyomások után a kifejezéssorban
`5 + √(sqr(3))`, a kijelzőn `3` látható.

![Egymásba ágyazott függvények a kifejezéssorban](../kepek/fuggveny-a-kifejezessorban.png)

Ha a műveleti gomb után nem ír be második számot, a függvény az első számra hat, és az eredmény lesz a
második szám. A `9` `+` **²√x** `=` gombnyomások eredménye például `9 + √(9) =`, vagyis `12`.

### Az előjelváltás különlegessége

A **+/−** gomb beírás közben **a beírt szám előjelét fordítja meg**, és nem jelenik meg a
kifejezéssorban. Így negatív számot úgy lehet beírni, hogy beírja a számot, majd megnyomja a **+/−**
gombot (`1,5` **+/−** → `-1,5`). A nullának nincs előjele, rá a gombnak nincs hatása.

Ha a kijelzőn egy számítás eredménye látható, a **+/−** függvényként működik, és a kifejezéssorban
`negate(…)` alakban jelenik meg.

### Hibás bemenetek

| Helyzet | Üzenet |
|---|---|
| A nulla reciproka (**¹⁄ₓ** a `0`-ra) | *Cannot divide by zero* |
| Negatív szám négyzetgyöke | *Invalid input* |
| Túl nagy eredmény (például sokszori négyzetre emelés) | *Overflow* |

Az üzenetek jelentését és a teendőket a [11. fejezet](11-hibauzenetek-es-hibaelharitas.md) írja le.

## Százalékszámítás

A **%** gomb (billentyű: <kbd>%</kbd>) hatása attól függ, hogy milyen művelet van folyamatban. A
gomb a kijelzőn látható számot alakítja át, a számítást pedig az **=** gombbal kell befejezni.

| Folyamatban lévő művelet | A **%** hatása | Példa | Eredmény |
|---|---|---|---|
| összeadás vagy kivonás | Az első szám ennyi százalékát számolja ki. | `200` `+` `10` `%` `=` | `220` (a 200 10%-a 20) |
| szorzás vagy osztás | A számot elosztja százzal. | `200` `×` `10` `%` `=` | `20` (200 × 0,1) |
| nincs folyamatban művelet | Az eredmény `0`. | `50` `%` | `0` |

A **%** megnyomása után a kijelzőn és a kifejezéssorban már az átszámított érték látható. A
`200` `+` `10` `%` gombnyomások után például a kifejezéssorban `200 + 20`, a kijelzőn `20` áll.

### Gyakorlati példák

**Áfa hozzáadása:** egy 15 000 forintos nettó árhoz a 27%-os áfa hozzáadása:

```text
15000  +  27  %  =       →  19 050
```

**Kedvezmény levonása:** egy 15 000 forintos termék ára 20%-os kedvezménnyel:

```text
15000  −  20  %  =       →  12 000
```

**Egy szám adott százaléka:** mennyi 8500-nak a 12%-a?

```text
8500  ×  12  %  =        →  1 020
```

> **Tipp:** Ha önmagában csak egy szám századrészére van szüksége, ossza el százzal: `50` `÷` `100` `=`.
