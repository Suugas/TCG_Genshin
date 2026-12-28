package fr.cordonnier.tcg.modelsBis.game_events;

import fr.cordonnier.tcg.modelsBis.state.CardInfo;
import java.util.List;

/** cards est vide pour l'adversaire : seul count est connu. */
public record CardsDrawn(int player, List<CardInfo> cards, int count) implements GameEvent {}
