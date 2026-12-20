# La Crypte d’Opale

Avec un JDK 21 et Maven, lancer le jeu depuis ce dossier avec `mvn javafx:run`.

Déplace le héros bleu avec les **flèches**. Avance vers un monstre pour le frapper.
Ramasse la clé dorée, franchis la porte et rejoins la flèche turquoise.
**Espace** passe un tour, **R** recommence et **Échap** quitte le jeu.

## Conception

Le paquetage `model` fonctionne sans JavaFX. Les comportements sont répartis
entre les cases, les objets et les monstres pour éviter les tests de type.
Les objets occupent une couche distincte du terrain afin de rester en place
quand un monstre les recouvre.

- `Jeu` charge la carte, ordonne les actions et détermine la fin de partie.
- `Position` représente des coordonnées immuables et calcule les voisins et les distances.
- `Heros` gère la position, les vies et l’inventaire du joueur.
- `Case` définit les règles d’accès et de victoire.
- `Terrain` représente les murs, le sol et la sortie.
- `Porte` mémorise son ouverture après consommation d’une clé.
- `Objet` applique l’effet de chaque ramassage.
- `Monstre` centralise les déplacements, les blessures et les attaques.
- `Gobelin` choisit au hasard une destination autorisée.
- `Fantome` se rapproche du héros en respectant la priorité des directions.
- `view.Donjon` traduit les touches et dessine la grille et le panneau en pixel art.
- `model.Verification` teste les règles et rejoue un parcours gagnant avec un hasard reproductible.

## Vérification sans fenêtre

```sh
mvn test-compile
java -ea -cp target/classes:target/test-classes model.Verification
```

Sous Windows, remplacer le séparateur de chemins `:` par `;` et mettre le chemin complet entre guillemets.

[Consignes originales](SUJET.md) · [Démonstration de référence](dungeon_demo.mp4)
