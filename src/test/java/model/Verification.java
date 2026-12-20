package model;

import java.util.*;

public class Verification {
    private static Jeu ligne(String plan) {
        return new Jeu(List.of(plan), new Random(0));
    }

    public static void main(String[] args) {
        Jeu bloque = ligne("HD");
        bloque.jouer(1,0);
        assert bloque.tour() == 1 && bloque.heros().position().x() == 0;

        Jeu combat = ligne("HfPG");
        combat.jouer(1,0);
        assert combat.heros().vies() == 2 && combat.monstres().getFirst().vies() == 1;
        combat.jouer(1,0);
        assert combat.vaincus() == 1 && combat.heros().position().x() == 0;
        for (int i=0; i<3; i++) combat.jouer(1,0);
        assert combat.heros().vies() == 3 && combat.heros().or() == 10;

        Jeu piege = ligne("#Hg");
        piege.jouer(-1,0);
        for (int i=0; i<5; i++) piege.jouer(0,0);
        assert piege.perdu() && piege.tour() == 3;

        Jeu jeu = new Jeu(new Random(0));
        suivre(jeu, "DDDDRRRRRRUU");
        assert jeu.heros().cles() == 1;
        suivre(jeu, "DDLLLLLLUUUURRDDRRUURRRRDDRRUURRRDDLDDRRRRUURRDDDDRRRRDDDDDD");
        assert jeu.gagne() && jeu.heros().cles() == 0;
        int fin = jeu.tour();
        jeu.jouer(0,-1);
        assert jeu.tour() == fin;
        System.out.println("Victoire au tour " + fin);
    }

    private static void suivre(Jeu jeu, String chemin) {
        for (char c : chemin.toCharArray()) {
            int dx = c == 'R' ? 1 : c == 'L' ? -1 : 0;
            int dy = c == 'D' ? 1 : c == 'U' ? -1 : 0;
            Position depart = jeu.heros().position();
            // Répéter la direction après chaque coup porté.
            for (int i=0; i<5 && depart.equals(jeu.heros().position()); i++) {
                jeu.jouer(dx,dy);
                Set<Position> positions = new HashSet<>();
                for (Monstre m : jeu.monstres()) {
                    assert positions.add(m.position());
                    assert jeu.terrain(m.position()).equals("SOL");
                }
            }
            assert !depart.equals(jeu.heros().position()) : depart;
        }
    }
}
