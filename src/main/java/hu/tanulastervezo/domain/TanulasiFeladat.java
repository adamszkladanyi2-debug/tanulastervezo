package hu.tanulastervezo.domain;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;

import java.time.LocalDate;
import java.util.Objects;

/** A feladatok közös adatai és viselkedése. */
public abstract class TanulasiFeladat {
    private String nev;
    private int becsultIdoPerc;
    private LocalDate hatarido;
    private Prioritas prioritas;
    private int raforditottPerc;
    private boolean befejezve;

    protected TanulasiFeladat(String nev, int becsultIdoPerc, LocalDate hatarido, Prioritas prioritas) {
        adatokModositasa(nev, becsultIdoPerc, hatarido, prioritas);
    }

    /** Minden adatot ellenőriz, mielőtt bármelyiket megváltoztatná. */
    public final void adatokModositasa(String nev, int becsultIdoPerc, LocalDate hatarido, Prioritas prioritas) {
        if (nev == null || nev.isBlank()) throw new IllegalArgumentException("A feladat neve nem lehet üres.");
        if (becsultIdoPerc <= 0) throw new IllegalArgumentException("A becsült időnek pozitívnak kell lennie.");
        Objects.requireNonNull(prioritas, "A prioritás nem lehet null.");
        this.nev = nev.strip();
        this.becsultIdoPerc = becsultIdoPerc;
        this.hatarido = hatarido;
        this.prioritas = prioritas;
    }

    public String getNev() { return nev; }
    public int getBecsultIdoPerc() { return becsultIdoPerc; }
    public LocalDate getHatarido() { return hatarido; }
    public Prioritas getPrioritas() { return prioritas; }
    public int getRaforditottPerc() { return raforditottPerc; }
    public boolean isBefejezve() { return befejezve; }
    public int getHatralevoBecsultPerc() { return Math.max(0, becsultIdoPerc - raforditottPerc); }

    public void haladasRogzitese(int perc) throws FeladatKivetel {
        if (befejezve) throw new FeladatKivetel("Befejezett feladathoz nem rögzíthető új idő.");
        if (perc <= 0) throw new FeladatKivetel("A rögzített időnek pozitívnak kell lennie.");
        try { raforditottPerc = Math.addExact(raforditottPerc, perc); }
        catch (ArithmeticException e) { throw new FeladatKivetel("A rögzített idő túl nagy."); }
    }

    public void befejezes() throws FeladatKivetel {
        if (befejezve) throw new FeladatKivetel("A feladat már be van fejezve.");
        befejezve = true;
    }

    public void ujranyitas() throws FeladatKivetel {
        if (!befejezve) throw new FeladatKivetel("A feladat nincs befejezve.");
        befejezve = false;
    }

    /** Az altípus határozza meg a megjelenített feladattípust. */
    public abstract String getTipus();

    /** Az altípus által javasolt, megszakítás nélküli munkaidő maximuma. */
    public abstract int getJavasoltSzakaszPerc();
}
