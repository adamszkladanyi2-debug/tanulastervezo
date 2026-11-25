package hu.tanulastervezo;

public enum Prioritas {
    ALACSONY("alacsony"), KOZEPES("közepes"), MAGAS("magas");
    private final String megnevezes;
    Prioritas(String megnevezes) { this.megnevezes = megnevezes; }
    public String getMegnevezes() { return megnevezes; }
}
