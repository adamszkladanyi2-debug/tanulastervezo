# UML osztálydiagram

A diagram a főbb szerkezeti elemeket és a legfontosabb mezőket, műveleteket mutatja; nem sorol fel minden segédmetódust. A `-` privát, a `+` publikus hozzáférést jelöl. A diagram szerkeszthető Mermaid-forrása ebben a fájlban található, és GitHubon megjeleníthető.

```mermaid
classDiagram
    class Tantargy {
        -String nev
        -List~TanulasiFeladat~ feladatok
        +getNev() String
        +feladatHozzaadasa(TanulasiFeladat)
        +feladatTorlese(TanulasiFeladat) boolean
        +getFeladatok() List~TanulasiFeladat~
    }
    class TanulasiFeladat {
        <<abstract>>
        -String nev
        -int becsultIdoPerc
        -LocalDate hatarido
        -Prioritas prioritas
        -int raforditottPerc
        -boolean befejezve
        +adatokModositasa(nev, ido, hatarido, prioritas)
        +haladasRogzitese(int)
        +befejezes()
        +ujranyitas()
        +getHatralevoBecsultPerc() int
        +getTipus() String
        +getJavasoltSzakaszPerc() int
    }
    class Gyakorlas {
        +getTipus() String
        +getJavasoltSzakaszPerc() int
    }
    class Beadando {
        +getTipus() String
        +getJavasoltSzakaszPerc() int
    }
    class Vizsga {
        +getTipus() String
        +getJavasoltSzakaszPerc() int
    }
    class Prioritas {
        <<enumeration>>
        ALACSONY
        KOZEPES
        MAGAS
    }
    class AjanlasiStrategia {
        <<interface>>
        +ajanlas(tantargyak, percek, maiNap) Optional~Ajanlas~
        +tanulasiTerv(tantargyak, percek, maiNap) List~Ajanlas~
    }
    class HataridoStrategia {
        +ajanlas(tantargyak, percek, maiNap) Optional~Ajanlas~
    }
    class IdoStrategia {
        +ajanlas(tantargyak, percek, maiNap) Optional~Ajanlas~
        +tanulasiTerv(tantargyak, percek, maiNap) List~Ajanlas~
    }
    class Ajanlas {
        <<record>>
        -Tantargy tantargy
        -TanulasiFeladat feladat
        -int munkaPerc
        -String indoklas
        +tantargy() Tantargy
        +feladat() TanulasiFeladat
        +munkaPerc() int
        +indoklas() String
    }
    class AdatTarolo {
        -Path fajl
        +betoltes() List~Tantargy~
        +mentes(tantargyak)
    }
    class Main {
        -List~Tantargy~ tantargyak
        -AdatTarolo tarolo
        +inditas()
    }
    class FeladatKivetel
    class TarolasiKivetel

    TanulasiFeladat <|-- Gyakorlas
    TanulasiFeladat <|-- Beadando
    TanulasiFeladat <|-- Vizsga
    AjanlasiStrategia <|.. HataridoStrategia
    AjanlasiStrategia <|.. IdoStrategia
    Tantargy "0..*" --> "0..*" TanulasiFeladat : feladatok
    TanulasiFeladat --> Prioritas
    Main "1" --> "0..*" Tantargy : nyilvantart
    Main --> AdatTarolo
    Main ..> AjanlasiStrategia : hasznalja
    AjanlasiStrategia ..> Ajanlas : eredmeny
    Ajanlas --> Tantargy
    Ajanlas --> TanulasiFeladat
    AdatTarolo ..> Tantargy : beolvas es ment
    TanulasiFeladat ..> FeladatKivetel : jelezhet
    AdatTarolo ..> TarolasiKivetel : jelezhet
```

## Kapcsolatok értelmezése

A konzolos felület egy tantárgyhoz hoz létre feladatot. A `Tantargy` osztály egy több elemet tartalmazó feladatlistát kezel; maga az osztály nem tiltja, hogy ugyanazt a feladatobjektumot programozottan több tantárgyhoz adják. A diagram ezt a megengedőbb kapcsolatot mutatja, nem állít kizárólagos tulajdonlást.

## Strategy minta

Az `AjanlasiStrategia` a közös szerződés; a `HataridoStrategia` és az `IdoStrategia` külön döntési szabályokat valósít meg. A `Main` a felhasználó választása szerint hozza létre és a közös interfész `tanulasiTerv` metódusán keresztül használja a konkrét stratégiát. A határidős változat alapértelmezésben legfeljebb egy ajánlást ad; az idő szerinti változat felülírja ezt többfeladatos terv készítéséhez. Az `Ajanlas` tartalmazza a választott tantárgyat, feladatot, javasolt időt és indoklást. A szabályok összehasonlítása a két konkrét stratégia és az `AjanlasiSeged` osztály `Comparator`-ai segítségével történik.
