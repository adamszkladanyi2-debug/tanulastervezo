package hu.tanulastervezo.domain;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;

/** A feladat üzleti szabályaival ellentétes művelet. */
public class FeladatKivetel extends Exception {
    public FeladatKivetel(String uzenet) { super(uzenet); }
}
