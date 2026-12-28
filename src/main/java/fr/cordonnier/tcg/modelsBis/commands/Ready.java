package fr.cordonnier.tcg.modelsBis.commands;

/** Fin du mulligan ou de la phase de dés. */
public record Ready(int player) implements Command {}
