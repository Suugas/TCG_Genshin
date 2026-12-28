package fr.cordonnier.tcg.modelsBis.game_events;

import fr.cordonnier.tcg.modelsBis.state.CardInfo;
import java.util.List;

public record CardsReturned(int player, List<CardInfo> cards) implements GameEvent {}
