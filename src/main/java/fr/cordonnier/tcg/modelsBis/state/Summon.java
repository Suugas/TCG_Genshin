package fr.cordonnier.tcg.modelsBis.state;

public class Summon {
    public final SummonInfo info;
    public int usages;

    public Summon(SummonInfo info) {
        this.info = info;
        this.usages = info.usages;
    }
}
