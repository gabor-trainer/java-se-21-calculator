# Bevezetés

A **Calculator** egy asztali számológép-alkalmazás, amely megjelenésében és működésében a Windows 11
beépített Számológépének *Standard* (normál) üzemmódját követi. A program Java nyelven készült, ezért
minden olyan számítógépen fut, amelyen telepítve van a Java 21-es vagy újabb futtatókörnyezete.

Ez a kézikönyv a program használatát mutatja be a hétköznapi felhasználó szemszögéből: hogyan kell
elindítani, mit jelentenek az egyes gombok és kijelzések, hogyan végezhetők el a számítások, és mit
tegyünk, ha a program hibaüzenetet ad.

## A program fő képességei

- **Alapműveletek:** összeadás, kivonás, szorzás és osztás.
- **Függvények:** százalékszámítás, reciprok (1/x), négyzetre emelés (x²), négyzetgyök (√x)
  és előjelváltás (+/−).
- **Windows-szerű azonnali végrehajtás:** a műveletek a beírás sorrendjében hajtódnak végre, az
  egyenlőségjel ismételt megnyomása megismétli az utolsó műveletet.
- **Pontos számolás:** a program belül 34 értékes jeggyel számol, a kijelzőn legfeljebb 16 jegy
  jelenik meg, ezresenként tagolva. A nagyon nagy és nagyon kicsi számokat normálalakban mutatja.
- **Érthető hibaüzenetek:** például nullával való osztás vagy negatív szám gyöke esetén.
- **Memória:** tetszőleges számú érték tárolható, visszahívható, hozzáadható és levonható.
- **Előzmények:** a legutóbbi 100 számítás visszakereshető, az eredményük újra felhasználható.
- **Visszavonás és ismétlés:** minden módosítás visszavonható, beleértve a memória és az előzmények
  változásait is.
- **Mindig felül:** az ablak a többi ablak fölött tartható.
- **Teljes billentyűzetes vezérlés:** minden funkció elérhető billentyűparanccsal is.

## Néhány szó a kezelőfelület nyelvéről

A program kezelőfelülete **angol nyelvű**: a gombok súgószövegei (tooltipjei), a menüpontok és a
hibaüzenetek angolul jelennek meg. A kézikönyv ezeket a feliratokat az eredeti, angol formájukban
idézi, hogy könnyen meg lehessen őket találni a képernyőn, és mindig megadja a magyar jelentésüket is.

A számok megjelenítése ugyanakkor **magyar szokás szerint** történik: a tizedesjel vessző
(például `3,14`), az ezres csoportokat pedig szóköz választja el (például `1 234 567`).

## Jelölések a kézikönyvben

| Jelölés | Jelentés |
|---|---|
| <kbd>Ctrl</kbd>+<kbd>Z</kbd> | Billentyűkombináció: tartsa lenyomva a <kbd>Ctrl</kbd> billentyűt, és közben nyomja meg a <kbd>Z</kbd>-t. |
| **MS** | A program egy gombjának felirata. |
| *Cannot divide by zero* | A program által kiírt (angol nyelvű) szöveg. |
| `1 234,5` | A kijelzőn megjelenő érték. |
| `5` `+` `3` `=` | Gombnyomások sorozata, balról jobbra haladva. |

> **Tipp:** A szürke hátterű, „Tipp” és „Megjegyzés” feliratú keretek hasznos kiegészítő
> információkat tartalmaznak; a program használatához nem feltétlenül szükséges elolvasni őket.

## A kézikönyv felépítése

- A **2. fejezet** a program telepítését és elindítását írja le.
- A **3. fejezet** bemutatja az ablak részeit.
- A **4–6. fejezet** a számítások menetét, a függvényeket és a kijelzés szabályait ismerteti.
- A **7–9. fejezet** a memória, az előzmények, valamint a visszavonás és az ismétlés használatát mutatja be.
- A **10. fejezet** összefoglalja a billentyűparancsokat.
- A **11. fejezet** a hibaüzenetekkel és a hibaelhárítással foglalkozik.
- A **12. fejezet** a gyakori kérdésekre válaszol.
- A **függelékek** a műszaki adatokat és egy szójegyzéket tartalmaznak.
