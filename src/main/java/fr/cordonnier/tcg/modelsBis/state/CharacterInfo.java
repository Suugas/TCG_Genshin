package fr.cordonnier.tcg.modelsBis.state;

import java.util.List;
import static fr.cordonnier.tcg.modelsBis.state.Cost.of;
import static fr.cordonnier.tcg.modelsBis.state.Element.*;

/** Catalogue des personnages. */
public final class CharacterInfo {
    public final CharacterList id;
    public final String name;
    public final int pvMax;
    public final Element element;
    public final String weapon;
    public final List<Skill> skills;

    private CharacterInfo(CharacterList id, String name, int pvMax, Element element, String weapon, List<Skill> skills) {
        this.id = id;
        this.name = name;
        this.pvMax = pvMax;
        this.element = element;
        this.weapon = weapon;
        this.skills = skills;
    }

    public static CharacterInfo get(CharacterList id) {
        return switch (id) {
            case EXEMPLE -> plain(id, "Exemple", PYRO, "sword");
            case DILUC -> plain(id, "Diluc", PYRO, "claymore");
            case XINGQIU -> plain(id, "Xingqiu", HYDRO, "sword");
            case BENNETT -> plain(id, "Bennett", PYRO, "sword");
            case KAEYA -> plain(id, "Kaeya", CRYO, "sword");
            case CYNO -> plain(id, "Cyno", ELECTRO, "polearm");
            case ALHAITHAM -> plain(id, "Alhaitham", DENDRO, "sword");
            case NOELLE -> plain(id, "Noelle", GEO, "claymore");
            case SUCROSE -> plain(id, "Sucrose", ANEMO, "catalyst");
            case GANYU -> new CharacterInfo(id, "Ganyu", 12, CRYO, "bow", List.of(
                    new Skill("ganyu_atk_1", "Liutian Archery", "Deals 2 Physical DMG.",
                            List.of(of(CRYO, 1), of(UNALIGNED, 2)), DgtType.PHYSICAL, 2, true),
                    new Skill("ganyu_skill_1", "Trail of the Qilin", "Deals 1 Cryo DMG, creates 1 Ice Lotus.",
                            List.of(of(CRYO, 3)), DgtType.CRYO, 1, true),
                    new Skill("ganyu_atk_2", "Frostflake Arrow", "Deals 2 Cryo DMG, 2 Piercing DMG to standby characters.",
                            List.of(of(CRYO, 5)), DgtType.CRYO, 2, true),
                    new Skill("ganyu_ult_1", "Celestial Shower", "Deals 2 Cryo DMG, 1 Piercing DMG to standby, summons 1 Sacred Cryo Pearl.",
                            List.of(of(CRYO, 3), of(ENERGY, 3)), DgtType.CRYO, 2, false)));
            case KAMISATO_AYAKA -> new CharacterInfo(id, "Kamisato Ayaka", 10, CRYO, "sword", List.of(
                    new Skill("kamisato_ayaka_atk_1", "Kamisato Art: Kabuki", "Deals 2 Physical DMG.",
                            List.of(of(CRYO, 1), of(UNALIGNED, 2)), DgtType.PHYSICAL, 2, true),
                    new Skill("kamisato_ayaka_skill_1", "Kamisato Art: Hyouka", "Deals 3 Cryo DMG.",
                            List.of(of(CRYO, 3)), DgtType.CRYO, 3, true),
                    new Skill("kamisato_ayaka_ult_1", "Kamisato Art: Soumetsu", "Deals 4 Cryo DMG, summons 1 Frostflake Seki no To.",
                            List.of(of(CRYO, 3), of(ENERGY, 3)), DgtType.CRYO, 4, true)));
            case MONA -> new CharacterInfo(id, "Mona", 10, HYDRO, "catalyst", List.of(
                    new Skill("mona_atk_1", "Ripple of Fate", "Deals 1 Hydro DMG.",
                            List.of(of(HYDRO, 1), of(UNALIGNED, 2)), DgtType.HYDRO, 1, true),
                    new Skill("mona_skill_1", "Mirror Reflection of Doom", "Deals 1 Hydro DMG, summons 1 Reflection.",
                            List.of(of(HYDRO, 3)), DgtType.HYDRO, 1, true),
                    new Skill("mona_ult_1", "Stellaris Phantasm", "Deals 4 Hydro DMG, creates 1 Illusory Bubble.",
                            List.of(of(HYDRO, 3), of(ENERGY, 3)), DgtType.HYDRO, 4, false)));
        };
    }

    private static CharacterInfo plain(CharacterList id, String name, Element element, String weapon) {
        return new CharacterInfo(id, name, 10, element, weapon, List.of());
    }

    public int maxEnergy() {
        return skills.isEmpty() ? 0 : Costs.energy(skills.getLast().cost());
    }

    public Skill skill(String skillId) {
        return skills.stream().filter(s -> s.id().equals(skillId)).findFirst().orElse(null);
    }
}
