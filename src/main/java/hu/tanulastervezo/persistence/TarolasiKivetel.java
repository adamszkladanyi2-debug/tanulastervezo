package hu.tanulastervezo.persistence;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;

/** A tanulási adatok mentése vagy betöltése nem sikerült. */
public class TarolasiKivetel extends Exception {
    public TarolasiKivetel(String uzenet, Throwable ok) {
        super(uzenet, ok);
    }
}
