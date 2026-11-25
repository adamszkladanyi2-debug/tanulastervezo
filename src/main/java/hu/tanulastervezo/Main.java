package hu.tanulastervezo;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** A program konzolos felülete. */
public class Main {
    private final Scanner bemenet;
    private final List<Tantargy> tantargyak = new ArrayList<>();

    public Main(Scanner bemenet) {
        this.bemenet = bemenet;
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new Main(scanner).inditas();
        } catch (NoSuchElementException e) {
            System.out.println("\nA bemenet lezárult. A program kilép.");
        }
    }

    public void inditas() {
        System.out.println("Tanulástervező – első változat");
        System.out.println("Az adatok ebben a változatban még nem mentődnek el kilépés után.");
        while (true) {
            System.out.println("\n1 – Tantárgy hozzáadása");
            System.out.println("2 – Feladat hozzáadása");
            System.out.println("3 – Tantárgyak és feladatok listázása");
            System.out.println("0 – Kilépés");
            System.out.print("Választás: ");
            String valasztas = bemenet.nextLine().strip();
            switch (valasztas) {
                case "1" -> tantargyHozzaadasa();
                case "2" -> feladatHozzaadasa();
                case "3" -> listazas();
                case "0" -> {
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
