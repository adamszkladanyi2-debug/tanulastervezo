package hu.tanulastervezo;

/** A feladat üzleti szabályaival ellentétes művelet. */
public class FeladatKivetel extends Exception {
    public FeladatKivetel(String uzenet) { super(uzenet); }
}
