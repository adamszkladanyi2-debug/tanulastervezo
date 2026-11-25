package hu.tanulastervezo;
import java.time.LocalDate;

public class Gyakorlas extends TanulasiFeladat {
    public Gyakorlas(String nev, int becsultIdoPerc) {
        this(nev, becsultIdoPerc, null, Prioritas.KOZEPES);
    }
    public Gyakorlas(String nev, int becsultIdoPerc, LocalDate hatarido, Prioritas prioritas) {
        super(nev, becsultIdoPerc, hatarido, prioritas);
    }
    @Override public String getTipus() { return "Gyakorlás"; }
    @Override public int getJavasoltSzakaszPerc() { return 25; }
}
