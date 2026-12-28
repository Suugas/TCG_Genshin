package fr.cordonnier.tcg.modelsBis.commands;

/** Intention d'un joueur. Identique pour un clic local ou un message réseau. */
public sealed interface Command permits Ready, ChooseCharacter, UseSkill, UseCard, TrashCard, EndRound {
    int player();
}
