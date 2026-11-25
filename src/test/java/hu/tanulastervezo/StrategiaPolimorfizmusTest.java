package hu.tanulastervezo;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StrategiaPolimorfizmusTest {
    @Test void egyformaInterfeszenKetfeleTervKerheto() {
        Tantargy t = new Tantargy("Tanulás");
        t.feladatHozzaadasa(new Gyakorlas("Rövid", 22, null, Prioritas.KOZEPES));
        t.feladatHozzaadasa(new Vizsga("Vizsga", 240, LocalDate.of(2026, 11, 29), Prioritas.MAGAS));
        AjanlasiStrategia idos = new IdoStrategia();
        AjanlasiStrategia hataridos = new HataridoStrategia();
        List<Ajanlas> idoterv = idos.tanulasiTerv(List.of(t), 120, LocalDate.of(2026, 11, 25));
        List<Ajanlas> hataridoterv = hataridos.tanulasiTerv(List.of(t), 120, LocalDate.of(2026, 11, 25));
        assertEquals(List.of(22, 98), idoterv.stream().map(Ajanlas::munkaPerc).toList());
        assertEquals(1, hataridoterv.size());
        assertEquals("Vizsga", hataridoterv.get(0).feladat().getNev());
    }
    @Test void mindketStrategiaUresTervetAdNyitottFeladatNelkul() {
        for (AjanlasiStrategia s : List.of(new IdoStrategia(), new HataridoStrategia()))
            assertTrue(s.tanulasiTerv(List.of(), 30, LocalDate.of(2026, 11, 25)).isEmpty());
    }
}
