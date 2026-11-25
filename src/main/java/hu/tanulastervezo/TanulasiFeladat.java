package hu.tanulastervezo;

/** Egy feladat neve és a becsült idő percben. */
public class TanulasiFeladat {
    private final String nev;
    private final int becsultIdoPerc;

    public TanulasiFeladat(String nev, int becsultIdoPerc) {
        if (nev == null || nev.isBlank()) {
            throw new IllegalArgumentException("A feladat neve nem lehet üres.");
        }
        if (becsultIdoPerc <= 0) {
            throw new IllegalArgumentException("A becsült időnek pozitívnak kell lennie.");
        }
        this.nev = nev.strip();
        this.becsultIdoPerc = becsultIdoPerc;
    }

    public String getNev() {
        return nev;
    }

    public int getBecsultIdoPerc() {
        return becsultIdoPerc;
    }
}
