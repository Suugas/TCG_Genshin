package fr.cordonnier.tcg.modelsBis.game_events;

import fr.cordonnier.tcg.modelsBis.state.CardInfo;

public record CardPlayed(int player, CardInfo card) implements GameEvent {}
