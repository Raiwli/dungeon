package model;

import java.util.*;

public final class Jeu {
    private static final List<String> PLAN = List.of(
        "#########################",
        "#H..#.....#...G#....g...#",
        "#.#.#.###.#.##.#.####.#.#",
        "#.#...#K#...#..#....#.#.#",
        "#.#####.#####.###.#.#.#.#",
        "#...g...#...#.....#.#G#.#",
        "###.###.#.#.#####.#.###.#",
        "#G#.#...#.#...P.#.#.....#",
        "#.#.#.###.#####.#.#####D#",
        "#...#.....#...#.#...#..f#",
        "#.#######.#.#.#.###.#.#.#",
        "#.....f.#...#.#...#.#.#.#",
        "#.###.#.#####.###.#.#.#P#",
        "#..P#.#.......#G..#..##E#",
        "#########################");
    private final Map<Position, Case> cases = new HashMap<>();
    private final Map<Position, Objet> objets = new HashMap<>();
    private final List<Monstre> monstres = new ArrayList<>();
    private Heros heros;
    private int tour;
    private int vaincus;

    public Jeu() { this(new Random()); }
    Jeu(Random hasard) { this(PLAN, hasard); }

    Jeu(List<String> plan, Random hasard) {
        for (int y = 0; y < plan.size(); y++) {
            for (int x = 0; x < plan.get(y).length(); x++) {
                Position p = new Position(x,y);
                cases.put(p, Terrain.SOL);
                switch (plan.get(y).charAt(x)) {
                    case '#' -> cases.put(p, Terrain.MUR);
                    case 'D' -> cases.put(p, new Porte());
                    case 'E' -> cases.put(p, Terrain.SORTIE);
                    case 'H' -> heros = new Heros(p);
                    case 'K' -> objets.put(p, Objet.CLE);
                    case 'G' -> objets.put(p, Objet.OR);
                    case 'P' -> objets.put(p, Objet.POTION);
                    case 'g' -> monstres.add(new Gobelin(p, hasard));
                    case 'f' -> monstres.add(new Fantome(p));
                    case '.' -> { }
                    default -> throw new IllegalArgumentException("Case inconnue " + p);
                }
            }
        }
    }

    public int largeur() { return PLAN.getFirst().length(); }
    public int hauteur() { return PLAN.size(); }
    public int tour() { return tour; }
    public int vaincus() { return vaincus; }
    public Heros heros() { return heros; }
    public List<Monstre> monstres() { return List.copyOf(monstres); }
    public String terrain(Position p) { return cases.get(p).nom(); }
    public Optional<String> objet(Position p) {
        return Optional.ofNullable(objets.get(p)).map(Objet::name);
    }

    public boolean gagne() { return cases.get(heros.position()).victoire(); }
    public boolean perdu() { return heros.vies() == 0; }

    private Optional<Monstre> occupant(Position p) {
        return monstres.stream().filter(m -> m.position().equals(p)).findFirst();
    }

    boolean accessible(Position p) {
        return cases.getOrDefault(p, Terrain.MUR).librePourMonstre() && occupant(p).isEmpty();
    }

    public void jouer(int dx, int dy) {
        if (gagne() || perdu()) return;
        Position ici = heros.position();
        Position cible = new Position(ici.x()+dx, ici.y()+dy);
        if (!ici.equals(cible)) {
            if (!ici.voisins().contains(cible)) throw new IllegalArgumentException();
            occupant(cible).ifPresentOrElse(m -> {
                if (m.frapper()) {
                    monstres.remove(m);
                    vaincus++;
                }
            }, () -> avancer(cible));
        }
        tour++;
        for (Monstre m : monstres) m.agir(this);
    }

    private void avancer(Position cible) {
        if (cases.getOrDefault(cible, Terrain.MUR).entrer(heros)) {
            heros.avancer(cible);
            Objet objet = objets.remove(cible);
            if (objet != null) objet.appliquer(heros);
        }
    }
}
