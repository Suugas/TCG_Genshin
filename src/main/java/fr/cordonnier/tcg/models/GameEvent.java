package fr.cordonnier.tcg.models;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.character.Character;

/** Tout ce à quoi un passif (personnage ou carte) peut réagir. */
public sealed interface GameEvent {
    Player player();
    GameEngine engine();
    /** A appeler par le personnage quand sa réaction est terminée. */
    default Runnable done() { return () -> {}; }

    record SwitchIn(Character character, Player player, GameEngine engine, Runnable done) implements GameEvent {}
    record SwitchOut(Character character, Player player, GameEngine engine, Runnable done) implements GameEvent {}
    record Attack(String skillId, Player player, GameEngine engine, Runnable done) implements GameEvent {}
    record ElementalSkill(String skillId, Player player, GameEngine engine, Runnable done) implements GameEvent {}
    record Ultimate(String skillId, Player player, GameEngine engine, Runnable done) implements GameEvent {}
    record EndTurn(Player player, GameEngine engine, Runnable done) implements GameEvent {}
    record EndRound(Player player, GameEngine engine, Runnable done) implements GameEvent {}
    record ActionPhaseStart(Player player, GameEngine engine, Runnable done) implements GameEvent {}
    /** Une compétence vient d'être utilisée (diffusé aux cartes de soutien). */
    record SkillUsed(String skillId, Character user, Player player, GameEngine engine) implements GameEvent {}
    record EndPhase(Player player, GameEngine engine) implements GameEvent {}
    record CardDiscarded(Player player, GameEngine engine) implements GameEvent {}
    record StartBattle(Player player, GameEngine engine, Runnable done) implements GameEvent {}
}
