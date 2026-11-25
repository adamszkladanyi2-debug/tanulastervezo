package hu.tanulastervezo.persistence;

import hu.tanulastervezo.domain.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** UTF-8 szöveges adattárolás; a korábbi bináris változatok olvasása is támogatott. */
public class AdatTarolo {
    private static final String AZONOSITO = "TANULASTERVEZO";
    private static final String SZOVEGES_VERZIO = "3";
    private static final int MAX_ELEMSZAM = 100_000;
    private final Path fajl;

    public AdatTarolo(Path fajl) { this.fajl = fajl.toAbsolutePath(); }

    public List<Tantargy> betoltes() throws TarolasiKivetel {
        if (Files.notExists(fajl)) return new ArrayList<>();
        try (BufferedInputStream be = new BufferedInputStream(Files.newInputStream(fajl))) {
            be.mark(1);
            int elso = be.read();
            be.reset();
            // A korábbi writeUTF fejléc első bájtja nulla. Egyébként szöveget várunk.
            if (elso == 0) return regiBetoltes(new DataInputStream(be));
            return szovegesBetoltes(be);
        } catch (IOException | IllegalArgumentException | DateTimeException | FeladatKivetel e) {
            throw new TarolasiKivetel("Nem sikerült betölteni az adatfájlt: " + fajl, e);
        }
    }

    private List<Tantargy> szovegesBetoltes(InputStream be) throws IOException, FeladatKivetel {
        Properties p = new Properties();
        p.load(new InputStreamReader(be, StandardCharsets.UTF_8));
        if (!AZONOSITO.equals(kotelezo(p, "azonosito")) || !SZOVEGES_VERZIO.equals(kotelezo(p, "verzio")))
            throw new IOException("Ismeretlen fájlformátum vagy verzió.");
        int tantargySzam = ervenyesElemszam(egesz(p, "tantargyak"));
        List<Tantargy> eredmeny = new ArrayList<>();
        for (int i = 0; i < tantargySzam; i++) {
            String t = "tantargy." + i + ".";
            Tantargy tantargy = new Tantargy(kotelezo(p, t + "nev"));
            int feladatSzam = ervenyesElemszam(egesz(p, t + "feladatok"));
            for (int j = 0; j < feladatSzam; j++) {
                String f = t + "feladat." + j + ".";
                String datum = kotelezo(p, f + "hatarido");
                LocalDate hatarido = datum.isEmpty() ? null : LocalDate.parse(datum);
                TanulasiFeladat feladat = letrehoz(kotelezo(p, f + "tipus"), kotelezo(p, f + "nev"),
                        egesz(p, f + "becsultPerc"), hatarido, Prioritas.valueOf(kotelezo(p, f + "prioritas")));
                int raforditott = egesz(p, f + "raforditottPerc");
                if (raforditott < 0) throw new IOException("Negatív ráfordított idő.");
                if (raforditott > 0) feladat.haladasRogzitese(raforditott);
                String befejezve = kotelezo(p, f + "befejezve");
                if (!befejezve.equals("true") && !befejezve.equals("false")) throw new IOException("Érvénytelen feladatállapot.");
                if (Boolean.parseBoolean(befejezve)) feladat.befejezes();
                tantargy.feladatHozzaadasa(feladat);
            }
            eredmeny.add(tantargy);
        }
        return eredmeny;
    }

    private List<Tantargy> regiBetoltes(DataInputStream be) throws IOException, FeladatKivetel {
        if (!AZONOSITO.equals(be.readUTF())) throw new IOException("Ismeretlen régi fájlformátum.");
        int verzio = be.readInt();
        if (verzio != 1 && verzio != 2) throw new IOException("Ismeretlen régi fájlverzió: " + verzio);
        int tantargySzam = ervenyesElemszam(be.readInt());
        List<Tantargy> eredmeny = new ArrayList<>();
        for (int i = 0; i < tantargySzam; i++) {
            Tantargy tantargy = new Tantargy(be.readUTF());
            int feladatSzam = ervenyesElemszam(be.readInt());
            for (int j = 0; j < feladatSzam; j++) {
                TanulasiFeladat feladat;
                if (verzio == 1) {
                    feladat = new Gyakorlas(be.readUTF(), be.readInt(), null, Prioritas.KOZEPES);
                } else {
                    String tipus = be.readUTF();
                    String nev = be.readUTF();
                    int ido = be.readInt();
                    LocalDate hatarido = be.readBoolean() ? LocalDate.ofEpochDay(be.readLong()) : null;
                    Prioritas prioritas = Prioritas.valueOf(be.readUTF());
                    int raforditott = be.readInt();
                    boolean befejezve = be.readBoolean();
                    feladat = letrehoz(tipus, nev, ido, hatarido, prioritas);
                    if (raforditott < 0) throw new IOException("Negatív ráfordított idő.");
                    if (raforditott > 0) feladat.haladasRogzitese(raforditott);
                    if (befejezve) feladat.befejezes();
                }
                tantargy.feladatHozzaadasa(feladat);
            }
            eredmeny.add(tantargy);
        }
        if (be.read() != -1) throw new IOException("A fájl váratlan többletadatot tartalmaz.");
        return eredmeny;
    }

