package hu.tanulastervezo.service;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
/** A befejezhető feladatok közül a legtöbb időt kitöltőt, egyébként a legrövidebbet választja. */
public class IdoStrategia implements AjanlasiStrategia {
    @Override
    public Optional<Ajanlas> ajanlas(List<Tantargy> tantargyak, int perc, LocalDate maiNap) {
        Comparator<AjanlasiSeged.Jelolt> sorrend = Comparator
                .comparingInt((AjanlasiSeged.Jelolt j) -> kategoria(j.feladat(), perc))
                .thenComparingInt(j -> illeszkedes(j.feladat(), perc))
                .thenComparing(AjanlasiSeged.PRIORITAS)
                .thenComparing(AjanlasiSeged.HATARIDO);
        return AjanlasiSeged.nyitottFeladatok(tantargyak, perc, maiNap).stream().sorted(sorrend).findFirst().map(j -> {
            TanulasiFeladat f = j.feladat();
            int hatralevo = f.getHatralevoBecsultPerc();
            String indok;
            if (hatralevo == 0)
                indok = "A becsült idő már elfogyott, de a feladat még nyitott; a további szükséges idő ismeretlen.";
            else if (hatralevo <= perc)
                indok = "A becslés szerint " + hatralevo + " perc van hátra; ez belefér, és a legtöbb rendelkezésre álló időt használja ki a beférő feladatok közül.";
            else
                indok = "Egyetlen ismert hátralévő idejű feladat sem fér bele teljesen; ez ezek közül a legrövidebb, amin részben haladhatsz.";
            return new Ajanlas(j.tantargy(), f, AjanlasiSeged.javasoltPerc(f, perc), indok);
        });
    }
    private int kategoria(TanulasiFeladat feladat, int perc) {
        int hatralevo = feladat.getHatralevoBecsultPerc();
        if (hatralevo == 0) return 2;
        return hatralevo <= perc ? 0 : 1;
    }
    private int illeszkedes(TanulasiFeladat feladat, int perc) {
        int hatralevo = feladat.getHatralevoBecsultPerc();
        return hatralevo > 0 && hatralevo <= perc ? -hatralevo : hatralevo;
    }
}
