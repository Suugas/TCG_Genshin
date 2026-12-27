package fr.cordonnier.tcg.modelsBis.commands;

import fr.cordonnier.tcg.models.cards.Card;

public record UseCard(int player, Card card) implements Command {
}
