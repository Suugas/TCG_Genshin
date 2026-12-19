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

public class _4009 extends SupportCard {

    public _4009() throws Exception {
        super(
                4009,
                "Liyue Harbor Wharf",
                "End Phase: Draw 2 cards.\nUsage(s): 2",
                true,
                List.of(new Cost(Element.MATCHING, 2)),
                2,
                -1,
                TypeSupport.LOCATION
        );
    }

    @Override
    public void nouveauTour(Player p, Jeu jeu, Runnable actionFin) {
        if (duration > 0) {
            duration -= 1;
        }
        if (status > 0) {
            status--;
            p.piocherCard(2, jeu, () -> {
                if (status == 0) {
                    p.removeSupportCard(this);
                    jeu.plt.updateSupp(jeu, p);
                }
                actionFin.run();
            });
        } else {
            actionFin.run();
        }
    }

    @Override
    public void activation(Player p, Jeu jeu, Card card, Character c) {
        Runnable reset = () -> {
            jeu.plt.updateSupp(jeu, p);
            jeu.plt.updateCharac(jeu, () -> {
            });
        };
        this.status = 2;
        jeu.plt.updateSupp(jeu, p);
    }
}
