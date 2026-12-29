package fr.cordonnier.tcg.models.character.characters;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.character.characters.ganyu.ganyu_atk_1;
import fr.cordonnier.tcg.models.character.characters.ganyu.ganyu_atk_2;
import fr.cordonnier.tcg.models.character.characters.ganyu.ganyu_skill_1;
import fr.cordonnier.tcg.models.character.characters.ganyu.ganyu_ult_1;

import java.util.List;

public class Alhaitham extends Character {
    public Alhaitham() {
        super(
                CharacterList.ALHAITHAM,
                "Alhaitham",
                10,
                10,
                List.of(),
                Element.DENDRO,
                "sword"
        );
    }
}
