package hu.tanulastervezo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TanulasiFeladatTest {
    @Test
    void eltaroljaANevetEsABecsultIdot() {
        TanulasiFeladat feladat = new TanulasiFeladat("  Öröklés gyakorlása  ", 45);
        assertEquals("Öröklés gyakorlása", feladat.getNev());
        assertEquals(45, feladat.getBecsultIdoPerc());
    }

    @Test
    void nemFogadElUresNevet() {
        assertThrows(IllegalArgumentException.class, () -> new TanulasiFeladat("  ", 45));
        assertThrows(IllegalArgumentException.class, () -> new TanulasiFeladat(null, 45));
    }

    @Test
    void nemFogadElNemPozitivIdot() {
        assertThrows(IllegalArgumentException.class, () -> new TanulasiFeladat("Gyakorlás", 0));
        assertThrows(IllegalArgumentException.class, () -> new TanulasiFeladat("Gyakorlás", -1));
    }
}
