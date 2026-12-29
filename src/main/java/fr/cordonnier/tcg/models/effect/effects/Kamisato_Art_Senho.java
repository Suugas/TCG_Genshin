package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;

public class Kamisato_Art_Senho  extends Effect {

    public Kamisato_Art_Senho()
    {
        super(
                EffectType.Kamisato_Art_Senho,
                0,
                "/images/effect/Icon_" + EffectType.Kamisato_Art_Senho.name() + ".png"
        );
    }
}
