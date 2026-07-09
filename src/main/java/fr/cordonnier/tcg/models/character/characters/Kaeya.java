package fr.cordonnier.tcg.models.character.characters;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

import java.util.List;

public class Kaeya extends Character {
    public Kaeya() {
        super(
                CharacterList.KAEYA,
                "Kaeya",
                10,
                10,
                List.of(),
                Element.CRYO,
                "sword"
        );
    }
}
