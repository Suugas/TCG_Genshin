package fr.cordonnier.tcg.models.character.characters.keqing;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Skill;

import java.util.List;

public class Keqing_atk_1 extends Skill {
    public Keqing_atk_1() {
        super(
                "Keqing_atk_1",
                "Yunlai Swordsmanship",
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
