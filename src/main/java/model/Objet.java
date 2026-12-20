package model;

enum Objet {
    CLE { void appliquer(Heros h) { h.prendreCle(); } },
    OR { void appliquer(Heros h) { h.enrichir(); } },
    POTION { void appliquer(Heros h) { h.soigner(); } };

    abstract void appliquer(Heros h);
}
