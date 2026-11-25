package hu.tanulastervezo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TantargyTest {
    @Test
    void tantargyhozFeladatAdhato() {
        Tantargy tantargy = new Tantargy("Programozás 2");
        TanulasiFeladat feladat = new TanulasiFeladat("Gyakorlás", 30);
        tantargy.feladatHozzaadasa(feladat);
        assertEquals(1, tantargy.getFeladatok().size());
        assertSame(feladat, tantargy.getFeladatok().get(0));
    }

    @Test
    void nemFogadElUresNevet() {
        assertThrows(IllegalArgumentException.class, () -> new Tantargy("  "));
    }

    @Test
    void aKiadottListaNemModosithato() {
        Tantargy tantargy = new Tantargy("Programozás 2");
        assertThrows(UnsupportedOperationException.class, () ->
                tantargy.getFeladatok().add(new TanulasiFeladat("Gyakorlás", 30)));
        assertTrue(tantargy.getFeladatok().isEmpty());
    }
}
