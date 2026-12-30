package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;

public class Shield_Crystallize extends Effect {

    public Shield_Crystallize() {
        super(
                EffectType.SHIELD_Crystallize,
                -1,
                "/images/effect/Icon_" + EffectType.SHIELD_Crystallize.name() + ".png"
        );
    }

    // ✅ Réduit les dégâts entrants, consomme l'usage correspondant
    @Override
    public int onDamageReceived(int currentDmg, DgtType dgtType, Player p, GameEngine engine, Character owner) {
        int shield = getValue();
        if (shield <= 0) { consume(); return currentDmg; }

        if (currentDmg >= shield) {
            consume(); // bouclier totalement absorbé
            return currentDmg - shield;
        } else {
            setValue(shield - currentDmg); // bouclier partiellement absorbé
            return 0;
        }
    }
}