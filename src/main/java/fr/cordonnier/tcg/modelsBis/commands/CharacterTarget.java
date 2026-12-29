package fr.cordonnier.tcg.modelsBis.commands;

import fr.cordonnier.tcg.models.character.CharacterList;

/** Personnage visé : joueur (vu par le receveur) et personnage. */
public record CharacterTarget(int player, CharacterList character) {
}
