package hu.tanulastervezo;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;

import java.io.DataOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class AdatMigracioTest {
    @TempDir Path konyvtar;

    @Test
    void regiAdatokBetolthetokEsUjFormatumbanVisszamenthetok() throws Exception {
        Path fajl = konyvtar.resolve("adatok.bin");
        try (DataOutputStream ki = new DataOutputStream(Files.newOutputStream(fajl))) {
            ki.writeUTF("TANULASTERVEZO"); ki.writeInt(1); ki.writeInt(1);
            ki.writeUTF("Prog 2."); ki.writeInt(1);
            ki.writeUTF("Gyakorlás általános"); ki.writeInt(45);
        }
        AdatTarolo tarolo = new AdatTarolo(fajl);
        List<Tantargy> betoltott = tarolo.betoltes();
        TanulasiFeladat feladat = betoltott.get(0).getFeladatok().get(0);
        assertInstanceOf(Gyakorlas.class, feladat);
        assertEquals("Prog 2.", betoltott.get(0).getNev());
        assertEquals("Gyakorlás általános", feladat.getNev());
        assertEquals(45, feladat.getBecsultIdoPerc());
        assertNull(feladat.getHatarido());
        assertEquals(Prioritas.KOZEPES, feladat.getPrioritas());
        tarolo.mentes(betoltott);
        TanulasiFeladat ujbol = tarolo.betoltes().get(0).getFeladatok().get(0);
        assertEquals("Gyakorlás általános", ujbol.getNev());
        assertEquals(45, ujbol.getBecsultIdoPerc());
    }

    @Test
    void ujTipusokDatumaAllapotaEsHaladasaIsMegmarad() throws Exception {
        AdatTarolo tarolo = new AdatTarolo(konyvtar.resolve("adatok.bin"));
        Tantargy t = new Tantargy("Prog 2");
        TanulasiFeladat b = new Beadando("Projekt", 90, LocalDate.of(2026, 11, 29), Prioritas.MAGAS);
        b.haladasRogzitese(110);
        b.befejezes();
        t.feladatHozzaadasa(b);
        t.feladatHozzaadasa(new Vizsga("Vizsga", 120, null, Prioritas.ALACSONY));
        tarolo.mentes(List.of(t));
        List<TanulasiFeladat> eredmeny = tarolo.betoltes().get(0).getFeladatok();
        TanulasiFeladat kapott = eredmeny.get(0);
        assertInstanceOf(Beadando.class, kapott);
        assertEquals(LocalDate.of(2026, 11, 29), kapott.getHatarido());
        assertEquals(Prioritas.MAGAS, kapott.getPrioritas());
        assertEquals(110, kapott.getRaforditottPerc());
        assertTrue(kapott.isBefejezve());
        assertInstanceOf(Vizsga.class, eredmeny.get(1));
        assertNull(eredmeny.get(1).getHatarido());
    }
}
