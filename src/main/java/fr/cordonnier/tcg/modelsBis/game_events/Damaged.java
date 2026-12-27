package fr.cordonnier.tcg.modelsBis.game_events;

import fr.cordonnier.tcg.models.character.CharacterList;

public record Damaged(int player, CharacterList target, int amount, int hpAfter) {
}
