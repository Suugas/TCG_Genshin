package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;

public class ChakraDesiderata extends Effect {
    public ChakraDesiderata() {
        super(
                EffectType.Chakra_Desiderata,
                -1,
                "/images/effect/UI_Gcg_Buff_Shougun_E.png"
        );
        this.value = 0;
    }

    @Override
    public void addValue(int qte){
        this.value = Math.min(3, value+1);
    }

    @Override
    public void subValue(int qte){
        value = Math.max(0, value - qte);
    }
}
