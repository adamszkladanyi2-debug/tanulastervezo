package hu.tanulastervezo;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AjanlasiStrategiaTest {
    private static final LocalDate MA = LocalDate.of(2026, 11, 25);
    private Tantargy tantargy(TanulasiFeladat... feladatok) {
        Tantargy t = new Tantargy("Programozás");
        for (TanulasiFeladat f : feladatok) t.feladatHozzaadasa(f);
        return t;
    }
    private TanulasiFeladat gy(String nev, int perc, LocalDate hatarido, Prioritas prioritas) {
        return new Gyakorlas(nev, perc, hatarido, prioritas);
    }

    @Test void uresEsCsakBefejezettFeladatnalNincsAjanlas() throws Exception {
        AjanlasiStrategia[] strategiak = {new HataridoStrategia(), new IdoStrategia()};
        TanulasiFeladat kesz = gy("Kész", 20, MA, Prioritas.MAGAS);
        kesz.befejezes();
        for (AjanlasiStrategia s : strategiak) {
            assertTrue(s.ajanlas(List.of(), 45, MA).isEmpty());
            assertTrue(s.ajanlas(List.of(tantargy(kesz)), 45, MA).isEmpty());
        }
    }

    @Test void hataridoLegkorabbiLejartIsSzamitEsMindenkeppenNyitott() throws Exception {
        TanulasiFeladat korai = gy("Lejárt", 90, MA.minusDays(1), Prioritas.ALACSONY);
        TanulasiFeladat kesz = gy("Kész", 20, MA.minusDays(10), Prioritas.MAGAS);
        kesz.befejezes();
        TanulasiFeladat masik = gy("Későbbi", 30, MA.plusDays(1), Prioritas.MAGAS);
        Ajanlas a = new HataridoStrategia().ajanlas(List.of(tantargy(korai, kesz, masik)), 45, MA).orElseThrow();
        assertSame(korai, a.feladat());
        assertEquals(45, a.munkaPerc());
        assertTrue(a.indoklas().contains("lejárt"));
    }

    @Test void hataridoNelkulAMagasabbPrioritasValaszt() {
        TanulasiFeladat alacsony = gy("Alacsony", 20, null, Prioritas.ALACSONY);
        TanulasiFeladat magas = gy("Magas", 30, null, Prioritas.MAGAS);
        Ajanlas a = new HataridoStrategia().ajanlas(List.of(tantargy(alacsony, magas)), 45, MA).orElseThrow();
        assertSame(magas, a.feladat());
        assertTrue(a.indoklas().contains("prioritás"));
    }

    @Test void egyezoHataridonelAMagasabbPrioritasValaszt() {
        TanulasiFeladat elso = gy("Alacsony", 20, MA, Prioritas.ALACSONY);
        TanulasiFeladat masodik = gy("Magas", 30, MA, Prioritas.MAGAS);
        assertSame(masodik, new HataridoStrategia().ajanlas(List.of(tantargy(elso, masodik)), 45, MA).orElseThrow().feladat());
    }

    @Test void idoStrategiaABeferokKozulALeghosszabbatValasztja() {
        TanulasiFeladat hosszu = gy("Hosszú", 60, MA, Prioritas.MAGAS);
        TanulasiFeladat rovid = gy("Rövid", 20, null, Prioritas.MAGAS);
        TanulasiFeladat illik = gy("Illik", 40, null, Prioritas.ALACSONY);
        Ajanlas a = new IdoStrategia().ajanlas(List.of(tantargy(hosszu, rovid, illik)), 45, MA).orElseThrow();
        assertSame(illik, a.feladat());
        assertEquals(40, a.munkaPerc());
        assertTrue(a.indoklas().contains("belefér"));
    }

    @Test void idoStrategiaHaSemmiNemFerBeReszfeladatotAjanl() {
        TanulasiFeladat hosszu = gy("Hosszú", 80, MA, Prioritas.MAGAS);
        TanulasiFeladat rovidebb = gy("Rövidebb", 50, null, Prioritas.ALACSONY);
        Ajanlas a = new IdoStrategia().ajanlas(List.of(tantargy(hosszu, rovidebb)), 30, MA).orElseThrow();
        assertSame(rovidebb, a.feladat());
        assertEquals(30, a.munkaPerc());
        assertTrue(a.indoklas().contains("részben"));
    }

    @Test void idoStrategiaAFennmaradoIdotHasznalja() throws Exception {
        TanulasiFeladat feladat = gy("Feladat", 60, null, Prioritas.MAGAS);
        feladat.haladasRogzitese(35);
        Ajanlas a = new IdoStrategia().ajanlas(List.of(tantargy(feladat)), 30, MA).orElseThrow();
        assertEquals(25, a.munkaPerc());
    }

    @Test void tullepettBecslesuNyitottFeladatIsAjanlhato() throws Exception {
        TanulasiFeladat feladat = gy("Túlcsúszott", 20, null, Prioritas.MAGAS);
        feladat.haladasRogzitese(25);
        for (AjanlasiStrategia s : List.of(new HataridoStrategia(), new IdoStrategia())) {
            assertEquals(30, s.ajanlas(List.of(tantargy(feladat)), 30, MA).orElseThrow().munkaPerc());
        }
        assertTrue(new IdoStrategia().ajanlas(List.of(tantargy(feladat)), 30, MA).orElseThrow().indoklas().contains("ismeretlen"));
    }

    @Test void egyformaIdonelPrioritasEsHataridoDont() {
        TanulasiFeladat elso = gy("Későbbi", 25, MA.plusDays(2), Prioritas.MAGAS);
        TanulasiFeladat masodik = gy("Korábbi", 25, MA.plusDays(1), Prioritas.MAGAS);
        assertSame(masodik, new IdoStrategia().ajanlas(List.of(tantargy(elso, masodik)), 30, MA).orElseThrow().feladat());
    }

    @Test void nemPozitivIdotElutasit() {
        for (AjanlasiStrategia s : List.of(new HataridoStrategia(), new IdoStrategia()))
            assertThrows(IllegalArgumentException.class, () -> s.ajanlas(List.of(), 0, MA));
    }
}
