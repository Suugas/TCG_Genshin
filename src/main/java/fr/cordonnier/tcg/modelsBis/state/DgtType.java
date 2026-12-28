package fr.cordonnier.tcg.modelsBis.state;

public enum DgtType {
    PYRO, HYDRO, CRYO, ELECTRO, GEO, ANEMO, DENDRO, PHYSICAL, PIERCING;

    public Element element() {
        return this == PHYSICAL || this == PIERCING ? null : Element.valueOf(name());
    }
}
