package fr.cordonnier.tcg.modelsBis.state;

public enum Element {
    PYRO, HYDRO, ANEMO, ELECTRO, DENDRO, CRYO, GEO, OMNI, UNALIGNED, MATCHING, ENERGY;

    /** Les 8 premières valeurs sont les faces d'un dé. */
    public static final int FACES = 8;
}
