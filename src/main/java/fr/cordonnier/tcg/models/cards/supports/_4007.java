package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;

import java.util.List;

public class _4007 extends SupportCard {

    public _4007() throws Exception {
        super(
                4007,
                "Liben",
                "End Phase: Collect your unused Elemental Dice (Max 1 of each Elemental Type).\nWhen Action Phase begins: If this card has collected 3 Elemental Dice, draw 2 cards and create Omni Element ×2, then discard this card.",
                true,
                List.of(new Cost(Element.MATCHING, 0)),
                0,
                -1,
                TypeSupport.COMPANION
        );
    }

    @Override
    public void nouveauTour(Player p, Jeu jeu, Runnable actionFin) {
        if (duration > 0) {
            duration -= 1;
        }
        actionFin.run();
    }

    @Override
    public void activation(Player p, Jeu jeu, Card card, Character c) {
        Runnable reset = () -> {
            jeu.plt.updateSupp(jeu, p);
            jeu.plt.updateCharac(jeu, () -> {
            });
        };
    }

    @Override
    public void onStartEndPhase(Player p)
    {
        collecterDes(p);
    }
}
