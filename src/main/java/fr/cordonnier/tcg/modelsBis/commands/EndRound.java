package fr.cordonnier.tcg.modelsBis.commands;

import fr.cordonnier.tcg.modelsBis.state.Element;
import java.util.List;

/** leftover : dés non utilisés, nécessaires aux deux machines pour la carte Liben. */
public record EndRound(int player, List<Element> leftover) implements Command {}
