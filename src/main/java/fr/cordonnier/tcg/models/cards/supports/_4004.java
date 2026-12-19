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

public class _4004 extends SupportCard {

    public _4004() throws Exception {
        super(
                4004,
                "People of the Springs",
                "When your Summon enters play: its Usage(s) +1.",
                true,
                List.of(new Cost(Element.MATCHING, 2)),
                0,
                -1,
                TypeSupport.LOCATION
        );
    }

    @Override
    public void nouveauTour(Player p, Jeu jeu, Runnable actionFin) {
        if (duration > 0) {
            duration -= 1;
        }
        if (status != 0)
            status -=1;
        else p.getSup().remove(this);
        actionFin.run();
    }

    @Override
    public void activation(Player p, Jeu jeu, Card card, Character c) {
        Runnable reset = () -> {
            jeu.plt.updateSupp(jeu, p);
            jeu.plt.updateCharac(jeu, () -> {
            });
        };
        this.status = 3;
        reset.run();
    }
}
