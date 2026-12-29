package fr.cordonnier.tcg.modelsBis.commands;

/** Carte visée : joueur (vu par le receveur), zone ("main", "summ", "supp") et identifiant. */
public record CardTarget(int player, String zone, int cardId) {
}
