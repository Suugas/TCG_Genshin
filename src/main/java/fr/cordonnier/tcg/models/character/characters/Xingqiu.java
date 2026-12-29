package fr.cordonnier.tcg.models.character.characters;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

import java.util.List;

public class Xingqiu extends Character {
    public Xingqiu() {
        super(
                CharacterList.XINGQIU,
                "Xingqiu",
                10,
                10,
                List.of(),
                Element.HYDRO,
                "sword"
        );
    }
}
