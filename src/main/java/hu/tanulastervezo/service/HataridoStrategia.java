package hu.tanulastervezo.service;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
/** A legkorábbi határidő az első; egyezésnél a nagyobb prioritás dönt. */
public class HataridoStrategia implements AjanlasiStrategia {
    @Override
    public Optional<Ajanlas> ajanlas(List<Tantargy> tantargyak, int perc, LocalDate maiNap) {
        Comparator<AjanlasiSeged.Jelolt> sorrend = AjanlasiSeged.HATARIDO.thenComparing(AjanlasiSeged.PRIORITAS);
        return AjanlasiSeged.nyitottFeladatok(tantargyak, perc, maiNap).stream().sorted(sorrend).findFirst().map(j -> {
            TanulasiFeladat f = j.feladat();
            String indok;
            if (f.getHatarido() == null)
                indok = "Nincs határidős nyitott feladat; a prioritás alapján választottunk.";
            else if (f.getHatarido().isBefore(maiNap))
                indok = "Ez a legkorábbi határidős feladat; a határidő már lejárt: " + f.getHatarido() + ".";
            else if (f.getHatarido().equals(maiNap))
                indok = "Ez a legkorábbi határidős feladat; a határidő ma van: " + f.getHatarido() + ".";
            else indok = "Ez a legkorábbi határidős feladat: " + f.getHatarido() + ".";
            return new Ajanlas(j.tantargy(), f, AjanlasiSeged.javasoltPerc(f, perc), indok);
        });
    }
}
