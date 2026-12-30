package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;

public class ATK_Up extends Effect {

    public ATK_Up() {
        super(
                EffectType.ATK_UP,
                -1,
                "/images/effect/Icon_Buff.png"
        );
    }

    // ✅ +getValue() dégâts
    @Override
    public int onDamageDealt(int currentDmg, DgtType dgtType, String skillId, Player p, GameEngine engine, Character owner) {
        return currentDmg + getValue();
    }
}