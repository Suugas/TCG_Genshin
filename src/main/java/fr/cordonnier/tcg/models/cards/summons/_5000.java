package fr.cordonnier.tcg.models.cards.summons;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.character.Character;
import javafx.scene.paint.Color;

import java.util.List;

public class _5000 extends Summons {
    public _5000() throws Exception {
        super(
                5000,
                "bbbb",
                "bbbbbbbbbb",
                false,
                List.of(new Cost(Element.MATCHING, 0)),
                1,
                1,
                DgtType.DENDRO
        );
    }
    @Override
    public void activation_hit(GameEngine engine, Player p, Character cible, double startX, double startY, double endX, double endY)
    {
        engine.particles().explosion(startX, startY, Color.LIGHTGREEN, 100, 20);
    }
}
