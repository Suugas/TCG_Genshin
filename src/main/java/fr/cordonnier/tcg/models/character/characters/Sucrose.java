package fr.cordonnier.tcg.models.character.characters;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

import java.util.List;

public class Sucrose extends Character {
    public Sucrose() {
        super(
                CharacterList.SUCROSE,
                "Sucrose",
                10,
                10,
                List.of(),
                Element.ANEMO,
                "catalyst"
        );
    }
}
