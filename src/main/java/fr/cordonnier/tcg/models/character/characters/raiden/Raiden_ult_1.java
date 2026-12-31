package fr.cordonnier.tcg.models.character.characters.raiden;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.modelsBis.GameEngine;

import java.util.List;

public class Raiden_ult_1 extends Skill {
    public Raiden_ult_1() {
        super(
                "Raiden_ult_1",
                "Starward Sword",
                "Deals 3 Electro DMG. All of your other characters gain 2 Energy.",
                List.of(new Cost(Element.ELECTRO, 3),
                        new Cost(Element.ENERGY, 2)
                ),
                DgtType.ELECTRO,
                3,
                0,
                false
        );
    }

    public void lancerSkill(Character charac, Player p, GameEngine engine)
    {
        Character attaquant = p.getFront();
        // ✅ 1. Modification du type de dégâts (infusions)
        DgtType typeEffectif = attaquant.modifyDgtType(this.dgtType, this.id, p, engine);
        // ✅ 2. Calcul des dégâts via les effets (additive + multiplicative)
        int modificateurEye = (p.getCardSummById(5005) == null ? 0 : 1);
        int modificateurChakra = (charac instanceof Raiden ? ((Raiden)charac).getChakra() : 0);
        int degats = attaquant.applyDamageEffects(this.dmg, typeEffectif, this.id, p, engine) + modificateurEye + modificateurChakra;
        resoudre(degats, typeEffectif, charac, p, engine, () -> apresImpact(charac, p, engine));
    }

    @Override
    protected void apresImpact(Character cible, Player p, GameEngine engine) {
        Character attaquant = p.getFront();
        for (Character c : p.getCharac()) {
            if (c != null && c != attaquant && c.pv > 0) {
                c.giveEnergy(2);
            }
        }
        ((Raiden)attaquant).resetChakra();
        super.apresImpact(cible, p, engine);
    }
}
