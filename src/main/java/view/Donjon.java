package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import model.*;
import java.util.Map;

public class Donjon extends Application {
    private static final int TAILLE = 40;
    private static final String OR = "#ffcc70", MENTHE = "#67efd0", BLANC = "#f3f1ff",
            GRIS = "#a3adcd", ROSE = "#ff6689";
    private static final Map<String,String> MOTIFS = Map.of(
        "HEROS", "...www.../..wbbbw../.wbbbbbw./.wkkkkkw./.wkwwkwk./..bbbbb../.bbwwbbb./..w...w..",
        "GOBELIN", "g.......g/gg.ggg.gg/ggggggggg/.gkgkgkg./.ggggggg./..wkkkw../.ggggggg./..g...g..",
        "FANTOME", "...ppp.../..pwwwp../.pwwwwwp./.pwkkwkp./.pwkkwkp./.ppwwwpp./.ppppppp./.pp.p.pp.",
        "CLE", ".....yyy./....yy.yy/....yy.yy/...yyyyy./..yy...../.yyy...../yy.y...../.yy......",
        "OR", "...yyy.../..ywwwy../.ywyoyoy./.ywoyooy./.ywoyooy./.yoooooy./..yoooy../...yyy...",
        "POTION", "...www.../...rrr.../...w.w.../..w...w../.wrrrrrw./.rwwrrrr./.rrrrrrr./..rrrrr..",
        "PORTE", "..yyyyy../.yooyooy./.yooyooy./.yyyyyyy./.yykkkyy./.yyykyyyy./.yooyooy./.yooyooy.",
        "OUVERTE", "..yyyyy../.y.....y./.y.....y./.y.....y./.y.....y./.y.....y./.y.....y./.y.....y.",
        "SORTIE", "....m..../...mmm.../..mmmmm../.mm.m.mm./....m..../....m..../....m..../.mmmmmmm.",
        "COEUR", ".rr...rr./rrrr.rrrr/rwrrrrrrr/rrrrrrrrr/.rrrrrrr./..rrrrr../...rrr.../....r...."
    );
    private static final Map<Character,String> PALETTE = Map.of(
        'w',BLANC,'k',"#110f22",'b',"#42caff",'g',"#a2e268",'p',"#b28aff",
        'y',OR,'o',"#d98337",'r',ROSE,'m',MENTHE);
    private Jeu jeu = new Jeu();
    private final Canvas toile = new Canvas();
    private final GraphicsContext g = toile.getGraphicsContext2D();

