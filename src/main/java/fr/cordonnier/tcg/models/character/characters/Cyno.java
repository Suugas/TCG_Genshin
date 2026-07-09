package fr.cordonnier.tcg.models.character.characters;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

import java.util.List;

public class Cyno extends Character {
    public Cyno() {
        super(
                CharacterList.CYNO,
                "Cyno",
                10,
                10,
                List.of(),
                Element.ELECTRO,
                "polearm"
        );
    }
}
