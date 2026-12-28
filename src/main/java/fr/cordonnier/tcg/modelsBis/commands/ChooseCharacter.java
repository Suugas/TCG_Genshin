package fr.cordonnier.tcg.modelsBis.commands;

import fr.cordonnier.tcg.modelsBis.state.CharacterList;

public record ChooseCharacter(int player, CharacterList newCharacter) implements Command {}
