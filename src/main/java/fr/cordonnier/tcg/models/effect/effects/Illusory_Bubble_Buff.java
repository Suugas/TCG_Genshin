package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;

public class Illusory_Bubble_Buff extends Effect {

    public Illusory_Bubble_Buff() {
        super(
                EffectType.Illusory_Bubble_Buff,
                -1,
                "/images/effect/UI_Gcg_Buff_Mona_E.png"
        );
    }

    // ✅ Double les dégâts du prochain skill, se consume ensuite
    @Override
    public int onDamageDealt(int currentDmg, DgtType dgtType, String skillId, Player p, GameEngine engine, Character owner) {
        if (skillId.contains("skill")) {
            consume();
            return currentDmg * 2;
        }
        return currentDmg;
    }
}