package fr.cordonnier.tcg.modelsBis.state;

public record Cost(Element element, int qte) {
    public static Cost of(Element element, int qte) { return new Cost(element, qte); }
}
