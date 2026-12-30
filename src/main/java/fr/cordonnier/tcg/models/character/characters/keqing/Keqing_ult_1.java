package fr.cordonnier.tcg.models.character.characters.keqing;

import fr.cordonnier.tcg.models.character.Character;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Player;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Skill;

import java.util.List;

public class Keqing_ult_1 extends Skill {
    public Keqing_ult_1() {
        super(
                "Keqing_ult_1",
                "Starward Sword",
                "Deals 4 Electro DMG, deals 3 Piercing DMG to all opposing characters on standby.",
                List.of(new Cost(Element.ELECTRO, 4),
                        new Cost(Element.ENERGY, 3)
                ),
                DgtType.ELECTRO,
                4,
                0,
                false
        );
    }

    @Override
    protected void apresImpact(Character cible, Player p, GameEngine engine) {
        for (Character c : engine.board().getOtherPlayer(p).getCharac()) {
            if (c != null && c != cible && c.pv > 0) {
                c.pv -= c.calculDmgReceived(3, DgtType.PIERCING, p, engine);
            }
        }
        super.apresImpact(cible, p, engine);
    }
}
