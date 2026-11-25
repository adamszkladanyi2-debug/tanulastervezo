# Felhasználói történetek

Az alábbi történetek a jelenlegi konzolos alkalmazás működését írják le.

## 1. Tantárgyak és feladatok rögzítése

**Hallgatóként** szeretnék tantárgyakat és hozzájuk kapcsolódó feladatokat felvenni, hogy átlássam a teendőimet.

- Tantárgy létrehozható nem üres névvel.
- Feladat létrehozásakor tantárgy, típus, név, pozitív becsült idő és prioritás szükséges.
- A határidő elhagyható, vagy megadható `ÉÉÉÉ-HH-NN` alakban.

## 2. Áttekintés

**Hallgatóként** szeretném együtt látni a tantárgyaimat és feladataimat, hogy tudjam, mi vár még rám.

- A listában szerepel a feladat típusa, státusza, becsült és ráfordított ideje, hátralévő becslése, határideje és prioritása.
- A feladattípushoz tartozó javasolt egybefüggő munkaszakasz is látható.

## 3. Részleges haladás

**Hallgatóként** szeretném feljegyezni egy feladatra fordított időt több alkalommal is, hogy hosszabb feladatokkal is fokozatosan haladhassak.

- Pozitív számú perc rögzíthető egy még nyitott feladathoz.
- A ráfordítások összegződnek és a becsült hátralévő idő csökken, legfeljebb nulláig.
- A tényleges ráfordítás meghaladhatja a becslést; a program nem tekinti automatikusan késznek a feladatot.

## 4. Feladat befejezése

**Hallgatóként** szeretném késznek jelölni azt, amivel végeztem, hogy többé ne szerepeljen az ajánlásokban.

- A feladat külön művelettel befejezetté tehető.
- A befejezett feladat látható marad a listában, de nem ajánlható, és nem rögzíthető hozzá új munkaidő.

## 5. Határidő szerinti ajánlás

**Hallgatóként** szeretnék a közelgő határidők alapján javaslatot kapni, hogy tudjam, melyik nyitott feladat a legsürgősebb.

- A program a legkorábbi határidőt veszi előre, beleértve a már lejártakat is.
- Azonos dátumnál a magasabb prioritás dönt; határidő nélkül a prioritás alapján választ.
- Az ajánlás indoklást is tartalmaz.

## 6. Rendelkezésre álló idő szerinti ajánlás

**Hallgatóként** szeretnék a rendelkezésre álló időmhöz illő feladatot találni, hogy egy rövid időablakot is ki tudjak használni.

- A pozitív percek száma megadható.
- A becslés alapján beférő feladatok közül a legtöbb időt kitöltő kerül előre; ha egyik ismert idejű sem fér bele, a legrövidebben részben lehet dolgozni.
- A program több különböző feladatból álló tervet is készít: egy beférő feladat után a maradék időt másik feladatra javasolhatja.
- A program kiírja az egyes javaslatok indokát, a tervezett munkaidőt és az esetleg fel nem használt időt.
- A tervkészítés nem rögzít haladást, és a szüneteket nem számolja bele.

## 7. Adatok megőrzése

**Hallgatóként** szeretném, hogy a feladataim és a haladásom megmaradjanak a program bezárása után.

- A program módosítás után megpróbál szöveges fájlba menteni, indításkor visszatölti az adatokat.
- A korábbi bináris fájl beolvasható, ha még nincs új szöveges adatfájl; a régi fájl nem íródik felül.
- Tárolási hiba esetén a program jelzi a problémát; a felhasználó újrapróbálhatja a mentést.

## 8. Feladat javítása és törlése

**Hallgatóként** szeretnék javítani egy elírt feladatot, törölni egy feleslegessé vált feladatot, illetve újranyitni, ha tévedésből késznek jelöltem.

- A név, becsült idő, határidő és prioritás módosítható; a meglévő haladás és állapot megmarad. A határidő el is távolítható.
- Módosítás és törlés előtt a program megerősítést kér; elutasításkor nem változtatja meg az adatokat.
- Újranyitáskor a feladat ismét folyamatban van, korábban rögzített percei megmaradnak.

## Ismert hiányok / későbbi bővítések

- Tantárgyak módosítása és törlése; feladattípus és korábbi ráfordítások javítása.
- Pontos időt is kezelő határidők és emlékeztetők.
- Adatok hordozható biztonsági mentése, illetve szinkronizálása.
