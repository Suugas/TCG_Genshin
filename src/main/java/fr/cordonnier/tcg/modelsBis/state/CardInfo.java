package fr.cordonnier.tcg.modelsBis.state;

import java.util.Arrays;
import java.util.List;
import static fr.cordonnier.tcg.modelsBis.state.Cost.of;
import static fr.cordonnier.tcg.modelsBis.state.Element.*;

/** Catalogue des cartes jouables (mêmes identifiants et images qu'avant). */
public enum CardInfo {
    WINE_STAINED_TRICORNE(2004, Kind.ARTEFACT, Target.CHARACTER, "Wine-Stained Tricorne", "Spend 1 less Hydro Die (once per Round).", of(UNALIGNED, 2)),
    BROKEN_RIMES_ECHO(2005, Kind.ARTEFACT, Target.CHARACTER, "Broken Rime's Echo", "Spend 1 less Cryo Die (once per Round).", of(UNALIGNED, 2)),
    BLIZZARD_STRAYER(2006, Kind.ARTEFACT, Target.CHARACTER, "Blizzard Strayer", "Spend 1 less Cryo Die (once per Round). Roll Phase: 2 dice are Cryo.", of(MATCHING, 2)),
    HEART_OF_DEPTH(2007, Kind.ARTEFACT, Target.CHARACTER, "Heart of Depth", "Spend 1 less Hydro Die (once per Round). Roll Phase: 2 dice are Hydro.", of(MATCHING, 2)),
    PROPHECY_OF_SUBMERSION(2008, Kind.TALENT, Target.CHARACTER, "Prophecy of Submersion", "Active Mona only. Immediately use Stellaris Phantasm. Hydro reactions deal +2 DMG.", of(HYDRO, 3), of(ENERGY, 3)),
    KANTEN_SENMYOU(2009, Kind.TALENT, Target.CHARACTER, "Kanten Senmyou Blessing", "Kamisato Ayaka only. Spend 1 fewer Die when switching (once per Round).", of(CRYO, 2)),
    SACRIFICIAL_SWORD(2010, Kind.WEAPON, Target.CHARACTER, "Sacrificial Sword", "Sword only. +1 DMG. After an Elemental Skill: create 1 Die (once per Round).", of(MATCHING, 3)),

    BLESSING_FROM_M(3000, Kind.EVENT, Target.SUMMON, "A Blessing From 'M'", "Discard a summon: up to 2 Dice. Usages >= 3: heal 2.", of(MATCHING, 0)),
    MORNING_MIST(3001, Kind.EVENT, Target.NONE, "An Adventure Through the Morning Mist", "Put your 2 cheapest cards under your deck, draw as many.", of(MATCHING, 0)),
    CALLED_IN_FOR_CLEANUP(3002, Kind.EVENT, Target.NONE, "Called In For Cleanup", "Active character: +1 DMG next time (max +2).", of(MATCHING, 0)),
    SPECIAL_SNACKS(3003, Kind.EVENT, Target.NONE, "Yumemi Style Special Snacks", "Pas encore d'effet (placeholder).", of(MATCHING, 0)),
    WOODEN_TOY_SWORD(3004, Kind.EVENT, Target.CHARACTER, "Wooden Toy Sword", "Heal a character for 2 HP and create 2 Dice.", of(MATCHING, 1)),
    CRANE_RETURNED(3007, Kind.EVENT, Target.NONE, "When the Crane Returned", "After your next Elemental Skill: switch to the next character.", of(MATCHING, 1)),
    LEAVE_IT_TO_ME(3024, Kind.EVENT, Target.NONE, "Leave It to Me!", "Your next switch is a Fast Action.", of(MATCHING, 0)),
    STRATEGIZE(3031, Kind.EVENT, Target.NONE, "Strategize", "Draw 2 cards.", of(MATCHING, 1)),
    BEST_TRAVEL_COMPANION(3032, Kind.EVENT, Target.NONE, "The Bestest Travel Companion!", "Create 2 Omni Dice.", of(UNALIGNED, 2)),
    QUICK_KNIT(3033, Kind.EVENT, Target.SUMMON, "Quick Knit", "One of your summons gains +1 Usage.", of(MATCHING, 1)),
    WOVEN_ICE(3034, Kind.EVENT, Target.NONE, "Elemental Resonance: Woven Ice", "Create 1 Cryo Die.", of(MATCHING, 0)),

    COLLECTIVE_OF_PLENTY(4001, Kind.SUPPORT, Target.NONE, "Collective of Plenty", "Skill: +3 Workout. Switch in: +2. 3 stacks: heal 1. 5 stacks: +1 DMG.", of(UNALIGNED, 3)),
    FLOWER_FEATHER_CLAN(4002, Kind.SUPPORT, Target.NONE, "Flower-Feather Clan", "Every 2 discards: next character gains a Flower Feather.", of(MATCHING, 0)),
    NIGHT_WIND_MASTERS(4003, Kind.SUPPORT, Target.NONE, "Masters of the Night-Wind", "After 4 Rounds: choose one of 3 random 2-cost Supports.", of(MATCHING, 0)),
    PEOPLE_OF_THE_SPRINGS(4004, Kind.SUPPORT, Target.NONE, "People of the Springs", "Your entering summons gain +1 Usage.", of(MATCHING, 2)),
    PAIMON(4005, Kind.SUPPORT, Target.NONE, "Paimon", "Action Phase: 2 Omni Dice. Usages: 2.", of(MATCHING, 3)),
    LIU_SU(4006, Kind.SUPPORT, Target.NONE, "Liu Su", "Action Phase: 2 Omni Dice. Usages: 2.", of(MATCHING, 1)),
    LIBEN(4007, Kind.SUPPORT, Target.NONE, "Liben", "Collects unused dice. At 3: draw 2 and 2 Omni Dice.", of(MATCHING, 0)),
    TIMMIE(4008, Kind.SUPPORT, Target.NONE, "Timmie", "1 Pigeon per Round. At 3: draw 1 and 1 Omni Die.", of(UNALIGNED, 3)),
    LIYUE_HARBOR(4009, Kind.SUPPORT, Target.NONE, "Liyue Harbor Wharf", "End Phase: draw 2. Usages: 2.", of(MATCHING, 2)),
    DAWN_WINERY(4010, Kind.SUPPORT, Target.NONE, "Dawn Winery", "Spend 1 fewer Die when switching (twice per Round).", of(MATCHING, 3));

    public enum Kind { ARTEFACT, WEAPON, TALENT, EVENT, SUPPORT }
    public enum Target { NONE, CHARACTER, SUMMON }

    public final int id;
    public final Kind kind;
    public final Target target;
    public final String title;
    public final String description;
    public final List<Cost> cost;

    CardInfo(int id, Kind kind, Target target, String title, String description, Cost... cost) {
        this.id = id;
        this.kind = kind;
        this.target = target;
        this.title = title;
        this.description = description;
        this.cost = List.of(cost);
    }

    public boolean isEquipment() { return kind == Kind.ARTEFACT || kind == Kind.WEAPON || kind == Kind.TALENT; }

    public static CardInfo byId(int id) {
        return Arrays.stream(values()).filter(c -> c.id == id).findFirst().orElse(null);
    }
}
