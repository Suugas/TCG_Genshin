package fr.cordonnier.tcg.models.effect;

public enum EffectType {
    SHIELD_Crystallize,     // Bouclier
    HEAL,                   // Soin par tour
    ATK_UP,                 // Bonus de dégâts
    INFUSION,
    DENDRO_CORE_BUFF,
    FROZEN,
    Catalyzing_Field_Buff,
    WORKOUT,
    Flower_Feather,
    Called_In_For_Cleanup,
    Kamisato_Art_Senho,
    Illusory_Bubble_Buff,
    Prophecy_of_Submersion,
    Sacrificial_Sword,
    Chakra_Desiderata,      //Chakra de Raiden
    Ice_Lotus;              // shield de Ganyu, 2 usages

    public static String getName(EffectType type) {
        switch(type) {
            case SHIELD_Crystallize: return "Crystallized shield ";
            case INFUSION: return "Elemental Infusion";
            case DENDRO_CORE_BUFF: return "Dendro core";
            case FROZEN: return "Freeze";
            case Catalyzing_Field_Buff: return "Catalyzing Field";
            case WORKOUT: return "Workout";
            case Flower_Feather: return "Flower Feather";
            case Called_In_For_Cleanup: return "Called in For Cleanup";
            case Kamisato_Art_Senho: return "Kamisato Art: Senho";
            case Illusory_Bubble_Buff: return "Illusory Bubble";
            case Prophecy_of_Submersion: return "Prophecy of Submersion";
            case Sacrificial_Sword: return "Sacrificial Sword";
            case Ice_Lotus: return "Ice Lotus";
            default: return "Unknown";
        }
    }
}