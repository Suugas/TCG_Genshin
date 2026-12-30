package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;

import java.util.EnumSet;

public class Frozen extends Effect {

    public Frozen() {
        super(
                EffectType.FROZEN,
                -1,
                "/images/effect/UI_Gcg_Buff_Common_Frozen.png"
        );
    }

    // ✅ +2 DMG si PHYSICAL ou PYRO, puis se consume
    @Override
    public int onDamageReceived(int currentDmg, DgtType dgtType, Player p, GameEngine engine, Character owner) {
        if (EnumSet.of(DgtType.PHYSICAL, DgtType.PYRO).contains(dgtType)) {
            consume();
            return currentDmg + 2;
        }
        return currentDmg;
    }
}