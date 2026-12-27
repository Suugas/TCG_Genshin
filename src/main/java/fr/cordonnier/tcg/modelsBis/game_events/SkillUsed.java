package fr.cordonnier.tcg.modelsBis.game_events;

import fr.cordonnier.tcg.models.character.Skill;

public record SkillUsed(int player, Skill skill) implements GameEvent {
}
