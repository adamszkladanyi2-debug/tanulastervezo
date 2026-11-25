package hu.tanulastervezo;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class AdatTaroloTest {
    @TempDir Path konyvtar;

    @Test
    void megNemLetezoFajlbolUresListavalIndul() throws Exception {
        AdatTarolo tarolo = new AdatTarolo(konyvtar.resolve("adatok.bin"));
        assertTrue(tarolo.betoltes().isEmpty());
    }

    @Test
    void elmentiEsVisszatoltiATantargyakatEsFeladatokat() throws Exception {
        AdatTarolo tarolo = new AdatTarolo(konyvtar.resolve("adatok.bin"));
        Tantargy tantargy = new Tantargy("Programozás 2");
        tantargy.feladatHozzaadasa(new Gyakorlas("Öröklés gyakorlása", 45));
        Tantargy ures = new Tantargy("Matematika");
        tarolo.mentes(List.of(tantargy, ures));
        List<Tantargy> betoltott = tarolo.betoltes();
        assertEquals(2, betoltott.size());
        assertEquals("Programozás 2", betoltott.get(0).getNev());
        assertEquals("Öröklés gyakorlása", betoltott.get(0).getFeladatok().get(0).getNev());
        assertEquals(45, betoltott.get(0).getFeladatok().get(0).getBecsultIdoPerc());
        assertTrue(betoltott.get(1).getFeladatok().isEmpty());
    }

    @Test
    void hibasFajlBetoltesenelKiveteltDobEsNemIrjaFelul() throws Exception {
        Path fajl = konyvtar.resolve("adatok.bin");
        byte[] hibas = {1, 2, 3, 4};
        Files.write(fajl, hibas);
        assertThrows(TarolasiKivetel.class, () -> new AdatTarolo(fajl).betoltes());
        assertArrayEquals(hibas, Files.readAllBytes(fajl));
    }

    @Test
    void nemLetezoKonyvtarbaNemSikerulMenteni() {
        AdatTarolo tarolo = new AdatTarolo(konyvtar.resolve("hiányzik/adatok.bin"));
        assertThrows(TarolasiKivetel.class, () -> tarolo.mentes(List.of()));
    }
}
