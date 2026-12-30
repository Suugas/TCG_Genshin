package fr.cordonnier.tcg.animations;

/** Animation d'une compétence : purement visuelle, les règles sont fournies par l'appelant. */
public interface Animation {
    /**
     * @param impact exécuté au moment où le coup touche
     * @param fin    exécuté quand l'animation est terminée
     */
    void jouer(Runnable impact, Runnable fin);
}
