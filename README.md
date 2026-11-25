# Tanulástervező

Magyar nyelvű, konzolos Java-alkalmazás tanulási feladatok nyilvántartására és a tanulási idő beosztására. Az alkalmazás tantárgyakhoz rendelt feladatokat, határidőket, prioritásokat és ráfordított időt kezel; a feladatokat a felhasználó ideje vagy a határidő alapján ajánlja.

## Probléma és cél

Egy hallgatónak gyakran több tantárgy, eltérő határidő és feladattípus között kell választania. A program segít áttekinteni a teendőket, a tényleges haladást és a becsült hátralévő időt, majd indoklással ajánl egy vagy több még nyitott feladatot. Az ajánlás szabályalapú, nem külső AI-szolgáltatást használ.

## Követelmények és indítás

- Java JDK 21 vagy újabb
- Maven 3.9 vagy újabb
- Az első buildhez internetkapcsolat szükséges a Maven-függőségek letöltéséhez.

A projekt gyökérmappájában, tiszta klónozás után:

```bash
mvn clean test
java -cp target/classes hu.tanulastervezo.ui.Main
```

Az első parancs lefordítja a projektet és lefuttatja a JUnit-teszteket; a második elindítja a konzolos programot. A program IntelliJ IDEA-ban is indítható a `hu.tanulastervezo.ui.Main` osztály `main` metódusából.

## Példa használat

1. A `1` menüponttal vegyél fel egy tantárgyat, például `Programozás 2` néven.
2. A `2` menüponttal válaszd ki a tantárgyat, majd a feladattípust: gyakorlás, beadandó vagy vizsgafelkészülés. Add meg a nevet, a becsült időt percben, az opcionális határidőt `ÉÉÉÉ-HH-NN` formátumban, majd a prioritást. Határidő nélkül üss Entert.
3. A `3` menüpont kilistázza a tantárgyakat, feladatokat, becslést, ráfordítást, állapotot, határidőt és prioritást.
4. A `4` menüponttal rögzítsd a tényleges munkát; az `5` menüponttal a feladat külön befejezettnek jelölhető. A tényleges ráfordítás meghaladhatja a becslést; a befejezés nem automatikus.
5. A `7` menüpontban válassz határidő vagy rendelkezésre álló idő szerinti ajánlást, és add meg a rendelkezésre álló percek számát. A program megjeleníti az indokot és a javasolt munkaidőt; idő szerinti módban több feladatból álló tervet is készít. A munkaidőt külön kell rögzíteni; nincs automatikus időmérés.
6. A `8` menüpontban módosítható a feladat neve, becsült ideje, határideje és prioritása. Enterrel megtartható az előző érték, a határidő pedig `-` jellel törölhető. A módosítás előtt jóváhagyást kér a program; a korábbi haladás és a feladat állapota megmarad.
7. A `9` menüponttal egy feladat törölhető, külön megerősítés után. A `10` menüpont a befejezett feladatot újra folyamatban lévővé teszi; a korábban ráfordított időt megőrzi.
8. A `0` menüponttal kiléphetsz. A `6` menüpont a mentés újrapróbálására is használható.

## Az ajánlás szabályai

Csak be nem fejezett feladatot ajánlunk. A **határidős stratégia** a legkorábbi dátumot választja; azonos dátumnál a magasabb prioritás dönt. A határidő nélküli feladatok a határidősek után következnek. Ha egyik nyitott feladatnak sincs határideje, a magasabb prioritás élvez elsőbbséget. A lejárt határidők is figyelembe veendők.

Az **időhöz illeszkedő stratégia** több egymást követő ajánlásból álló tervet készít: minden lépésben a még rendelkezésre álló időbe beférő, még nem ajánlott feladatok közül a leghosszabb becsült hátralévő idejűt választja. Ezután a fennmaradó időre új feladatot keres. Ha egy ismert hátralévő idejű feladat sem fér bele, a legrövidebbet ajánlja részleges haladásra. Ha elfogynak a feladatok, a kihasználatlan időt is kiírja. Azonos hátralévő időnél a prioritás, majd a határidő dönt. Ha egy nyitott feladat már elérte a becsült időt, további szükséges ideje ismeretlen; az időstratégia az ismert hátralévő idejű feladatok után kezeli, de önmagában ez nem teszi befejezetté. A terv egy egyszerű, lépésenkénti (mohó) döntéssorozat, nem bizonyítottan minden helyzetben optimális időbeosztás.

