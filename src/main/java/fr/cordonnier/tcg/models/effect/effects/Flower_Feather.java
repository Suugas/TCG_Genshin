package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;

public class Flower_Feather extends Effect {

    public Flower_Feather() {
        super(
                EffectType.Flower_Feather,
                -1,
                "/images/effect/Icon_Buff.png"
        );
    }

    // ✅ +getValue() dégâts (bonus cumulable)
    @Override
    public int onDamageDealt(int currentDmg, DgtType dgtType, String skillId, Player p, GameEngine engine, Character owner) {
        return currentDmg + getValue();
    }
}