package hu.tanulastervezo.domain;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;
import java.time.LocalDate;

public class Vizsga extends TanulasiFeladat {
    public Vizsga(String nev, int becsultIdoPerc, LocalDate hatarido, Prioritas prioritas) {
        super(nev, becsultIdoPerc, hatarido, prioritas);
    }
    @Override public String getTipus() { return "Vizsgafelkészülés"; }
    @Override public int getJavasoltSzakaszPerc() { return 40; }
}
