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

public class _5002 extends Summons {
    public _5002() throws Exception {
        super(
                5002,
                "Frostflake Seki no To",
                "End Phase: Deal 2 Cryo DMG.",
                false,
                List.of(new Cost(Element.MATCHING, 0)),
                2,
                2,
                DgtType.CRYO
        );
    }
}
