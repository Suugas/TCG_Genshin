package fr.cordonnier.tcg.models.character;

public enum CharacterList {
    EXEMPLE,
    DILUC,
    XINGQIU,
    BENNETT,
    KAEYA,
    CYNO,
    ALHAITHAM,
    NOELLE,
    SUCROSE,
    KAMISATO_AYAKA,
    MONA,
    GANYU,
    KEQING,
    RAIDEN;

    public static CharacterList getCharacterList(String id){
        return switch (id) {
            case "EXEMPLE" -> EXEMPLE;
            case "DILUC" -> DILUC;
            case "XINGQIU" -> XINGQIU;
            case "BENNETT" -> BENNETT;
            case "KAEYA" -> KAEYA;
            case "CYNO" -> CYNO;
            case "ALHAITHAM" -> ALHAITHAM;
            case "NOELLE" -> NOELLE;
            case "SUCROSE" -> SUCROSE;
            case "KAMISATO_AYAKA" -> KAMISATO_AYAKA;
            case "MONA" -> MONA;
            case "GANYU" -> GANYU;
            case "KEQING" -> KEQING;
            case "RAIDEN" -> RAIDEN;
            default -> null;
        };
    }

    public String toString(){
        return name().toLowerCase();
    }
}