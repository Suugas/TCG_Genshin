package fr.cordonnier.tcg.models.character.characters;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

import java.util.List;

public class Exemple extends Character {
    public Exemple() {
        super(
                CharacterList.EXEMPLE,
                "Exemple",
                10,
                10,
                List.of(),
                Element.PYRO,
                "sword"
        );
    }
}
