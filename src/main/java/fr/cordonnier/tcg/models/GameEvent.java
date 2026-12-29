package fr.cordonnier.tcg.models;

import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;

/** Tout ce à quoi un passif (personnage ou carte) peut réagir. */
public sealed interface GameEvent {
    Player player();
    Jeu jeu();
    /** A appeler par le personnage quand sa réaction est terminée. */
    default Runnable done() { return () -> {}; }

    record SwitchIn(Character character, Player player, Jeu jeu, Runnable done) implements GameEvent {}
    record SwitchOut(Character character, Player player, Jeu jeu, Runnable done) implements GameEvent {}
    record Attack(String skillId, Player player, Jeu jeu, Runnable done) implements GameEvent {}
    record ElementalSkill(String skillId, Player player, Jeu jeu, Runnable done) implements GameEvent {}
    record Ultimate(String skillId, Player player, Jeu jeu, Runnable done) implements GameEvent {}
    record EndTurn(Player player, Jeu jeu, Runnable done) implements GameEvent {}
    record EndRound(Player player, Jeu jeu, Runnable done) implements GameEvent {}
    record ActionPhaseStart(Player player, Jeu jeu, Runnable done) implements GameEvent {}
    /** Une compétence vient d'être utilisée (diffusé aux cartes de soutien). */
    record SkillUsed(String skillId, Character user, Player player, Jeu jeu) implements GameEvent {}
    record EndPhase(Player player, Jeu jeu) implements GameEvent {}
    record CardDiscarded(Player player, Jeu jeu) implements GameEvent {}
}
