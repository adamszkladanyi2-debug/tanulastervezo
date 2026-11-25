package hu.tanulastervezo;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FeladatMukodesTest {
    @Test
    void tipusokPolimorfModonKulonbozoSzakasztJavasolnak() {
        TanulasiFeladat[] feladatok = {
            new Gyakorlas("Gyakorlás", 60, null, Prioritas.KOZEPES),
            new Beadando("Beadandó", 90, null, Prioritas.MAGAS),
            new Vizsga("Vizsga", 120, LocalDate.of(2026, 12, 1), Prioritas.MAGAS)
        };
        assertEquals(25, feladatok[0].getJavasoltSzakaszPerc());
        assertEquals(50, feladatok[1].getJavasoltSzakaszPerc());
        assertEquals(40, feladatok[2].getJavasoltSzakaszPerc());
        assertEquals("Vizsgafelkészülés", feladatok[2].getTipus());
    }

    @Test
    void reszletekbenRogzithetoAHaladasEsTulIsLephetiABecsleset() throws Exception {
        TanulasiFeladat feladat = new Gyakorlas("Gyakorlás", 45);
        feladat.haladasRogzitese(20);
        assertEquals(25, feladat.getHatralevoBecsultPerc());
        feladat.haladasRogzitese(30);
        assertEquals(50, feladat.getRaforditottPerc());
        assertEquals(0, feladat.getHatralevoBecsultPerc());
        assertFalse(feladat.isBefejezve());
    }

    @Test
    void hibasIdotEsBefejezettFeladatonMunkatElutasit() throws Exception {
        TanulasiFeladat feladat = new Gyakorlas("Gyakorlás", 45);
        assertThrows(FeladatKivetel.class, () -> feladat.haladasRogzitese(0));
        feladat.befejezes();
        assertThrows(FeladatKivetel.class, () -> feladat.haladasRogzitese(10));
        assertThrows(FeladatKivetel.class, feladat::befejezes);
    }
}
