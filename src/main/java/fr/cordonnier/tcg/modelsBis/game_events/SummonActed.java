package fr.cordonnier.tcg.modelsBis.game_events;

import fr.cordonnier.tcg.modelsBis.state.SummonInfo;

public record SummonActed(int player, int index, SummonInfo summon, int target) implements GameEvent {}
