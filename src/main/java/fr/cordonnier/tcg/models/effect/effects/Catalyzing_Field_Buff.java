package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;

import java.util.EnumSet;

public class Catalyzing_Field_Buff extends Effect {

    public Catalyzing_Field_Buff() {
        super(
                EffectType.Catalyzing_Field_Buff,
                -1,
                "/images/effect/Icon_" + EffectType.Catalyzing_Field_Buff.name() + ".png"
        );
    }

    // ✅ +1 DMG si ELECTRO ou DENDRO, décrémente et consomme si expiré
    @Override
    public int onDamageDealt(int currentDmg, DgtType dgtType, String skillId, Player p, GameEngine engine, Character owner) {
        if (EnumSet.of(DgtType.ELECTRO, DgtType.DENDRO).contains(dgtType)) {
            // Décrémente sur toute l'équipe
            for (Character c : p.getCharac()) {
                if (c != null) {
                    for (Effect e : c.listEffect) {
                        if (e.getType() == EffectType.Catalyzing_Field_Buff) e.triggerEffect();
                    }
                    c.listEffect.removeIf(e -> e.getType() == EffectType.Catalyzing_Field_Buff && e.getDuration() <= 0);
                }
            }
            return currentDmg + 1;
        }
        return currentDmg;
    }
}