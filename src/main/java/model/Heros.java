package model;

public final class Heros {
    private static final int MAX_VIES = 3;
    private static final int VALEUR_OR = 10;
    private int vies = MAX_VIES;
    private int cles;
    private int or;
    private Position position;

    Heros(Position depart) { position = depart; }

    public Position position() { return position; }
    public int vies() { return vies; }
    public int maximum() { return MAX_VIES; }
    public int cles() { return cles; }
    public int or() { return or; }

    void avancer(Position p) { position = p; }
    void blesser() { vies = Math.max(0, vies-1); }
    void soigner() { vies = Math.min(MAX_VIES, vies+1); }
    void enrichir() { or += VALEUR_OR; }
    void prendreCle() { cles++; }

    boolean utiliserCle() {
        if (cles == 0) return false;
        cles--;
        return true;
    }
}
