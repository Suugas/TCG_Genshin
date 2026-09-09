package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;

public class Heal  extends Effect {

    public Heal()
    {
        super(
                EffectType.HEAL,
                0,
                "/images/effect/Icon_" + EffectType.HEAL.name() + ".png"
        );
    }
}
