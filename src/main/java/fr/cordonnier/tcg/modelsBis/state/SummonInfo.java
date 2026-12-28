package fr.cordonnier.tcg.modelsBis.state;

public enum SummonInfo {
    DENDRO_CORE(5000, "Dendro Core", 1, 2, DgtType.DENDRO),
    BURNING_FLAME(5001, "Burning Flame", 1, 1, DgtType.PYRO),
    FROSTFLAKE(5002, "Frostflake Seki no To", 2, 2, DgtType.CRYO),
    REFLECTION(5003, "Reflection", 1, 1, DgtType.HYDRO),
    SACRED_PEARL(5004, "Sacred Cryo Pearl", 2, 1, DgtType.CRYO);

    public final int id;
    public final String title;
    public final int usages, dmg;
    public final DgtType type;

    SummonInfo(int id, String title, int usages, int dmg, DgtType type) {
        this.id = id;
        this.title = title;
        this.usages = usages;
        this.dmg = dmg;
        this.type = type;
    }
}
