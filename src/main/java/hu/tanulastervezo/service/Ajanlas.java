package hu.tanulastervezo.service;

import hu.tanulastervezo.domain.*;
import hu.tanulastervezo.service.*;
import hu.tanulastervezo.persistence.*;
/** Egy választott feladat, a tervezett munkaidő és az indoklás. */
public record Ajanlas(Tantargy tantargy, TanulasiFeladat feladat, int munkaPerc, String indoklas) { }
