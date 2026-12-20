package model;

interface Case {
    boolean entrer(Heros h);
    default boolean librePourMonstre() { return false; }
    default boolean victoire() { return false; }
    String nom();
}

enum Terrain implements Case {
    MUR { public boolean entrer(Heros h) { return false; } },
    SOL { public boolean librePourMonstre() { return true; } },
    SORTIE { public boolean victoire() { return true; } };

    public boolean entrer(Heros h) { return true; }
    public String nom() { return name(); }
}

final class Porte implements Case {
    private boolean ouverte;

    public boolean entrer(Heros h) {
        ouverte = ouverte || h.utiliserCle();
        return ouverte;
    }

    public String nom() { return ouverte ? "OUVERTE" : "PORTE"; }
}
