package fr.cordonnier.tcg.modelsBis.game_events;

public record Damaged(int player, int fighter, int amount, int hpAfter) implements GameEvent {}
