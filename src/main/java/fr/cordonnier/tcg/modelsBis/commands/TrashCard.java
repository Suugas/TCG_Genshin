package fr.cordonnier.tcg.modelsBis.commands;

import fr.cordonnier.tcg.models.cards.Card;

public record TrashCard(int player, Card card) implements Command {
}
