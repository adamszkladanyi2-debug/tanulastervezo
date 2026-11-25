package hu.tanulastervezo;
import java.time.LocalDate;

public class Beadando extends TanulasiFeladat {
    public Beadando(String nev, int becsultIdoPerc, LocalDate hatarido, Prioritas prioritas) {
        super(nev, becsultIdoPerc, hatarido, prioritas);
    }
    @Override public String getTipus() { return "Beadandó"; }
    @Override public int getJavasoltSzakaszPerc() { return 50; }
}
