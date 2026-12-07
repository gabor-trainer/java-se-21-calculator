# Számok bevitele és alapműveletek

## Számok beírása

A számokat a billentyűzet számjegygombjaival vagy a számítógép billentyűzetével lehet beírni. Mind a
billentyűzet felső számsora, mind a numerikus billentyűzet használható.

- **Tizedesvessző:** a **,** gombbal, illetve a <kbd>,</kbd> vagy a <kbd>.</kbd> billentyűvel lehet
  beírni. A kijelzőn mindig vessző jelenik meg. Ha a szám már tartalmaz tizedesvesszőt, a további
  vesszők nem kerülnek be.
- **Számjegyek száma:** egy szám legfeljebb **16 értékes jegyből** állhat. A további számjegyeket a
  program figyelmen kívül hagyja. A `0,` kezdetű számoknál a bevezető nulla nem számít bele a 16 jegybe.
- **Tagolás beírás közben:** a program már beírás közben ezres csoportokra tagolja a számot, például
  `1 234 567`.
- **Beírás közbeni nullák:** beírás közben a tizedesvessző és a záró nullák megmaradnak (`12,`,
  `1,50`). Ezek csak a számítás után tűnnek el.

> **Tipp:** Ha tizedesvesszővel kezdi a számot, a program automatikusan elé írja a nullát:
> a `,` `5` gombnyomások eredménye `0,5`.

## Javítás és törlés

| Gomb | Billentyű | Hatás |
|---|---|---|
| **⌫** (*Backspace*) | <kbd>Backspace</kbd> | Törli a beírás alatt álló szám utolsó karakterét. Ha minden számjegy elfogy, `0` marad. |
| **CE** (*Clear entry*) | <kbd>Delete</kbd> | Törli az éppen beírt számot, de a megkezdett műveletet megtartja. |
| **C** (*Clear*) | <kbd>Esc</kbd> | Mindent töröl: a beírt számot, a megkezdett műveletet és a kifejezéssort. |

Néhány helyzetben a törlőgombok másképp viselkednek:

- Az **⌫** gomb csak a *beírás alatt álló* számot szerkeszti. Egy függvény eredményét vagy a
  memóriából visszahívott értéket nem lehet jegyenként törölni: ilyenkor a gomb nem csinál semmit.
- Az **=** megnyomása után az **⌫** gomb csak a kifejezéssort törli, az eredmény a kijelzőn marad.
- Az **=** megnyomása után, illetve hibaüzenet esetén a **CE** ugyanúgy mindent töröl, mint a **C**.

> **Megjegyzés:** A **C** és a **CE** a memóriát és az előzményeket **nem** törli. Ezekre külön gombok
> szolgálnak (lásd: [Memória](07-memoria.md) és [Előzmények](08-elozmenyek.md)).

**Példa – elírás javítása a CE gombbal:**

| Gombnyomások | Kifejezéssor | Kijelző |
|---|---|---|
| `5` `+` `3` | `5 +` | `3` |
| **CE** | `5 +` | `0` |
| `4` `=` | `5 + 4 =` | `9` |

## A négy alapművelet

| Gomb | Billentyű | Művelet | Jel a kifejezéssorban |
|---|---|---|---|
| **+** | <kbd>+</kbd> | összeadás | `+` |
| **−** | <kbd>-</kbd> | kivonás | `−` |
| **×** | <kbd>*</kbd> | szorzás | `×` |
| **÷** | <kbd>/</kbd> | osztás | `÷` |
| **=** | <kbd>Enter</kbd> vagy <kbd>=</kbd> | a számítás befejezése | `=` |

Egy egyszerű számítás menete:

1. Írja be az első számot, például `1234,5`.
2. Nyomja meg a műveleti gombot, például a **+** gombot. A kifejezéssorban megjelenik az
   `1 234,5 +`.
3. Írja be a második számot, például `678`.
4. Nyomja meg az **=** gombot. A kifejezéssorban a teljes számítás (`1 234,5 + 678 =`), a kijelzőn
   az eredmény (`1 912,5`) látható.

![Egy befejezett összeadás](../kepek/eredmeny.png)

## A végrehajtás sorrendje

A program – a Windows Számológép *Standard* üzemmódjához hasonlóan – **azonnali végrehajtással**
dolgozik: a műveleteket abban a sorrendben hajtja végre, ahogyan beírták őket. A matematikában
szokásos „szorzás és osztás az összeadás előtt” szabály itt **nem** érvényes.

| Gombnyomások | Eredmény | Magyarázat |
|---|---|---|
| `2` `+` `3` `×` `4` `=` | `20` | Előbb 2 + 3 = 5, majd 5 × 4 = 20. |

Egy újabb műveleti gomb megnyomásakor a program kiszámolja az addigi részeredményt, és megjeleníti a
kijelzőn. A fenti példában a **×** megnyomásakor a kijelzőn már az `5` látható.

> **Tipp:** Ha a hagyományos műveleti sorrend szerint szeretne számolni (például 2 + 3 × 4 = 14),
> végezze el előbb a szorzást, és az eredményhez adja hozzá a többit: `3` `×` `4` `+` `2` `=`.

## Műveleti jel cseréje

Ha rossz műveleti gombot nyomott meg, egyszerűen nyomja meg a helyeset: ha a két műveleti gomb között
nem írt be számot, a program az utolsó műveleti jelet veszi figyelembe.

| Gombnyomások | Eredmény |
|---|---|
| `5` `+` `×` `3` `=` | `15` (a **+** helyett a **×** érvényes) |

## Az egyenlőségjel különleges használata

| Gombnyomások | Kifejezéssor | Eredmény | Magyarázat |
|---|---|---|---|
| `5` `+` `=` | `5 + 5 =` | `10` | Ha a második szám hiányzik, a program az elsőt használja helyette. |
| `2` `+` `3` `=` `=` | `5 + 3 =` | `8` | Az **=** ismételt megnyomása megismétli az utolsó műveletet. |
| `2` `+` `3` `=` `10` `=` | `10 + 3 =` | `13` | Új szám beírása után az **=** az utolsó műveletet az új számon végzi el. |
| `2` `+` `3` `=` `×` `4` `=` | `5 × 4 =` | `20` | Az eredménnyel közvetlenül tovább lehet számolni. |
| `5` `=` | `5 =` | `5` | Művelet nélkül az **=** csak megerősíti a beírt számot. |

> **Tipp:** Az ismételt egyenlőségjel jól használható sorozatokhoz. Például a `1000` `×` `1,05` `=` `=` `=`
> gombnyomások egy 1000 forintos betét értékét mutatják évente 5%-os kamattal: `1 050`, `1 102,5`,
> `1 157,625`.

## Új számítás kezdése

Az **=** megnyomása után beírt szám új számítást kezd: a kijelző tartalma lecserélődik. A teljes
alaphelyzetet a **C** gomb vagy az <kbd>Esc</kbd> billentyű állítja vissza.

Minden befejezett számítás (vagyis minden, az **=** gombbal lezárt művelet) bekerül az
[előzmények](08-elozmenyek.md) közé.
