package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Dice;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;

import java.util.List;

public class _4005 extends SupportCard {

    public _4005() throws Exception {
        super(
                4005,
                "Paimon",
                "When Action Phase begins: Create Omni Element ×2.\nUsage(s): 2",
                true,
                List.of(new Cost(Element.MATCHING, 3)),
                2,
                -1,
                TypeSupport.COMPANION
        );
    }

    @Override
    public void nouveauTour(Player p, Jeu jeu, Runnable actionFin) {
        if (duration > 0) {
            duration -= 1;
        }
        if (status > 0) {
            status--;
            p.getPool().getPool().add(new Dice(Element.OMNI));
            p.getPool().getPool().add(new Dice(Element.OMNI));
        }
        if (status == 0) p.getSup().remove(this);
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
}
