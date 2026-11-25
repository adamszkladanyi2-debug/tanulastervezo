package hu.tanulastervezo.ui;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;

import java.nio.file.Path;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** A program konzolos felülete. */
public class Main {
    private final Scanner bemenet;
    private final List<Tantargy> tantargyak;
    private final AdatTarolo tarolo;
    private boolean mentetlenValtozasok;

    public Main(Scanner bemenet, AdatTarolo tarolo, List<Tantargy> tantargyak) {
        this.bemenet = bemenet;
        this.tarolo = tarolo;
        this.tantargyak = tantargyak;
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Path ujFajl = Path.of("tanulastervezo-adatok.txt");
            Path regiFajl = Path.of("tanulastervezo-adatok.bin");
            AdatTarolo tarolo = new AdatTarolo(ujFajl);
            List<Tantargy> tantargyak;
            if (Files.notExists(ujFajl) && Files.exists(regiFajl)) {
                tantargyak = new AdatTarolo(regiFajl).betoltes();
                System.out.println("Korábbi adatok betöltve; a következő mentés szöveges fájlt hoz létre.");
            } else {
                tantargyak = tarolo.betoltes();
            }
            new Main(scanner, tarolo, tantargyak).inditas();
        } catch (TarolasiKivetel e) {
            System.err.println("Az adatok betöltése sikertelen. A meglévő fájlt nem írjuk felül.");
            System.err.println(e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println("\nA bemenet lezárult. A program kilép.");
        }
    }

    public void inditas() {
        System.out.println("Tanulástervező – feladatok és haladás");
        while (true) {
            System.out.println("\n1 – Tantárgy hozzáadása");
            System.out.println("2 – Feladat hozzáadása");
            System.out.println("3 – Tantárgyak és feladatok listázása");
            System.out.println("4 – Haladás rögzítése");
            System.out.println("5 – Feladat befejezése");
            System.out.println("6 – Mentés újrapróbálása");
            System.out.println("7 – Feladat ajánlása");
            System.out.println("8 – Feladat adatainak módosítása");
            System.out.println("9 – Feladat törlése");
            System.out.println("10 – Befejezett feladat újranyitása");
            System.out.println("0 – Kilépés");
            System.out.print("Választás: ");
            switch (bemenet.nextLine().strip()) {
                case "1" -> tantargyHozzaadasa();
                case "2" -> feladatHozzaadasa();
                case "3" -> listazas();
                case "4" -> haladasRogzitese();
                case "5" -> feladatBefejezese();
                case "6" -> mentes();
                case "7" -> ajanlas();
                case "8" -> feladatModositasa();
                case "9" -> feladatTorlese();
                case "10" -> feladatUjranyitasa();
                case "0" -> {
                    if (mentetlenValtozasok) {
                        System.out.print("A változtatások nincsenek mentve. Biztosan kilépsz? (igen/nem): ");
                        if (!bemenet.nextLine().strip().equalsIgnoreCase("igen")) break;
                    }
                    System.out.println("Viszlát!");
                    return;
                }
                default -> System.out.println("Ismeretlen választás. Próbáld újra!");
            }
        }
    }

    private void tantargyHozzaadasa() {
        tantargyak.add(new Tantargy(nemUresSzoveg("Tantárgy neve: ")));
        System.out.println("Tantárgy hozzáadva.");
        mentes();
    }

    private void feladatHozzaadasa() {
        Tantargy tantargy = tantargyValasztasa();
        if (tantargy == null) return;
        System.out.println("Feladattípus: 1 – Gyakorlás, 2 – Beadandó, 3 – Vizsgafelkészülés");
        int tipus = szamTartomanyban("Típus sorszáma: ", 1, 3);
        String nev = nemUresSzoveg("Feladat neve: ");
        int ido = pozitivSzam("Becsült idő percben: ");
        LocalDate hatarido = hataridoBekerese();
        System.out.println("Prioritás: 1 – Alacsony, 2 – Közepes, 3 – Magas");
        Prioritas prioritas = switch (szamTartomanyban("Prioritás sorszáma: ", 1, 3)) {
            case 1 -> Prioritas.ALACSONY;
            case 2 -> Prioritas.KOZEPES;
            default -> Prioritas.MAGAS;
        };
        TanulasiFeladat feladat = switch (tipus) {
            case 1 -> new Gyakorlas(nev, ido, hatarido, prioritas);
            case 2 -> new Beadando(nev, ido, hatarido, prioritas);
            default -> new Vizsga(nev, ido, hatarido, prioritas);
        };
        tantargy.feladatHozzaadasa(feladat);
        System.out.println("Feladat hozzáadva.");
        mentes();
    }

