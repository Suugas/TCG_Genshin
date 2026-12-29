package fr.cordonnier.tcg.models.character.characters;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

import java.util.List;

public class Bennett extends Character {
    public Bennett() {
        super(
                CharacterList.BENNETT,
                "Bennett",
                10,
                10,
                List.of(),
                Element.PYRO,
                "sword"
        );
    }
}
