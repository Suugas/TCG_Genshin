package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;

public class Called_In_For_Cleanup extends Effect {

    public Called_In_For_Cleanup() {
        super(
                EffectType.Called_In_For_Cleanup,
                -1,
                "/images/effect/Icon_Buff.png"
        );
        setValue(1); // ✅ valeur initiale via parent (plus de champ shadow)
    }

    // ✅ +getValue() dégâts, consommé à l'usage
    @Override
    public int onDamageDealt(int currentDmg, DgtType dgtType, String skillId, Player p, GameEngine engine, Character owner) {
        int bonus = getValue();
        consume(); // sera retiré après le traitement
        return currentDmg + bonus;
    }
}