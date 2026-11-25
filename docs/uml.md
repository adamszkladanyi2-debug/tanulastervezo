# UML osztálydiagram

A diagram a főbb szerkezeti elemeket és a legfontosabb mezőket, műveleteket mutatja; nem sorol fel minden segédmetódust. A `-` privát, a `+` publikus hozzáférést jelöl. A diagram alább képként látható. Szerkeszthető Mermaid-forrás: [uml.mmd](uml.mmd).

![A tanulástervező UML osztálydiagramja](uml.png)

## Kapcsolatok értelmezése

A konzolos felület egy tantárgyhoz hoz létre feladatot. A `Tantargy` osztály egy több elemet tartalmazó feladatlistát kezel; maga az osztály nem tiltja, hogy ugyanazt a feladatobjektumot programozottan több tantárgyhoz adják. A diagram ezt a megengedőbb kapcsolatot mutatja, nem állít kizárólagos tulajdonlást.

## Strategy minta

Az `AjanlasiStrategia` a közös szerződés; a `HataridoStrategia` és az `IdoStrategia` külön döntési szabályokat valósít meg. A `Main` a felhasználó választása szerint hozza létre és a közös interfész `tanulasiTerv` metódusán keresztül használja a konkrét stratégiát. A határidős változat alapértelmezésben legfeljebb egy ajánlást ad; az idő szerinti változat felülírja ezt többfeladatos terv készítéséhez. Az `Ajanlas` tartalmazza a választott tantárgyat, feladatot, javasolt időt és indoklást. A szabályok összehasonlítása a két konkrét stratégia és az `AjanlasiSeged` osztály `Comparator`-ai segítségével történik.
