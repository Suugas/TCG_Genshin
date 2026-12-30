package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;

public class Workout extends Effect {

    public Workout() {
        super(
                EffectType.WORKOUT,
                -1,
                "/images/effect/Icon_Buff.png"
        );
    }

    // ✅ Soin si stacks >= 3 (status 0→1), bonus DMG si stacks >= 5 (status 1→2)
    public void appliquerStacks(int nbStacks, Character owner) {
        int current = getValue();
        int nouveau = current + nbStacks;
        if (status == 2) return; // Déjà au maximum
        setValue(nouveau);

        if (nouveau >= 3 && status == 0) {
            owner.pv = Math.min(owner.pvMax, owner.pv + 1);
            status = 1;
        }
    }

    // ✅ +1 DMG si stacks >= 5
    @Override
    public int onDamageDealt(int currentDmg, DgtType dgtType, String skillId, Player p, GameEngine engine, Character owner) {
        if (getValue() >= 5 && status != 2) {
            status = 2;
            return currentDmg + 1;
        }
        return currentDmg;
    }
}