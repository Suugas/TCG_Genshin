package fr.cordonnier.tcg.models.character.characters.keqing;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

import java.util.List;

public class Keqing extends Character {
    public Keqing() {
        super(
                CharacterList.KEQING,
                "Keqing",
                10,
                10,
                List.of(
                        new Keqing_atk_1(),
                        new Keqing_skill_1(),
                        new Keqing_ult_1()),
                Element.ELECTRO,
                "sword"
        );
    }
}