    private static TanulasiFeladat letrehoz(String tipus, String nev, int ido, LocalDate hatarido, Prioritas prioritas) throws IOException {
        return switch (tipus) {
            case "GYAKORLAS" -> new Gyakorlas(nev, ido, hatarido, prioritas);
            case "BEADANDO" -> new Beadando(nev, ido, hatarido, prioritas);
            case "VIZSGA" -> new Vizsga(nev, ido, hatarido, prioritas);
            default -> throw new IOException("Ismeretlen feladattípus: " + tipus);
        };
    }
    private static String tipusKod(TanulasiFeladat feladat) throws IOException {
        if (feladat instanceof Gyakorlas) return "GYAKORLAS";
        if (feladat instanceof Beadando) return "BEADANDO";
        if (feladat instanceof Vizsga) return "VIZSGA";
        throw new IOException("Ismeretlen feladattípus: " + feladat.getClass().getName());
    }

    public void mentes(List<Tantargy> tantargyak) throws TarolasiKivetel {
        Path ideiglenes = null;
        try {
            Properties p = new Properties();
            p.setProperty("azonosito", AZONOSITO);
            p.setProperty("verzio", SZOVEGES_VERZIO);
            ervenyesElemszam(tantargyak.size());
            p.setProperty("tantargyak", Integer.toString(tantargyak.size()));
            for (int i = 0; i < tantargyak.size(); i++) {
                Tantargy tantargy = tantargyak.get(i);
                String t = "tantargy." + i + ".";
                List<TanulasiFeladat> feladatok = tantargy.getFeladatok();
                ervenyesElemszam(feladatok.size());
                p.setProperty(t + "nev", tantargy.getNev());
                p.setProperty(t + "feladatok", Integer.toString(feladatok.size()));
                for (int j = 0; j < feladatok.size(); j++) {
                    TanulasiFeladat feladat = feladatok.get(j);
                    String f = t + "feladat." + j + ".";
                    p.setProperty(f + "tipus", tipusKod(feladat));
                    p.setProperty(f + "nev", feladat.getNev());
                    p.setProperty(f + "becsultPerc", Integer.toString(feladat.getBecsultIdoPerc()));
                    p.setProperty(f + "hatarido", feladat.getHatarido() == null ? "" : feladat.getHatarido().toString());
                    p.setProperty(f + "prioritas", feladat.getPrioritas().name());
                    p.setProperty(f + "raforditottPerc", Integer.toString(feladat.getRaforditottPerc()));
                    p.setProperty(f + "befejezve", Boolean.toString(feladat.isBefejezve()));
                }
            }
            ideiglenes = Files.createTempFile(fajl.getParent(), "tanulastervezo-", ".tmp");
            try (Writer ki = Files.newBufferedWriter(ideiglenes, StandardCharsets.UTF_8)) {
                p.store(ki, "Tanulastervezo adatok – szoveges formatum");
            }
            try { Files.move(ideiglenes, fajl, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException e) { Files.move(ideiglenes, fajl, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException e) {
            throw new TarolasiKivetel("Nem sikerült elmenteni az adatokat: " + fajl, e);
        } finally {
            if (ideiglenes != null) {
                try { Files.deleteIfExists(ideiglenes); } catch (IOException ignored) { }
            }
        }
    }
    private static String kotelezo(Properties p, String kulcs) throws IOException {
        String ertek = p.getProperty(kulcs);
        if (ertek == null) throw new IOException("Hiányzó adat: " + kulcs);
        return ertek;
    }
    private static int egesz(Properties p, String kulcs) throws IOException {
        try { return Integer.parseInt(kotelezo(p, kulcs)); }
        catch (NumberFormatException e) { throw new IOException("Érvénytelen szám: " + kulcs, e); }
    }
    private static int ervenyesElemszam(int ertek) throws IOException {
        if (erteketHibas(ertek)) throw new IOException("Érvénytelen elemszám az adatfájlban.");
        return ertek;
    }
    private static boolean erteketHibas(int ertek) { return ertek < 0 || ertek > MAX_ELEMSZAM; }
}
