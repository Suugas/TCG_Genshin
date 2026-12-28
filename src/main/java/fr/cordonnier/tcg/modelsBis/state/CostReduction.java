package fr.cordonnier.tcg.modelsBis.state;

/** Réduction utilisable un nombre limité de fois par manche. */
public class CostReduction {
    public final Element element;
    public final int perRound;
    public int usesLeft;

    public CostReduction(Element element, int perRound) {
        this.element = element;
        this.perRound = perRound;
        this.usesLeft = perRound;
    }

    public void newRound() { usesLeft = perRound; }
}
