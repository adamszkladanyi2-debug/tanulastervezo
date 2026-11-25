package hu.tanulastervezo.domain;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Egy tantárgy és a hozzá tartozó tanulási feladatok. */
public class Tantargy {
    private final String nev;
    private final List<TanulasiFeladat> feladatok = new ArrayList<>();

    public Tantargy(String nev) {
        if (nev == null || nev.isBlank()) {
            throw new IllegalArgumentException("A tantárgy neve nem lehet üres.");
        }
        this.nev = nev.strip();
    }

    public String getNev() {
        return nev;
    }

    public void feladatHozzaadasa(TanulasiFeladat feladat) {
        feladatok.add(Objects.requireNonNull(feladat, "A feladat nem lehet null."));
    }

    /** Csak ebből a tantárgyból távolítja el a feladatot. */
    public boolean feladatTorlese(TanulasiFeladat feladat) {
        return feladatok.remove(feladat);
    }

    public List<TanulasiFeladat> getFeladatok() {
        return List.copyOf(feladatok);
    }
}
