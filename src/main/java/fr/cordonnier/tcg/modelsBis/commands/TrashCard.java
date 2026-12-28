package fr.cordonnier.tcg.modelsBis.commands;

import fr.cordonnier.tcg.modelsBis.state.CardInfo;

public record TrashCard(int player, CardInfo card) implements Command {}
