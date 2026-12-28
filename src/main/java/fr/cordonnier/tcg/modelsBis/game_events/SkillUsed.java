package fr.cordonnier.tcg.modelsBis.game_events;

import fr.cordonnier.tcg.modelsBis.state.DgtType;

public record SkillUsed(int player, int attacker, int targetPlayer, int target, String skillId, DgtType type) implements GameEvent {}
