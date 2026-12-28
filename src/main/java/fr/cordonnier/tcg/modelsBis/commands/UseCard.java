package fr.cordonnier.tcg.modelsBis.commands;

import fr.cordonnier.tcg.modelsBis.state.CardInfo;

/** target : indice du personnage ou de l'invocation visés, -1 sinon. */
public record UseCard(int player, CardInfo card, int target) implements Command {}