    public void start(Stage stage) {
        toile.setManaged(false);
        Scene scene = new Scene(new StackPane(toile), Color.web("#0b0e1b"));
        scene.widthProperty().addListener(o -> dessiner(scene));
        scene.heightProperty().addListener(o -> dessiner(scene));
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case UP -> jeu.jouer(0,-1);
                case RIGHT -> jeu.jouer(1,0);
                case DOWN -> jeu.jouer(0,1);
                case LEFT -> jeu.jouer(-1,0);
                case SPACE -> jeu.jouer(0,0);
                case R -> jeu = new Jeu();
                case ESCAPE -> stage.close();
                default -> { return; }
            }
            dessiner(scene);
        });
        stage.setScene(scene);
        stage.setTitle("La Crypte d’Opale");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");
        stage.setFullScreen(true);
        stage.show();
        dessiner(scene);
    }

    private void rect(double x, double y, double w, double h, String couleur) {
        g.setFill(Color.web(couleur));
        g.fillRect(x,y,w,h);
    }

    private void motif(String nom, double x, double y, double pas) {
        int ligne = 0;
        for (String rang : MOTIFS.get(nom).split("/")) {
            for (int i=0; i<rang.length(); i++) {
                String couleur = PALETTE.get(rang.charAt(i));
                if (couleur != null) rect(x+i*pas,y+ligne*pas,pas+.2,pas+.2,couleur);
            }
            ligne++;
        }
    }

    private void mur(int x, int y) {
        rect(x,y,40,40,"#24243e");
        rect(x+1,y+1,38,33,"#444767");
        rect(x+1,y+1,38,3,"#626787");
        rect(x+1,y+17,38,2,"#30334e");
        rect(x+12,y+4,2,13,"#30334e");
        rect(x+28,y+19,2,15,"#30334e");
        rect(x+3,y+20,24,2,"#555978");
    }

    private void dessiner(Scene scene) {
        double largeur = jeu.largeur()*TAILLE, hauteur = jeu.hauteur()*TAILLE;
        double echelle = Math.min(scene.getWidth()/(largeur+348),scene.getHeight()/(hauteur+48));
        if (echelle <= 0) return;
        toile.setWidth(scene.getWidth());
        toile.setHeight(scene.getHeight());
        g.setTransform(echelle,0,0,echelle,(scene.getWidth()-(largeur+300)*echelle)/2,
                (scene.getHeight()-hauteur*echelle)/2);
        rect(0,0,largeur,hauteur,"#12162a");
        Map<String,Runnable> fonds = Map.of("SOL", () -> {}, "MUR", () -> mur(0,0),
                "SORTIE", () -> rect(0,0,40,40,"#124743"));
        for (int j=0; j<jeu.hauteur(); j++) {
            for (int i=0; i<jeu.largeur(); i++) {
                Position p = new Position(i,j);
                g.save();
                g.translate(i*TAILLE,j*TAILLE);
                rect(1,1,39,39,"#191d33");
                String terrain = jeu.terrain(p);
                fonds.getOrDefault(terrain, () -> {}).run();
                if (MOTIFS.containsKey(terrain)) motif(terrain,6,7,3);
                jeu.objet(p).ifPresent(n -> motif(n,6,7,3));
                g.restore();
            }
        }
        for (Monstre m : jeu.monstres()) {
            int x = m.position().x()*TAILLE, y = m.position().y()*TAILLE;
            rect(x+4,y+3,32,34,"#191d33");
            motif(m.nom(),x+6,y+5,3);
            for (int i=0; i<m.vies(); i++) rect(x+12+i*9,y+32,7,3,ROSE);
        }
        Position h = jeu.heros().position();
        rect(h.x()*TAILLE,h.y()*TAILLE,40,40,"#20537a");
        motif("HEROS",h.x()*TAILLE+2,h.y()*TAILLE+4,4);
        g.translate(largeur+20,0);
        panneau();
    }

    private void texte(String s, int x, int y, int taille, String couleur) {
        g.setFont(Font.font("SansSerif",FontWeight.BOLD,taille));
        g.setFill(Color.web(couleur));
        g.fillText(s,x,y);
    }

    private void panneau() {
        Heros h = jeu.heros();
        rect(0,0,280,600,"#191d33");
        rect(0,0,280,4,MENTHE);
        texte("LA CRYPTE",22,45,28,BLANC);
        texte("D’OPALE",22,76,28,MENTHE);
        texte("TOUR   " + jeu.tour(),22,116,16,OR);
        for (int i=0; i<h.maximum(); i++) {
            g.setGlobalAlpha(.18);
            motif("COEUR",22+i*38,138,3);
        }
        g.setGlobalAlpha(1);
        for (int i=0; i<h.vies(); i++) motif("COEUR",22+i*38,138,3);
        texte(h.vies()+" / "+h.maximum()+" PV",167,158,16,BLANC);
        motif("CLE",22,190,3);
        texte(""+h.cles(),60,210,19,OR);
        motif("OR",154,190,3);
        texte(""+h.or(),191,210,19,OR);
        rect(22,236,236,1,"#444767");
        texte("Monstres vaincus",22,270,16,GRIS);
        texte(""+jeu.vaincus(),235,270,17,BLANC);
        texte("Monstres restants",22,301,16,GRIS);
        texte(""+jeu.monstres().size(),235,301,17,BLANC);
        rect(16,325,248,56,"#262d49");
        texte(jeu.gagne() ? "Victoire !" : jeu.perdu() ? "Défaite" : "En cours · Trouve la sortie",
                26,359,15,jeu.perdu() ? ROSE : MENTHE);
        texte("COMMANDES",22,426,14,GRIS);
        String[] touches = {"Flèches","Espace","R","Échap"};
        String[] actions = {"Bouger / frapper","Attendre","Recommencer","Quitter"};
        for (int i=0; i<touches.length; i++) {
            texte(touches[i],22,461+i*36,15,MENTHE);
            texte(actions[i],108,461+i*36,15,BLANC);
        }
    }

    public static void main(String[] args) { launch(args); }
}
