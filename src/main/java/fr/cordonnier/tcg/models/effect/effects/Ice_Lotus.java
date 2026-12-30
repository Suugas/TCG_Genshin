package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;

public class Ice_Lotus extends Effect {

    public Ice_Lotus() {
        super(
                EffectType.Ice_Lotus,
                -1,
                "/images/effect/UI_Gcg_Buff_Common_Barrier.png"
        );
        setValue(2); // 2 usages
    }

    // ✅ Réduit les dégâts de 1, décrémente les usages
    @Override
    public int onDamageReceived(int currentDmg, DgtType dgtType, Player p, GameEngine engine, Character owner) {
        if (currentDmg <= 0) return currentDmg;
        setValue(getValue() - 1);
        if (getValue() <= 0) consume();
        if (engine != null) engine.board().updateCharac(engine, () -> {});
        return Math.max(0, currentDmg - 1);
    }
}