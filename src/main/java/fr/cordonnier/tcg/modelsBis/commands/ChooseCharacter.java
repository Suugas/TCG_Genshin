package fr.cordonnier.tcg.modelsBis.commands;

import fr.cordonnier.tcg.models.character.CharacterList;

public record ChooseCharacter(CharacterList character) implements Command {
}
