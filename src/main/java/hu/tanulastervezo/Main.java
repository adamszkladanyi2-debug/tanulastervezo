package hu.tanulastervezo;

import java.nio.file.Path;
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
            AdatTarolo tarolo = new AdatTarolo(Path.of("tanulastervezo-adatok.bin"));
            List<Tantargy> tantargyak = tarolo.betoltes();
            new Main(scanner, tarolo, tantargyak).inditas();
        } catch (TarolasiKivetel e) {
            System.err.println("Az adatok betöltése sikertelen. A meglévő fájlt nem írjuk felül.");
            System.err.println(e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println("\nA bemenet lezárult. A program kilép.");
        }
    }

    public void inditas() {
        System.out.println("Tanulástervező – mentéssel");
        System.out.println("Az adatok módosítás után automatikusan mentődnek.");
        while (true) {
            System.out.println("\n1 – Tantárgy hozzáadása");
            System.out.println("2 – Feladat hozzáadása");
            System.out.println("3 – Tantárgyak és feladatok listázása");
            System.out.println("4 – Mentés újrapróbálása");
            System.out.println("0 – Kilépés");
            System.out.print("Választás: ");
            String valasztas = bemenet.nextLine().strip();
            switch (valasztas) {
                case "1" -> tantargyHozzaadasa();
                case "2" -> feladatHozzaadasa();
                case "3" -> listazas();
                case "4" -> mentes();
                case "0" -> {
                    if (mentetlenValtozasok) {
                        System.out.print("A változtatások nincsenek mentve. Biztosan kilépsz? (igen/nem): ");
                        if (!bemenet.nextLine().strip().equalsIgnoreCase("igen")) {
                            break;
                        }
                    }
                    System.out.println("Viszlát!");
                    return;
                }
                default -> System.out.println("Ismeretlen választás. Próbáld újra!");
            }
        }
    }

    private void tantargyHozzaadasa() {
        String nev = nemUresSzoveg("Tantárgy neve: ");
        tantargyak.add(new Tantargy(nev));
        System.out.println("Tantárgy hozzáadva.");
        mentes();
    }

    private void feladatHozzaadasa() {
        if (tantargyak.isEmpty()) {
            System.out.println("Előbb hozz létre egy tantárgyat!");
            return;
        }
        System.out.println("Válassz tantárgyat:");
        for (int i = 0; i < tantargyak.size(); i++) {
            System.out.printf("%d – %s%n", i + 1, tantargyak.get(i).getNev());
        }
        int sorszam = pozitivSzam("Tantárgy sorszáma: ");
        if (sorszam > tantargyak.size()) {
            System.out.println("Nincs ilyen sorszámú tantárgy.");
            return;
        }
        String nev = nemUresSzoveg("Feladat neve: ");
        int percek = pozitivSzam("Becsült idő percben: ");
        tantargyak.get(sorszam - 1).feladatHozzaadasa(new TanulasiFeladat(nev, percek));
        System.out.println("Feladat hozzáadva.");
        mentes();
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
            System.err.println("A 4-es menüponttal újra próbálhatod a mentést.");
        }
    }

    private void listazas() {
        if (tantargyak.isEmpty()) {
            System.out.println("Még nincs tantárgy.");
            return;
        }
        for (Tantargy tantargy : tantargyak) {
            System.out.println("\n" + tantargy.getNev());
            if (tantargy.getFeladatok().isEmpty()) {
                System.out.println("  Még nincs feladat.");
            }
            for (TanulasiFeladat feladat : tantargy.getFeladatok()) {
                System.out.printf("  - %s (%d perc)%n", feladat.getNev(), feladat.getBecsultIdoPerc());
            }
        }
    }

    private String nemUresSzoveg(String kerdes) {
        while (true) {
            System.out.print(kerdes);
            String valasz = bemenet.nextLine().strip();
            if (!valasz.isEmpty()) {
                return valasz;
            }
            System.out.println("Ez nem lehet üres. Próbáld újra!");
        }
    }

    private int pozitivSzam(String kerdes) {
        while (true) {
            System.out.print(kerdes);
            try {
                int szam = Integer.parseInt(bemenet.nextLine().strip());
                if (szam > 0) {
                    return szam;
                }
            } catch (NumberFormatException e) {
                // A hibás szám helyett a következő körben újra kérünk bemenetet.
            }
            System.out.println("Adj meg egy pozitív egész számot!");
        }
    }
}
