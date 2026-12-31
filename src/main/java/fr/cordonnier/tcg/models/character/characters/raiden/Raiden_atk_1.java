package fr.cordonnier.tcg.models.character.characters.raiden;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Skill;

import java.util.List;

public class Raiden_atk_1 extends Skill {
    public Raiden_atk_1() {
        super(
                "Raiden_atk_1",
                "Origin",
                "Deals 2 Physical DMG.",
                List.of(new Cost(Element.ELECTRO, 1),
                        new Cost(Element.UNALIGNED, 2)
                ),
                DgtType.PHYSICAL,
                2,
                0,
                true
        );
    }
}
