package fr.cordonnier.tcg.modelsBis.commands;

public record UseCard(int cardId, CardTarget card, CharacterTarget character) implements Command {
}
