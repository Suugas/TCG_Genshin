package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;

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
    public int onDamageDealt(int currentDmg, DgtType dgtType, String skillId, Player p, Jeu jeu, Character owner) {
        return currentDmg + getValue();
    }
}