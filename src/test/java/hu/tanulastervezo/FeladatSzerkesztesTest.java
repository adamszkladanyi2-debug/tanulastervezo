package hu.tanulastervezo;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.persistence.*;
import hu.tanulastervezo.ui.Main;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class FeladatSzerkesztesTest {
    @TempDir Path konyvtar;

    @Test void modositasMegorziAHaladastEsAzAllapotot() throws Exception {
        TanulasiFeladat f = new Gyakorlas("Régi", 45);
        f.haladasRogzitese(23); f.befejezes();
        f.adatokModositasa(" Új ", 90, LocalDate.of(2026,12,1), Prioritas.MAGAS);
        assertEquals("Új", f.getNev()); assertEquals(90, f.getBecsultIdoPerc());
        assertEquals(LocalDate.of(2026,12,1), f.getHatarido()); assertEquals(Prioritas.MAGAS, f.getPrioritas());
        assertEquals(23, f.getRaforditottPerc()); assertTrue(f.isBefejezve());
    }
    @Test void hibasModositasNemValtoztatjaMegAzAdatokat() {
        TanulasiFeladat f = new Gyakorlas("Régi", 45);
        assertThrows(IllegalArgumentException.class, () -> f.adatokModositasa("Új", 0, null, Prioritas.MAGAS));
        assertThrows(IllegalArgumentException.class, () -> f.adatokModositasa(" ", 45, null, Prioritas.MAGAS));
        assertThrows(NullPointerException.class, () -> f.adatokModositasa("Új", 60, null, null));
        assertEquals("Régi", f.getNev()); assertEquals(45, f.getBecsultIdoPerc());
        assertEquals(Prioritas.KOZEPES, f.getPrioritas());
    }
    @Test void ujranyitashozBefejezettAllapotKellEsAHaladasMegmarad() throws Exception {
        TanulasiFeladat f = new Gyakorlas("T", 45); f.haladasRogzitese(23);
        assertThrows(FeladatKivetel.class, f::ujranyitas);
        f.befejezes(); f.ujranyitas(); f.haladasRogzitese(2);
        assertFalse(f.isBefejezve()); assertEquals(25, f.getRaforditottPerc());
    }
    @Test void egyFeladatKivehetoATantargybol() {
        Tantargy t = new Tantargy("T"); TanulasiFeladat f = new Gyakorlas("F", 30);
        t.feladatHozzaadasa(f); assertTrue(t.feladatTorlese(f));
        assertFalse(t.feladatTorlese(f)); assertTrue(t.getFeladatok().isEmpty());
    }
    @Test void menubolModositasUjranyitasEsElutasitottTorles() throws Exception {
        Tantargy t = new Tantargy("T"); TanulasiFeladat f = new Gyakorlas("F", 45);
        f.haladasRogzitese(23); t.feladatHozzaadasa(f);
        // Módosítunk, befejezünk, újranyitunk, végül elutasítjuk a törlést.
        String input = "8\n1\n1\nÚj név\n90\n2026-12-01\n3\nigen\n5\n1\n1\n10\n1\n1\n9\n1\n1\nnem\n0\n";
        AdatTarolo tarolo = new AdatTarolo(konyvtar.resolve("adat.txt"));
        try (Scanner sc = new Scanner(input)) { new Main(sc, tarolo, new ArrayList<>(List.of(t))).inditas(); }
        TanulasiFeladat mentett = tarolo.betoltes().get(0).getFeladatok().get(0);
        assertEquals("Új név", mentett.getNev()); assertEquals(90, mentett.getBecsultIdoPerc());
        assertEquals(LocalDate.of(2026,12,1), mentett.getHatarido()); assertEquals(Prioritas.MAGAS, mentett.getPrioritas());
        assertEquals(23, mentett.getRaforditottPerc()); assertFalse(mentett.isBefejezve());
    }
    @Test void menubolJovahagyottTorlesMentodik() throws Exception {
        Tantargy t = new Tantargy("T"); t.feladatHozzaadasa(new Gyakorlas("F", 45));
        AdatTarolo tarolo = new AdatTarolo(konyvtar.resolve("adat.txt"));
        try (Scanner sc = new Scanner("9\n1\n1\nigen\n0\n")) { new Main(sc, tarolo, new ArrayList<>(List.of(t))).inditas(); }
        assertTrue(tarolo.betoltes().get(0).getFeladatok().isEmpty());
    }
    @Test void menubenEnterMegorzesEsHataridoTorles() throws Exception {
        Tantargy t = new Tantargy("T");
        t.feladatHozzaadasa(new Beadando("F", 45, LocalDate.of(2026,12,1), Prioritas.MAGAS));
        AdatTarolo tarolo = new AdatTarolo(konyvtar.resolve("adat.txt"));
        try (Scanner sc = new Scanner("8\n1\n1\n\n\n-\n\nigen\n0\n")) { new Main(sc, tarolo, new ArrayList<>(List.of(t))).inditas(); }
        TanulasiFeladat f = tarolo.betoltes().get(0).getFeladatok().get(0);
        assertNull(f.getHatarido()); assertEquals("F", f.getNev()); assertEquals(45, f.getBecsultIdoPerc());
        assertEquals(Prioritas.MAGAS, f.getPrioritas());
    }
    @Test void elutasitottModositasNemValtoztat() {
        Tantargy t = new Tantargy("T"); t.feladatHozzaadasa(new Gyakorlas("F", 45));
        try (Scanner sc = new Scanner("8\n1\n1\nÚj\n60\n\n3\nnem\n0\n")) {
            new Main(sc, new AdatTarolo(konyvtar.resolve("adat.txt")), new ArrayList<>(List.of(t))).inditas();
        }
        assertEquals("F", t.getFeladatok().get(0).getNev());
        assertEquals(45, t.getFeladatok().get(0).getBecsultIdoPerc());
    }
}
