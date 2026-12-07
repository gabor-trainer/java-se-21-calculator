# Dokumentáció

Ez a mappa a Calculator program magyar nyelvű felhasználói kézikönyvét tartalmazza. A kézikönyv
forrása Markdown, a terjesztett változata PDF.

## Szerkezet

```
docs/
├── README.md                     ez a leírás
├── kezikonyv/                    a kézikönyv forrása
│   ├── kezikonyv.json            címadatok és a fejezetek sorrendje
│   ├── fejezetek/                fejezetenként egy Markdown-fájl (01–12)
│   ├── fuggelekek/               függelékek (A, B)
│   └── kepek/                    képernyőképek
├── tools/
│   ├── pdf/                      PDF-generáló eszköz (Node.js)
│   │   ├── build-pdf.mjs
│   │   ├── kezikonyv.css         nyomtatási stíluslap
│   │   └── package.json
│   └── screenshots/
│       └── CaptureScreenshots.java   képernyőkép-készítő
└── build/                        generált kimenet (nincs verziókezelve)
    └── Calculator-felhasznaloi-kezikonyv.pdf
```

## A PDF előállítása

Szükséges: Node.js 20 vagy újabb, valamint egy Chromium-alapú böngésző (Microsoft Edge vagy Google
Chrome). Az eszköz a szokásos helyeken megkeresi a böngészőt. Ha nem találja, a `BROWSER_PATH`
környezeti változóban adható meg az elérési útja.

```shell
cd docs/tools/pdf
npm install
npm run build
```

Az eredmény: `docs/build/Calculator-felhasznaloi-kezikonyv.pdf`. Mellette a köztes
`docs/build/kezikonyv.html` is megmarad, amely böngészőben megnyitva a PDF oldalképét mutatja.

Az eszköz a következő lépéseket végzi el:

1. A `kezikonyv.json` sorrendjében HTML-lé alakítja a fejezeteket és a függelékeket (`marked`).
2. Számozza a fejezeteket és az ábrákat, horgonyt ad a címsoroknak, és a fejezetek közötti
   `*.md`-hivatkozásokat belső hivatkozásokká alakítja. A hibás hivatkozások miatt a build leáll.
3. Elkészíti a borítót és a tartalomjegyzéket.
4. A Paged.js tördeli az oldalakat: A4-es méret, élőfej a fejezetcímmel, oldalszámok, oldalszámok a
   tartalomjegyzékben.
5. A böngésző PDF-be nyomtat (`playwright-core`). A PDF könyvjelzőket kap, és címkézett (akadálymentes) lesz.

## A képernyőképek frissítése

A `kepek` mappa képeit a `CaptureScreenshots.java` állítja elő a lefordított programból. Az eszköz a
gombok megnyomásával előállítja a kívánt állapotot, majd az ablak tartalmát PNG-képként menti. A
program forráskódját nem módosítja. A projekt gyökérmappájából:

```shell
mvnw.cmd package -DskipTests
java -cp target/calculator-1.0.0-SNAPSHOT.jar docs/tools/screenshots/CaptureScreenshots.java docs/kezikonyv/kepek
```

## Írási szabályok

- Egy fejezet egy fájl, a fájl egyetlen `#` címsorral kezdődik. A fejezetszámot a build adja hozzá,
  ezért a címben nem szerepel.
- A tartalomjegyzékbe a `#` és a `##` címsorok kerülnek be.
- A fejezetek közötti hivatkozás a cél fájljára mutat, szükség esetén horgonnyal együtt, például
  `[Memória](07-memoria.md)` vagy
  `[A végrehajtás sorrendje](04-szamok-bevitele-es-alapmuveletek.md#a-vegrehajtas-sorrendje)`. A
  horgony a címsor ékezet nélküli, kisbetűs, kötőjeles alakja.
- A csak egy képet tartalmazó bekezdésből számozott ábra lesz, az ábraaláírás a kép alternatív szövege.
- A `> **Tipp:**`, `> **Megjegyzés:**` és `> **Fontos:**` kezdetű idézetblokkokból színes keretes
  kiemelés lesz.
- A billentyűket `<kbd>` elem jelöli, a gombnyomás-sorozatokat pedig a `` `5` `+` `3` `=` `` formájú
  kódrészletek.
- A program angol feliratait eredeti formájukban, dőlt betűvel idézzük, és megadjuk a magyar
  jelentésüket is.
