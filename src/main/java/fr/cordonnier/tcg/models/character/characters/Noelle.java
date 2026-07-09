package fr.cordonnier.tcg.models.character.characters;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

import java.util.List;

public class Noelle extends Character {
    public Noelle() {
        super(
                CharacterList.NOELLE,
                "Noelle",
                10,
                10,
                List.of(),
                Element.GEO,
                "claymore"
        );
    }
}
