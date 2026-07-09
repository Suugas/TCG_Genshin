package fr.cordonnier.tcg.models.character.characters.kamisato_ayaka;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Skill;

import java.util.List;

public class kamisato_ayaka_skill_1 extends Skill {
    public kamisato_ayaka_skill_1() {
        super(
                "kamisato_ayaka_skill_1",
                "Ripple of Fate",
                "Deals 1 Hydro DMG.",
                List.of(new Cost(Element.HYDRO, 1),
                        new Cost(Element.UNALIGNED, 2)
                ),
                DgtType.HYDRO,
                1,
                0,
                true
        );
    }
}
