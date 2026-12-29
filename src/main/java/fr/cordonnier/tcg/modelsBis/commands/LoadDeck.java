package fr.cordonnier.tcg.modelsBis.commands;

import java.util.List;
import fr.cordonnier.tcg.models.character.CharacterList;

public record LoadDeck(List<CharacterList> characters, List<Integer> cards) implements Command {
}
