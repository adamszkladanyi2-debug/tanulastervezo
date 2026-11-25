package hu.tanulastervezo;

/** A tanulási adatok mentése vagy betöltése nem sikerült. */
public class TarolasiKivetel extends Exception {
    public TarolasiKivetel(String uzenet, Throwable ok) {
        super(uzenet, ok);
    }
}