A javasolt egybefüggő munkaszakasz egy egyszerű, típusfüggő tervezési szabály (gyakorlás: 25 perc, beadandó: 50 perc, vizsgafelkészülés: 40 perc), nem kötelező korlát. A teljes javasolt munkaidő több szakaszra bontható; a szünetek időtartamát a program nem számolja.

## Adatmentés

A program a munkakönyvtárban tárolja a személyes adatokat a `tanulastervezo-adatok.txt` UTF-8 szöveges fájlban. Módosítás után megpróbál automatikusan menteni; hiba esetén tájékoztat, és a mentés újrapróbálható. Ha a fájl nem olvasható, nem írja automatikusan felül.

Ha az új szöveges fájl még nem létezik, de ugyanott megvan a korábbi `tanulastervezo-adatok.bin`, a program beolvassa azt, és a következő sikeres mentéskor létrehozza a szöveges fájlt. A korábbi bináris fájlt nem módosítja. Ha mindkettő megvan, a szöveges fájlt használja.

A `.gitignore` kizárja a személyes adatfájlokat és másolataikat a Gitből. Ezért **ezek nem kerülnek a GitHubra**: biztonsági másolatukról a felhasználónak kell gondoskodnia. Az indítás munkakönyvtárától függ, hogy a program hol keresi a fájlt.

## Objektumorientált megoldások és tervezési minta

- **Egységbezárás és validálás:** a `Tantargy` és a `TanulasiFeladat` mezői privátak. A konstruktorok ellenőrzik a nevet és becsült időt; a feladatlista másolatként érhető el.
- **Absztrakció, öröklés és polimorfizmus:** a `TanulasiFeladat` absztrakt ős, a `Gyakorlas`, `Beadando` és `Vizsga` konkrét leszármazott. Felülírják a típus megnevezését és a javasolt munkaszakaszt.
- **Kapcsolatok és gyűjtemények:** a `Tantargy` generikus `List<TanulasiFeladat>` gyűjteményben tartja a feladatait. Az ajánlási stratégiák generikus gyűjteményekkel és `Comparator` alapú rendezéssel dolgoznak.
- **Kivételek:** a `FeladatKivetel` egy feladatra vonatkozó szabály megsértését jelzi, például befejezett feladathoz nem rögzíthető új idő. A `TarolasiKivetel` tárolási hibát jelez.
- **Strategy tervezési minta:** az `AjanlasiStrategia` interfészt a `HataridoStrategia` és az `IdoStrategia` valósítja meg. A `Main` a választott stratégiát azonos interfészen, a `tanulasiTerv` műveleten keresztül használja. A határidős stratégia alapértelmezetten egy ajánlást ad, az időstratégia több feladatos tervet is készít. Így a döntési szabályokat nem a feladatosztályokba építjük be.

A főbb osztályok és kapcsolataik: [UML osztálydiagram](docs/uml.md). A felhasználói történetek: [user story-k](docs/user-stories.md).

## Korlátok

- Tantárgyak módosítása vagy törlése, feladattípus megváltoztatása és a korábban rögzített ráfordítás külön javítása jelenleg nem érhető el a menüben. A feladat törlése nem vonható vissza a programban.
- A határidő csak dátumot tartalmaz; pontos időpontot és emlékeztetőt nem kezel.
- Egyfelhasználós, helyi konzolos alkalmazás; nincs szinkronizálás, titkosítás vagy grafikus felület.
- A becslésen túli munka rögzíthető, de a hátralévő idő ilyenkor nem ismert; a megjelenített becsült hátralévő idő minimuma 0 perc.
- A munkaszakaszokra vonatkozó értékek egyszerű, programban rögzített szabályok, nem személyre szabott ajánlások.

## Közreműködő

Projektgazda: `adamszkladanyi2-debug`. A program és a dokumentáció elkészítéséhez AI-segítséget használtunk.
