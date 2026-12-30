package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;

import java.util.EnumSet;

public class Dendro_core_buff extends Effect {

    public Dendro_core_buff() {
        super(
                EffectType.DENDRO_CORE_BUFF,
                -1,
                "/images/effect/Icon_" + EffectType.DENDRO_CORE_BUFF.name() + ".png"
        );
    }

    // ✅ +2 DMG si ELECTRO ou PYRO, puis consomme sur toute l'équipe
    @Override
    public int onDamageDealt(int currentDmg, DgtType dgtType, String skillId, Player p, GameEngine engine, Character owner) {
        if (EnumSet.of(DgtType.ELECTRO, DgtType.PYRO).contains(dgtType)) {
            // Supprime l'effet sur toute l'équipe
            for (Character c : p.getCharac()) {
                if (c != null) c.listEffect.removeIf(e -> e.getType() == EffectType.DENDRO_CORE_BUFF);
            }
            return currentDmg + 2;
        }
        return currentDmg;
    }
}