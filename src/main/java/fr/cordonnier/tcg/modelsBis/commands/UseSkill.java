package fr.cordonnier.tcg.modelsBis.commands;

import fr.cordonnier.tcg.models.character.Skill;

public record UseSkill(int player, Skill skill) implements Command {
}
