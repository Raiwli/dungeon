package model;

import java.util.List;
import java.util.Random;

public abstract class Monstre {
    private Position position;
    private int vies;

    Monstre(Position p, int vies) {
        position = p;
        this.vies = vies;
    }

    public Position position() { return position; }
    public int vies() { return vies; }
    public abstract String nom();
    abstract Position choisir(List<Position> libres, Position cible);

    boolean frapper() { return --vies == 0; }

    void agir(Jeu jeu) {
        var libres = position.voisins().stream().filter(jeu::accessible).toList();
        if (libres.isEmpty()) return;
        Heros h = jeu.heros();
        Position choix = choisir(libres, h.position());
        if (choix.equals(h.position())) h.blesser();
        else position = choix;
    }
}

final class Gobelin extends Monstre {
    private static final int VIES = 1;
    private final Random hasard;

    Gobelin(Position p, Random hasard) {
        super(p, VIES);
        this.hasard = hasard;
    }

    public String nom() { return "GOBELIN"; }

    Position choisir(List<Position> libres, Position cible) {
        return libres.get(hasard.nextInt(libres.size()));
    }
}

final class Fantome extends Monstre {
    private static final int VIES = 2;

    Fantome(Position p) { super(p, VIES); }
    public String nom() { return "FANTOME"; }

    Position choisir(List<Position> libres, Position cible) {
        Position meilleur = position();
        for (Position p : libres)
            if (p.distance(cible) < meilleur.distance(cible)) meilleur = p;
        return meilleur;
    }
}
