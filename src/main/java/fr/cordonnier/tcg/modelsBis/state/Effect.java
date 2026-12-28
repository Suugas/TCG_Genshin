package fr.cordonnier.tcg.modelsBis.state;

public class Effect {
    public final EffectType type;
    public int value;
    public int status;

    public Effect(EffectType type, int value) {
        this.type = type;
        this.value = value;
    }
}
