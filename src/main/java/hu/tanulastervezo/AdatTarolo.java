package hu.tanulastervezo;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** A tantárgyak és feladatok mentése, illetve betöltése egy bináris fájlból. */
public class AdatTarolo {
    private static final String AZONOSITO = "TANULASTERVEZO";
    private static final int FORMATUM_VERZIO = 1;
    private static final int MAX_ELEMSZAM = 100_000;
    private final Path fajl;

    public AdatTarolo(Path fajl) {
        this.fajl = fajl.toAbsolutePath();
    }

    public List<Tantargy> betoltes() throws TarolasiKivetel {
        if (Files.notExists(fajl)) {
            return new ArrayList<>();
        }
        try (DataInputStream be = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(fajl)))) {
            if (!AZONOSITO.equals(be.readUTF()) || be.readInt() != FORMATUM_VERZIO) {
                throw new IOException("Ismeretlen fájlformátum vagy verzió.");
            }
            int tantargySzam = ervenyesElemszam(be.readInt());
            List<Tantargy> eredmeny = new ArrayList<>();
            for (int i = 0; i < tantargySzam; i++) {
                Tantargy tantargy = new Tantargy(be.readUTF());
                int feladatSzam = ervenyesElemszam(be.readInt());
                for (int j = 0; j < feladatSzam; j++) {
                    tantargy.feladatHozzaadasa(new TanulasiFeladat(be.readUTF(), be.readInt()));
                }
                eredmeny.add(tantargy);
            }
            if (be.read() != -1) {
                throw new IOException("A fájl váratlan többletadatot tartalmaz.");
            }
            return eredmeny;
        } catch (IOException | IllegalArgumentException e) {
            throw new TarolasiKivetel("Nem sikerült betölteni az adatfájlt: " + fajl, e);
        }
    }

    public void mentes(List<Tantargy> tantargyak) throws TarolasiKivetel {
        Path ideiglenes = null;
        try {
            ervenyesElemszam(tantargyak.size());
            for (Tantargy tantargy : tantargyak) {
                ervenyesElemszam(tantargy.getFeladatok().size());
            }
            ideiglenes = Files.createTempFile(fajl.getParent(), "tanulastervezo-", ".tmp");
            try (DataOutputStream ki = new DataOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(ideiglenes)))) {
                ki.writeUTF(AZONOSITO);
                ki.writeInt(FORMATUM_VERZIO);
                ki.writeInt(tantargyak.size());
                for (Tantargy tantargy : tantargyak) {
                    ki.writeUTF(tantargy.getNev());
                    List<TanulasiFeladat> feladatok = tantargy.getFeladatok();
                    ki.writeInt(feladatok.size());
                    for (TanulasiFeladat feladat : feladatok) {
                        ki.writeUTF(feladat.getNev());
                        ki.writeInt(feladat.getBecsultIdoPerc());
                    }
                }
            }
            try {
                Files.move(ideiglenes, fajl, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(ideiglenes, fajl, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new TarolasiKivetel("Nem sikerült elmenteni az adatokat: " + fajl, e);
        } finally {
            if (ideiglenes != null) {
                try {
                    Files.deleteIfExists(ideiglenes);
                } catch (IOException ignored) {
                    // A mentés eredményét nem írjuk felül egy takarítási hibával.
                }
            }
        }
    }

    private static int ervenyesElemszam(int ertek) throws IOException {
        if (ertek < 0 || ertek > MAX_ELEMSZAM) {
            throw new IOException("Érvénytelen elemszám az adatfájlban.");
        }
        return ertek;
    }
}
