package hu.tanulastervezo;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.persistence.*;
import java.io.DataOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class SzovegesTarolasTest {
    @TempDir Path konyvtar;

    @Test void olvashatoUtf8SzovegEsVisszatolthetoSpecialisKarakterekkel() throws Exception {
        Path fajl = konyvtar.resolve("adat.txt");
        Tantargy t = new Tantargy("Árvíztűrő = próba");
        TanulasiFeladat f = new Beadando("Feladat: A\\B", 75, LocalDate.of(2026, 11, 29), Prioritas.MAGAS);
        f.haladasRogzitese(12); t.feladatHozzaadasa(f);
        AdatTarolo tarolo = new AdatTarolo(fajl);
        tarolo.mentes(List.of(t));
        String szoveg = Files.readString(fajl, StandardCharsets.UTF_8);
        assertTrue(szoveg.contains("azonosito=TANULASTERVEZO"));
        assertTrue(szoveg.contains("Árvíztűrő"));
        TanulasiFeladat kapott = tarolo.betoltes().get(0).getFeladatok().get(0);
        assertEquals("Feladat: A\\B", kapott.getNev());
        assertEquals(12, kapott.getRaforditottPerc());
        assertEquals(LocalDate.of(2026, 11, 29), kapott.getHatarido());
    }

    @Test void regiKettesBinarisFormatumMegmaradBetolteskor() throws Exception {
        Path fajl = konyvtar.resolve("regi.bin");
        try (DataOutputStream ki = new DataOutputStream(Files.newOutputStream(fajl))) {
            ki.writeUTF("TANULASTERVEZO"); ki.writeInt(2); ki.writeInt(1);
            ki.writeUTF("Prog 2."); ki.writeInt(1);
            ki.writeUTF("GYAKORLAS"); ki.writeUTF("Gyakorlás általános"); ki.writeInt(45);
            ki.writeBoolean(false); ki.writeUTF("KOZEPES"); ki.writeInt(23); ki.writeBoolean(false);
        }
        byte[] eredeti = Files.readAllBytes(fajl);
        List<Tantargy> betoltott = new AdatTarolo(fajl).betoltes();
        assertEquals(23, betoltott.get(0).getFeladatok().get(0).getRaforditottPerc());
        assertArrayEquals(eredeti, Files.readAllBytes(fajl));
        Path uj = konyvtar.resolve("adat.txt");
        new AdatTarolo(uj).mentes(betoltott);
        assertEquals(23, new AdatTarolo(uj).betoltes().get(0).getFeladatok().get(0).getRaforditottPerc());
        assertArrayEquals(eredeti, Files.readAllBytes(fajl));
    }

    @Test void hianyosSzovegetNemFogadElEsNemIrjaFelul() throws Exception {
        Path fajl = konyvtar.resolve("hibas.txt");
        String eredeti = "azonosito=TANULASTERVEZO\nverzio=3\ntantargyak=1\n";
        Files.writeString(fajl, eredeti);
        assertThrows(TarolasiKivetel.class, () -> new AdatTarolo(fajl).betoltes());
        assertEquals(eredeti, Files.readString(fajl));
    }

    @Test void ismeretlenSzovegesVerziotElutasit() throws Exception {
        Path fajl = konyvtar.resolve("hibas.txt");
        Files.writeString(fajl, "azonosito=TANULASTERVEZO\nverzio=99\ntantargyak=0\n");
        assertThrows(TarolasiKivetel.class, () -> new AdatTarolo(fajl).betoltes());
    }
}
