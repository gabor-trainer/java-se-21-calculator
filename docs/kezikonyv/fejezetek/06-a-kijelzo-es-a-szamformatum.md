# A kijelző és a számformátum

## Magyar számformátum

A program a számokat a magyar helyesírás szerint írja ki:

- a **tizedesjel vessző**: `0,25`;
- az egészrész számjegyeit hármas csoportokba tagolja, a csoportokat **szóköz** választja el:
  `1 234 567,89`;
- a negatív számok előtt mínuszjel áll: `-1,5`.

Ez a formátum a beírás alatt álló számokra, az eredményekre, a kifejezéssorra, valamint a memória és
az előzmények listájára egyaránt érvényes.

## Pontosság

A program a számításokat **34 értékes jegy** pontossággal végzi, ami jóval több, mint amennyi a
kijelzőn megjelenik. A kijelző legfeljebb **16 értékes jegyet** mutat, az ennél hosszabb eredményeket
kerekíti.

A nagy belső pontosságnak köszönhetően az olyan számítások, amelyeknél a hagyományos számológépek
kerekítési hibát mutatnak, itt a várt eredményt adják:

| Számítás | Eredmény |
|---|---|
| `1` `÷` `3` `=` | `0,3333333333333333` |
| `1` `÷` `3` `×` `3` `=` | `1` |
| `1` `÷` `3` `×` `3` `−` `1` `=` | `0` |
| `2` `÷` `3` `=` | `0,6666666666666667` (a kijelző kerekít) |
| `0,1` `+` `0,2` `=` | `0,3` |

Az eredmények végéről a program elhagyja a fölösleges nullákat: például az `1,50` `×` `2` `=`
eredménye `3`, nem `3,00`.

## Normálalak (tudományos jelölés)

Ha egy szám túl nagy vagy túl sok tizedesjegyet igényel ahhoz, hogy 16 jeggyel kiírható legyen, a
program **normálalakban** mutatja. Ilyenkor a szám egy legfeljebb 16 jegyű tizedes törtből és a tíz
hatványát jelző kitevőből áll. A kitevőt az `e` betű vezeti be:

| Kijelzés | Jelentés |
|---|---|
| `1,e+16` | 1 × 10¹⁶, vagyis 10 000 000 000 000 000 |
| `1,5e+20` | 1,5 × 10²⁰ |
| `3,333333333333333e-4` | 3,333… × 10⁻⁴, vagyis 0,0003333… |

A normálalak akkor jelenik meg, ha

- a szám abszolút értéke eléri a 10¹⁶-t (például `9999999999999999` `+` `1` `=`), vagy
- a szám pontos kiírásához 16-nál több tizedesjegy kellene (például `1` `÷` `3000` `=`).

A Windows Számológéphez hasonlóan a tizedesvessző normálalakban akkor is megjelenik, ha utána nem
következik számjegy (`1,e+16`).

![Nagy szám normálalakban](../kepek/tudomanyos-jeloles.png)

## Az ábrázolható számok tartománya

| Határ | Érték | Mi történik, ha túllépik? |
|---|---|---|
| Legnagyobb abszolút érték | 10¹⁰⁰⁰⁰ alatt | Az eredmény helyett az *Overflow* (túlcsordulás) üzenet jelenik meg. |
| Legkisebb nem nulla abszolút érték | 10⁻¹⁰⁰⁰⁰ | Az ennél kisebb eredményeket a program nullának veszi. |

Ezek a határok a hétköznapi használatban gyakorlatilag nem érhetők el. Csak szélsőséges esetekben,
például egy szám sokszori négyzetre emelésekor fordulnak elő.

## Hosszú számok és kifejezések

- Ha a fő kijelzőn megjelenő szám vagy hibaüzenet nem fér ki, a betűméret fokozatosan csökken, amíg a
  szöveg el nem fér.
- Ha a kifejezéssor túl hosszú, az **eleje** marad le, és a helyén három pont (`…`) jelenik meg. Az
  ablak szélesebbre húzásával a teljes kifejezés láthatóvá tehető.
