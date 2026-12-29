package fr.cordonnier.tcg.models.character.characters;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

import java.util.List;

public class Diluc extends Character {
    public Diluc() {
        super(
                CharacterList.DILUC,
                "Diluc",
                10,
                10,
                List.of(),
                Element.PYRO,
                "claymore"
        );
    }
}
