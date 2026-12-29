package fr.cordonnier.tcg.modelsBis.commands;

public sealed interface Command permits UseSkill, UseCard, ChooseCharacter, PassTurn, PhaseOver, StartGame, LoadDeck {
}
