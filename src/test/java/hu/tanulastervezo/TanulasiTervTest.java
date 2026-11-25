package hu.tanulastervezo;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TanulasiTervTest {
    private static final LocalDate MA = LocalDate.of(2026, 11, 25);
    private Tantargy tantargy(String nev, TanulasiFeladat feladat) {
        Tantargy t = new Tantargy(nev); t.feladatHozzaadasa(feladat); return t;
    }
    private TanulasiFeladat gyak(String nev, int ido) { return new Gyakorlas(nev, ido); }

    @Test void rovidFeladatUtanAHosszuraForditjaAMaradekIdot() throws Exception {
        TanulasiFeladat prog = gyak("Prog", 45);
        prog.haladasRogzitese(23); // 22 perc maradt
        TanulasiFeladat matek = new Vizsga("AI Matek", 240, null, Prioritas.MAGAS);
        List<Ajanlas> terv = new IdoStrategia().tanulasiTerv(List.of(tantargy("Prog 2", prog), tantargy("AI", matek)), 120, MA);
        assertEquals(2, terv.size());
        assertSame(prog, terv.get(0).feladat());
        assertEquals(22, terv.get(0).munkaPerc());
        assertSame(matek, terv.get(1).feladat());
        assertEquals(98, terv.get(1).munkaPerc());
        assertEquals(23, prog.getRaforditottPerc());
        assertEquals(0, matek.getRaforditottPerc());
    }
    @Test void huszonharomPercesFeladatUtanKilencvenhetPercMarad() {
        List<Ajanlas> terv = new IdoStrategia().tanulasiTerv(List.of(
                tantargy("Prog", gyak("Gyakorlat", 23)),
                tantargy("Matek", new Vizsga("Vizsga", 240, null, Prioritas.MAGAS))), 120, MA);
        assertEquals(List.of(23, 97), terv.stream().map(Ajanlas::munkaPerc).toList());
    }
    @Test void tobbRovidFeladatraEsReszfeladatraIsKeszitTervet() {
        Tantargy t = tantargy("Prog", gyak("Harminc", 30));
        t.feladatHozzaadasa(gyak("Huszonöt", 25));
        t.feladatHozzaadasa(gyak("Száz", 100));
        List<Ajanlas> terv = new IdoStrategia().tanulasiTerv(List.of(t), 80, MA);
        assertEquals(List.of(30, 25, 25), terv.stream().map(Ajanlas::munkaPerc).toList());
    }
    @Test void uresVagyBefejezettListabolNincsTerv() throws Exception {
        TanulasiFeladat kesz = gyak("Kész", 10); kesz.befejezes();
        assertTrue(new IdoStrategia().tanulasiTerv(List.of(), 20, MA).isEmpty());
        assertTrue(new IdoStrategia().tanulasiTerv(List.of(tantargy("T", kesz)), 20, MA).isEmpty());
    }
    @Test void azonositottFeladatNemSzerepelKetszer() {
        TanulasiFeladat ugyanaz = gyak("Közös", 15);
        List<Ajanlas> terv = new IdoStrategia().tanulasiTerv(List.of(tantargy("A", ugyanaz), tantargy("B", ugyanaz)), 45, MA);
        assertEquals(1, terv.size());
        assertEquals(15, terv.get(0).munkaPerc());
    }
    @Test void tullepettBecslesuFeladatraIdokeretetAd() throws Exception {
        TanulasiFeladat f = gyak("Túlcsúszott", 10); f.haladasRogzitese(10);
        List<Ajanlas> terv = new IdoStrategia().tanulasiTerv(List.of(tantargy("T", f)), 30, MA);
        assertEquals(30, terv.get(0).munkaPerc());
        assertTrue(terv.get(0).indoklas().contains("ismeretlen"));
    }
    @Test void egyFeladatnalAMaradekIdoNincsKihasznalva() {
        List<Ajanlas> terv = new IdoStrategia().tanulasiTerv(List.of(tantargy("T", gyak("Rövid", 20))), 100, MA);
        assertEquals(1, terv.size()); assertEquals(20, terv.get(0).munkaPerc());
    }
    @Test void nemPozitivIdoElutasitva() {
        assertThrows(IllegalArgumentException.class, () -> new IdoStrategia().tanulasiTerv(List.of(), 0, MA));
    }
}