    private void haladasRogzitese() {
        TanulasiFeladat feladat = feladatValasztasa();
        if (feladat == null) return;
        if (feladat.isBefejezve()) {
            System.out.println("Befejezett feladathoz nem rögzíthető új idő.");
            return;
        }
        int perc = pozitivSzam("Most hány percet dolgoztál rajta? ");
        try {
            feladat.haladasRogzitese(perc);
            System.out.printf("Haladás rögzítve: eddig összesen %d perc.%n", feladat.getRaforditottPerc());
            mentes();
        } catch (FeladatKivetel e) { System.out.println("Hiba: " + e.getMessage()); }
    }

    private void feladatBefejezese() {
        TanulasiFeladat feladat = feladatValasztasa();
        if (feladat == null) return;
        try {
            feladat.befejezes();
            System.out.println("A feladat befejezve.");
            mentes();
        } catch (FeladatKivetel e) { System.out.println("Hiba: " + e.getMessage()); }
    }

    private void feladatModositasa() {
        TanulasiFeladat feladat = feladatValasztasa();
        if (feladat == null) return;
        System.out.println("Enterrel megtarthatod a jelenlegi értéket.");
        System.out.printf("Feladat neve [%s]: ", feladat.getNev());
        String ujNev = bemenet.nextLine().strip();
        if (ujNev.isEmpty()) ujNev = feladat.getNev();
        int ujIdo = pozitivSzamVagyRegi("Becsült idő percben", feladat.getBecsultIdoPerc());
        LocalDate ujHatarido = hataridoModositasa(feladat.getHatarido());
        Prioritas ujPrioritas = prioritasModositasa(feladat.getPrioritas());
        System.out.print("Mented a módosításokat? (igen/nem): ");
        if (!bemenet.nextLine().strip().equalsIgnoreCase("igen")) {
            System.out.println("A módosítás elmaradt.");
            return;
        }
        feladat.adatokModositasa(ujNev, ujIdo, ujHatarido, ujPrioritas);
        System.out.println("Feladat módosítva.");
        mentes();
    }

    private void feladatTorlese() {
        Tantargy tantargy = tantargyValasztasa();
        if (tantargy == null) return;
        TanulasiFeladat feladat = feladatValasztasa(tantargy);
        if (feladat == null) return;
        System.out.printf("Biztosan törlöd a(z) '%s' feladatot a(z) '%s' tantárgyból? (igen/nem): ",
                feladat.getNev(), tantargy.getNev());
        if (!bemenet.nextLine().strip().equalsIgnoreCase("igen")) {
            System.out.println("A törlés elmaradt.");
            return;
        }
        tantargy.feladatTorlese(feladat);
        System.out.println("Feladat törölve.");
        mentes();
    }

    private void feladatUjranyitasa() {
        TanulasiFeladat feladat = feladatValasztasa();
        if (feladat == null) return;
        try {
            feladat.ujranyitas();
            System.out.println("A feladat újra folyamatban van.");
            mentes();
        } catch (FeladatKivetel e) { System.out.println("Hiba: " + e.getMessage()); }
    }

    private int pozitivSzamVagyRegi(String cim, int regi) {
        while (true) {
            System.out.printf("%s [%d]: ", cim, regi);
            String szoveg = bemenet.nextLine().strip();
            if (szoveg.isEmpty()) return regi;
            try {
                int ertek = Integer.parseInt(szoveg);
                if (ertek > 0) return ertek;
            } catch (NumberFormatException ignored) { }
            System.out.println("Adj meg pozitív egész számot, vagy nyomj Entert!");
        }
    }

