package fr.cordonnier.tcg.models.character.characters.ganyu;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

import java.util.List;

public class Ganyu extends Character {
    public Ganyu() {
        super(
                CharacterList.GANYU,
                "Ganyu",
                12,
                12,
                List.of(
                        new ganyu_atk_1(),
                        new ganyu_skill_1(),
                        new ganyu_atk_2(),
                        new ganyu_ult_1()),
                Element.CRYO,
                "bow"
        );
    }
}
