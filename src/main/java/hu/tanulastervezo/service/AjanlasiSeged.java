package hu.tanulastervezo.service;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
/** Az ajánlási módok közös segédfüggvényei. */
final class AjanlasiSeged {
    record Jelolt(Tantargy tantargy, TanulasiFeladat feladat) { }
    private AjanlasiSeged() { }
    static List<Jelolt> nyitottFeladatok(List<Tantargy> tantargyak, int percek, LocalDate maiNap) {
        if (percek <= 0) throw new IllegalArgumentException("A rendelkezésre álló idő legyen pozitív.");
        if (maiNap == null || tantargyak == null) throw new IllegalArgumentException("Hiányzó bemeneti adat.");
        List<Jelolt> eredmeny = new ArrayList<>();
        for (Tantargy tantargy : tantargyak)
            for (TanulasiFeladat feladat : tantargy.getFeladatok())
                if (!feladat.isBefejezve()) eredmeny.add(new Jelolt(tantargy, feladat));
        return eredmeny;
    }
    static int javasoltPerc(TanulasiFeladat feladat, int rendelkezesreAlloPerc) {
        int hatralevo = feladat.getHatralevoBecsultPerc();
        // Túllépett becslésnél a további szükséges idő ismeretlen.
        return hatralevo == 0 ? rendelkezesreAlloPerc : Math.min(hatralevo, rendelkezesreAlloPerc);
    }
    static final Comparator<Jelolt> PRIORITAS = Comparator.comparingInt(
            (Jelolt j) -> j.feladat().getPrioritas().ordinal()).reversed();
    static final Comparator<Jelolt> HATARIDO = Comparator.comparing(
            (Jelolt j) -> j.feladat().getHatarido(), Comparator.nullsLast(Comparator.naturalOrder()));
}
