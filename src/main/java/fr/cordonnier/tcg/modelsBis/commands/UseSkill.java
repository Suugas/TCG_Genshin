package fr.cordonnier.tcg.modelsBis.commands;

public record UseSkill(int player, String skillId) implements Command {}
