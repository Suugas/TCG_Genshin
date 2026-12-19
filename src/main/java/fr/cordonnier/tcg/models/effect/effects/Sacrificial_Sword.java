package fr.cordonnier.tcg.models.effect.effects;

import fr.cordonnier.tcg.models.Dice;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;

public class Sacrificial_Sword extends Effect {

    public Sacrificial_Sword() {
        super(
                EffectType.Sacrificial_Sword,
                -1,
                "/images/effect/Icon_" + EffectType.Sacrificial_Sword.name() + ".png"
        );
    }

    // ✅ +1 DMG en permanence
    @Override
    public int onDamageDealt(int currentDmg, DgtType dgtType, String skillId, Player p, Jeu jeu, Character owner) {
        return currentDmg + 1;
    }

    // ✅ Génère 1 dé élémentaire après skill_1 (once per round)
    @Override
    public void onAfterSkill(String skillId, Player p, Jeu jeu, Character owner) {
        if (skillId.contains("skill") && status == 0) {
            p.getPool().getPool().add(new Dice(owner.element));
            jeu.plt.updatePool(p, jeu);
            status = 1;
        }
    }

    // ✅ Recharge en fin de manche
    @Override
    public void onEndRound(Player p, Jeu jeu, Character owner) {
        status = 0;
    }
}