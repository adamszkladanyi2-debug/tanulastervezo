package hu.tanulastervezo.service;

import hu.tanulastervezo.domain.TanulasiFeladat;
import hu.tanulastervezo.domain.Tantargy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Az időhöz illő feladatot vagy több feladatból álló tervet készít. */
public class IdoStrategia implements AjanlasiStrategia {
    @Override
    public Optional<Ajanlas> ajanlas(List<Tantargy> tantargyak, int perc, LocalDate maiNap) {
        List<AjanlasiSeged.Jelolt> jeloltek = AjanlasiSeged.nyitottFeladatok(tantargyak, perc, maiNap);
        return valaszt(jeloltek, perc).map(j -> ajanlasKeszitese(j, perc));
    }

    /**
     * A rendelkezésre álló időből egymás után több feladatot ajánl.
     * Nem módosítja a feladatok állapotát vagy a rögzített haladást.
     */
    @Override
    public List<Ajanlas> tanulasiTerv(List<Tantargy> tantargyak, int perc, LocalDate maiNap) {
        List<AjanlasiSeged.Jelolt> jeloltek = AjanlasiSeged.nyitottFeladatok(tantargyak, perc, maiNap);
        List<Ajanlas> terv = new ArrayList<>();
        int maradek = perc;
        while (maradek > 0 && !jeloltek.isEmpty()) {
            AjanlasiSeged.Jelolt valasztott = valaszt(jeloltek, maradek).orElseThrow();
            Ajanlas ajanlas = ajanlasKeszitese(valasztott, maradek);
            terv.add(ajanlas);
            maradek -= ajanlas.munkaPerc();
            // Egy feladat csak egyszer szerepelhet, akkor is, ha több helyre lenne felvéve.
            jeloltek.removeIf(j -> j.feladat() == valasztott.feladat());
        }
        return List.copyOf(terv);
    }

    private Optional<AjanlasiSeged.Jelolt> valaszt(List<AjanlasiSeged.Jelolt> jeloltek, int perc) {
        Comparator<AjanlasiSeged.Jelolt> sorrend = Comparator
                .comparingInt((AjanlasiSeged.Jelolt j) -> kategoria(j.feladat(), perc))
                .thenComparingInt(j -> illeszkedes(j.feladat(), perc))
                .thenComparing(AjanlasiSeged.PRIORITAS)
                .thenComparing(AjanlasiSeged.HATARIDO);
        return jeloltek.stream().sorted(sorrend).findFirst();
    }

    private Ajanlas ajanlasKeszitese(AjanlasiSeged.Jelolt j, int perc) {
        TanulasiFeladat f = j.feladat();
        int hatralevo = f.getHatralevoBecsultPerc();
        String indok;
        if (hatralevo == 0)
            indok = "A becsült idő már elfogyott, de a feladat még nyitott; a további szükséges idő ismeretlen.";
        else if (hatralevo <= perc)
            indok = "A becslés szerint " + hatralevo + " perc van hátra; ez belefér a még rendelkezésre álló időbe.";
        else
            indok = "A becslés szerint " + hatralevo + " perc van hátra; most részben tudsz haladni vele.";
        return new Ajanlas(j.tantargy(), f, AjanlasiSeged.javasoltPerc(f, perc), indok);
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
