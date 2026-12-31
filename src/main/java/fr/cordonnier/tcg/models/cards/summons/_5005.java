package fr.cordonnier.tcg.models.cards.summons;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.cards.Summons;

import java.util.List;

public class _5005 extends Summons {
    public _5005() throws Exception {
        super(
                5005,
                "Eye of Stormy Judgment",
                "End Phase: Deal 1 Electro DMG.\n\n" +
                        "When this Summon is on the field: Your characters' Elemental Bursts deal +1 DMG.",
                false,
                List.of(new Cost(Element.MATCHING, 0)),
                3,
                1,
                DgtType.ELECTRO
        );
    }
}
