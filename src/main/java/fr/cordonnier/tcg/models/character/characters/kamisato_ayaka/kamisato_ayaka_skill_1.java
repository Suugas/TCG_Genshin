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
                "Kamisato Art: Hyouka",
                "Deals 3 Cryo DMG.",
                List.of(new Cost(Element.CRYO, 3)),
                DgtType.CRYO,
                3,
                0,
                true
        );
    }
}
