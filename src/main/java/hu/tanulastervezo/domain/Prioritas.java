package hu.tanulastervezo.domain;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;

public enum Prioritas {
    ALACSONY("alacsony"), KOZEPES("közepes"), MAGAS("magas");
    private final String megnevezes;
    Prioritas(String megnevezes) { this.megnevezes = megnevezes; }
    public String getMegnevezes() { return megnevezes; }
}
