package fr.cordonnier.tcg.modelsBis.game_events;

import fr.cordonnier.tcg.modelsBis.state.DgtType;

public record Damaged(int player, int fighter, int amount, int hpAfter, DgtType type) implements GameEvent {}
