package fr.cordonnier.tcg.models.cards.summons;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.scene.paint.Color;

import java.util.List;

public class _5004 extends Summons {
    public _5004() throws Exception {
        super(
                5004,
                "Sacred Cryo Pearl",
                "End Phase: Deal 1 Cryo DMG, deal 1 Piercing DMG to all opposing characters on standby. Usage(s): 2",
                false,
                List.of(new Cost(Element.MATCHING, 0)),
                2,
                1,
                DgtType.CRYO
        );
    }
}
