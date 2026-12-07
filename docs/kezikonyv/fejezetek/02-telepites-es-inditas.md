# Telepítés és indítás

## Rendszerkövetelmények

| Összetevő | Követelmény |
|---|---|
| Operációs rendszer | Bármely grafikus felületű rendszer, amelyen fut a Java (Windows, macOS, Linux). A program a Windows 11 megjelenését követi, ezért ott mutat a legjobban. |
| Java | Java 21 vagy újabb futtatókörnyezet (JRE vagy JDK). |
| Képernyő | Legalább 320 × 470 képpontnyi szabad terület az ablaknak. |
| Betűtípus | A program a Windows *Segoe UI Variable* vagy *Segoe UI* betűtípusát használja. Ha egyik sem érhető el, a rendszer alapértelmezett betűtípusával jelenik meg. |

A program nem igényel telepítést, nem ír a rendszerleíró adatbázisba, és nem hoz létre fájlokat a
számítógépen.

### A Java ellenőrzése

Nyisson meg egy parancssort (Windows rendszeren például a **Parancssor** vagy a **Terminál**
alkalmazást), és írja be:

```shell
java -version
```

Ha a válasz első sorában legalább a `21`-es főverziószám szerepel (például `openjdk version "21.0.5"`),
a számítógép alkalmas a program futtatására. Ha a parancs ismeretlen, vagy régebbi verziót jelez,
telepítsen egy Java 21-es vagy újabb futtatókörnyezetet (például az Eclipse Temurin disztribúciót).

## A program beszerzése

A program egyetlen futtatható fájlból áll:

```text
calculator-1.0.0-SNAPSHOT.jar
```

Ezt a fájlt általában a rendszergazda vagy a fejlesztő adja át. Ha a program forráskódja áll
rendelkezésre, a fájl a forráskód könyvtárában az alábbi paranccsal állítható elő (lásd még:
[A. függelék](../fuggelekek/a-muszaki-adatok.md)):

```shell
mvnw.cmd package        # Windows
./mvnw package          # macOS és Linux
```

Az elkészült fájl a `target` alkönyvtárba kerül.

## A program indítása

### Indítás dupla kattintással

Ha a számítógépen a `.jar` kiterjesztésű fájlok a Javához vannak rendelve, elegendő duplán kattintani a
`calculator-1.0.0-SNAPSHOT.jar` fájlra.

### Indítás parancssorból

Lépjen be abba a mappába, ahol a fájl található, és adja ki a következő parancsot:

```shell
java -jar calculator-1.0.0-SNAPSHOT.jar
```

### Indítás a forráskódból

Fejlesztői környezetben a program közvetlenül a forráskódból is elindítható:

```shell
mvnw.cmd compile exec:java      # Windows
./mvnw compile exec:java        # macOS és Linux
```

> **Megjegyzés:** Az első indításkor a Maven Wrapper letölti a fordításhoz szükséges eszközöket,
> ezért ehhez internetkapcsolat kell, és a művelet néhány percig is eltarthat.

## Az ablak

Indítás után megjelenik a **Calculator** feliratú ablak a kezdőképernyővel. A kijelzőn `0` látható.

![A program indítás utáni állapota](../kepek/kezdokepernyo.png)

Az ablak a szokásos módon mozgatható, kis méretűvé tehető és bezárható. Az ablak **nagyítható**: ilyenkor
a gombok arányosan megnőnek. A kezdeti méretnél kisebbre viszont nem lehet összehúzni, hogy a
gombok mindig olvashatók maradjanak.

## Kilépés

A programból az ablak jobb felső sarkában lévő bezárás gombbal (×) vagy az <kbd>Alt</kbd>+<kbd>F4</kbd>
billentyűkombinációval lehet kilépni.

> **Fontos:** A program **semmit sem ment el** a kilépéskor. A memóriában tárolt értékek, az előzmények
> és a visszavonási lépések a program bezárásakor elvesznek. Ha egy eredményre később is szüksége van,
> jegyezze fel, mielőtt kilép.
