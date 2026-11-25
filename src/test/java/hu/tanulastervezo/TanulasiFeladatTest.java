package hu.tanulastervezo;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TanulasiFeladatTest {
    @Test
    void eltaroljaANevetEsABecsultIdot() {
        TanulasiFeladat feladat = new Gyakorlas("  Öröklés gyakorlása  ", 45);
        assertEquals("Öröklés gyakorlása", feladat.getNev());
        assertEquals(45, feladat.getBecsultIdoPerc());
    }

    @Test
    void nemFogadElUresNevet() {
        assertThrows(IllegalArgumentException.class, () -> new Gyakorlas("  ", 45));
        assertThrows(IllegalArgumentException.class, () -> new Gyakorlas(null, 45));
    }

    @Test
    void nemFogadElNemPozitivIdot() {
        assertThrows(IllegalArgumentException.class, () -> new Gyakorlas("Gyakorlás", 0));
        assertThrows(IllegalArgumentException.class, () -> new Gyakorlas("Gyakorlás", -1));
    }
}
