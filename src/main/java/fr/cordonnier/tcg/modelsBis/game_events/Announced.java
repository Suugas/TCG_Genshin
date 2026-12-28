package fr.cordonnier.tcg.modelsBis.game_events;

/** player : siège concerné, -1 si l'annonce vaut pour les deux. */
public record Announced(Announcement kind, int player, int round) implements GameEvent {}
