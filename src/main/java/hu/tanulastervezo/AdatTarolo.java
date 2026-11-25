package hu.tanulastervezo;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.List;

/** A tantárgyak és feladatok mentése és betöltése egy verziózott bináris fájlból. */
public class AdatTarolo {
    private static final String AZONOSITO = "TANULASTERVEZO";
    private static final int FORMATUM_VERZIO = 2;
    private static final int MAX_ELEMSZAM = 100_000;
    private final Path fajl;

    public AdatTarolo(Path fajl) { this.fajl = fajl.toAbsolutePath(); }

    public List<Tantargy> betoltes() throws TarolasiKivetel {
        if (Files.notExists(fajl)) return new ArrayList<>();
        try (DataInputStream be = new DataInputStream(new BufferedInputStream(Files.newInputStream(fajl)))) {
            if (!AZONOSITO.equals(be.readUTF())) throw new IOException("Ismeretlen fájlformátum.");
            int verzio = be.readInt();
            if (verzio != 1 && verzio != FORMATUM_VERZIO) throw new IOException("Ismeretlen fájlverzió: " + verzio);
            int tantargySzam = ervenyesElemszam(be.readInt());
            List<Tantargy> eredmeny = new ArrayList<>();
            for (int i = 0; i < tantargySzam; i++) {
                Tantargy tantargy = new Tantargy(be.readUTF());
                int feladatSzam = ervenyesElemszam(be.readInt());
                for (int j = 0; j < feladatSzam; j++) {
                    TanulasiFeladat feladat;
                    if (verzio == 1) {
                        // A régi általános feladat gyakorlásként folytatódik.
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
        } catch (IOException | IllegalArgumentException | DateTimeException | FeladatKivetel e) {
            throw new TarolasiKivetel("Nem sikerült betölteni az adatfájlt: " + fajl, e);
        }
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
            ervenyesElemszam(tantargyak.size());
            for (Tantargy tantargy : tantargyak) ervenyesElemszam(tantargy.getFeladatok().size());
            ideiglenes = Files.createTempFile(fajl.getParent(), "tanulastervezo-", ".tmp");
            try (DataOutputStream ki = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(ideiglenes)))) {
                ki.writeUTF(AZONOSITO);
                ki.writeInt(FORMATUM_VERZIO);
                ki.writeInt(tantargyak.size());
                for (Tantargy tantargy : tantargyak) {
                    ki.writeUTF(tantargy.getNev());
                    List<TanulasiFeladat> feladatok = tantargy.getFeladatok();
                    ki.writeInt(feladatok.size());
                    for (TanulasiFeladat feladat : feladatok) {
                        ki.writeUTF(tipusKod(feladat));
                        ki.writeUTF(feladat.getNev());
                        ki.writeInt(feladat.getBecsultIdoPerc());
                        ki.writeBoolean(feladat.getHatarido() != null);
                        if (feladat.getHatarido() != null) ki.writeLong(feladat.getHatarido().toEpochDay());
                        ki.writeUTF(feladat.getPrioritas().name());
                        ki.writeInt(feladat.getRaforditottPerc());
                        ki.writeBoolean(feladat.isBefejezve());
                    }
                }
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

    private static int ervenyesElemszam(int ertek) throws IOException {
        if (ertek < 0 || ertek > MAX_ELEMSZAM) throw new IOException("Érvénytelen elemszám az adatfájlban.");
        return ertek;
    }
}