    private LocalDate hataridoModositasa(LocalDate regi) {
        while (true) {
            System.out.printf("Határidő [%s] (új dátum: ÉÉÉÉ-HH-NN, törlés: -): ", regi == null ? "nincs" : regi);
            String szoveg = bemenet.nextLine().strip();
            if (szoveg.isEmpty()) return regi;
            if (szoveg.equals("-")) return null;
            try { return LocalDate.parse(szoveg); }
            catch (DateTimeParseException e) { System.out.println("Érvénytelen dátum. Példa: 2026-12-01"); }
        }
    }

    private Prioritas prioritasModositasa(Prioritas regi) {
        while (true) {
            System.out.printf("Prioritás [%s] (1 – alacsony, 2 – közepes, 3 – magas): ", regi.getMegnevezes());
            switch (bemenet.nextLine().strip()) {
                case "" -> { return regi; }
                case "1" -> { return Prioritas.ALACSONY; }
                case "2" -> { return Prioritas.KOZEPES; }
                case "3" -> { return Prioritas.MAGAS; }
                default -> System.out.println("Adj meg 1, 2 vagy 3 értéket, vagy nyomj Entert!");
            }
        }
    }

    private void ajanlas() {
        System.out.println("Ajánlás módja: 1 – Határidő szerint, 2 – Rendelkezésre álló idő szerint");
        int valasztas = szamTartomanyban("Mód sorszáma: ", 1, 2);
        int perc = pozitivSzam("Hány perced van tanulni? ");
        AjanlasiStrategia strategia = valasztas == 1 ? new HataridoStrategia() : new IdoStrategia();
        List<Ajanlas> terv = strategia.tanulasiTerv(tantargyak, perc, LocalDate.now());
        if (terv.isEmpty()) {
            System.out.println("Nincs ajánlható, folyamatban lévő feladat.");
            return;
        }
        if (valasztas == 2) {
            System.out.println("Javasolt tanulási terv:");
            int tervezett = 0;
            for (int i = 0; i < terv.size(); i++) {
                Ajanlas ajanlas = terv.get(i);
                TanulasiFeladat feladat = ajanlas.feladat();
                tervezett += ajanlas.munkaPerc();
                System.out.printf("%d. %s – %s [%s]: %d perc%n", i + 1, ajanlas.tantargy().getNev(),
                        feladat.getNev(), feladat.getTipus(), ajanlas.munkaPerc());
                System.out.println("   Miért? " + ajanlas.indoklas());
                System.out.printf("   Javasolt maximális egybefüggő munkaszakasz: %d perc.%n", feladat.getJavasoltSzakaszPerc());
            }
            System.out.printf("Összes tervezett munkaidő: %d perc; fennmaradó idő: %d perc.%n", tervezett, perc - tervezett);
            System.out.println("A terv nem számolja a szüneteket, és nem rögzíti automatikusan a haladást.");
            System.out.println("A tényleges munkaidőt utólag a 4-es menüpontban rögzítheted.");
            return;
        }
        Ajanlas ajanlas = terv.get(0);
        TanulasiFeladat feladat = ajanlas.feladat();
            System.out.printf("Ajánlott: %s – %s [%s]%n", ajanlas.tantargy().getNev(), feladat.getNev(), feladat.getTipus());
            System.out.println("Miért? " + ajanlas.indoklas());
            System.out.printf("Javasolt összes munkaidő: %d perc.%n", ajanlas.munkaPerc());
            System.out.printf("A típushoz javasolt egybefüggő munkaszakasz legfeljebb %d perc; a munka több szakaszra is osztható.%n", feladat.getJavasoltSzakaszPerc());
            System.out.println("A munkaidőt utólag a 4-es menüpontban rögzítheted.");
    }

    private Tantargy tantargyValasztasa() {
        if (tantargyak.isEmpty()) {
            System.out.println("Előbb hozz létre egy tantárgyat!");
            return null;
        }
        System.out.println("Válassz tantárgyat:");
        for (int i = 0; i < tantargyak.size(); i++)
            System.out.printf("%d – %s%n", i + 1, tantargyak.get(i).getNev());
        return tantargyak.get(szamTartomanyban("Tantárgy sorszáma: ", 1, tantargyak.size()) - 1);
    }

