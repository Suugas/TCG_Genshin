package fr.cordonnier.tcg.modelsBis.state;

import java.util.EnumSet;
import java.util.Set;

public class Support {
    public final CardInfo card;
    /** Compteur propre à la carte : usages, pigeons, manches, etc. */
    public int counter;
    public final Set<Element> collected = EnumSet.noneOf(Element.class);

    public Support(CardInfo card) {
        this.card = card;
        this.counter = switch (card) {
            case NIGHT_WIND_MASTERS -> 4;
            case PEOPLE_OF_THE_SPRINGS -> 3;
            case PAIMON, LIU_SU, LIYUE_HARBOR, DAWN_WINERY -> 2;
            default -> 0;
        };
    }
}
