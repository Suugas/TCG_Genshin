package fr.cordonnier.tcg.modelsBis.state;

import java.util.List;

/** Description immuable d'une compétence. Les effets spéciaux sont dans SkillRules. */
public record Skill(String id, String name, String description, List<Cost> cost,
                    DgtType type, int dmg, boolean givesEnergy) {
}