    private TanulasiFeladat feladatValasztasa() {
        Tantargy tantargy = tantargyValasztasa();
        if (tantargy == null) return null;
        return feladatValasztasa(tantargy);
    }

    private TanulasiFeladat feladatValasztasa(Tantargy tantargy) {
        List<TanulasiFeladat> feladatok = tantargy.getFeladatok();
        if (feladatok.isEmpty()) {
            System.out.println("Ehhez a tantárgyhoz még nincs feladat.");
            return null;
        }
        for (int i = 0; i < feladatok.size(); i++)
            System.out.printf("%d – %s (%s)%n", i + 1, feladatok.get(i).getNev(),
                    feladatok.get(i).isBefejezve() ? "befejezve" : "folyamatban");
        return feladatok.get(szamTartomanyban("Feladat sorszáma: ", 1, feladatok.size()) - 1);
    }

    private void listazas() {
        if (tantargyak.isEmpty()) { System.out.println("Még nincs tantárgy."); return; }
        for (Tantargy tantargy : tantargyak) {
            System.out.println("\n" + tantargy.getNev());
            if (tantargy.getFeladatok().isEmpty()) System.out.println("  Még nincs feladat.");
            for (TanulasiFeladat feladat : tantargy.getFeladatok()) {
                String hatarido = feladat.getHatarido() == null ? "nincs" : feladat.getHatarido().toString();
                System.out.printf("  - %s [%s, %s]%n", feladat.getNev(), feladat.getTipus(),
                        feladat.isBefejezve() ? "befejezve" : "folyamatban");
                System.out.printf("    Becsült: %d perc; ráfordított: %d perc; becsült hátralévő: %d perc%n",
                        feladat.getBecsultIdoPerc(), feladat.getRaforditottPerc(), feladat.getHatralevoBecsultPerc());
                System.out.printf("    Határidő: %s; prioritás: %s%n", hatarido, feladat.getPrioritas().getMegnevezes());
                System.out.printf("    A típushoz javasolt maximális munkaszakasz: %d perc%n", feladat.getJavasoltSzakaszPerc());
            }
        }
    }

    private LocalDate hataridoBekerese() {
        while (true) {
            System.out.print("Határidő (ÉÉÉÉ-HH-NN), vagy Enter ha nincs: ");
            String szoveg = bemenet.nextLine().strip();
            if (szoveg.isEmpty()) return null;
            try { return LocalDate.parse(szoveg); }
            catch (DateTimeParseException e) { System.out.println("Érvénytelen dátum. Példa: 2026-12-01"); }
        }
    }

    private void mentes() {
        try {
            tarolo.mentes(tantargyak);
            mentetlenValtozasok = false;
            System.out.println("Adatok elmentve.");
        } catch (TarolasiKivetel e) {
            mentetlenValtozasok = true;
            System.err.println("Hiba: az adatok nem mentődtek el, a változások csak a memóriában vannak.");
            System.err.println(e.getMessage());
            System.err.println("A 6-os menüponttal újra próbálhatod a mentést.");
        }
    }

    private String nemUresSzoveg(String kerdes) {
        while (true) {
            System.out.print(kerdes);
            String valasz = bemenet.nextLine().strip();
            if (!valasz.isEmpty()) return valasz;
            System.out.println("Ez nem lehet üres. Próbáld újra!");
        }
    }

    private int pozitivSzam(String kerdes) { return szamTartomanyban(kerdes, 1, Integer.MAX_VALUE); }

    private int szamTartomanyban(String kerdes, int minimum, int maximum) {
        while (true) {
            System.out.print(kerdes);
            try {
                int szam = Integer.parseInt(bemenet.nextLine().strip());
                if (szam >= minimum && szam <= maximum) return szam;
            } catch (NumberFormatException ignored) { }
            if (maximum == Integer.MAX_VALUE) System.out.println("Adj meg egy pozitív egész számot!");
            else System.out.printf("Adj meg egy számot %d és %d között!%n", minimum, maximum);
        }
    }
}
