package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class _4003 extends SupportCard {

    public _4003() throws Exception {
        super(
                4003,
                "Masters of the Night-Wind",
                "This card begins with 4 Spiritspeaking.\nAfter you Select: Spiritspeaking -1.\nAt the start of the Action Phase: If Spiritspeaking is 0, this card is removed, and you can Select one of 3 random 2-cost Support Cards to be created.",
                true,
                List.of(new Cost(Element.MATCHING, 0)),
                4,
                -1,
                TypeSupport.LOCATION
        );
    }

    @Override
    public void nouveauTour(Player p, Jeu jeu, Runnable actionFin) {
        if (duration > 0) {
            duration -= 1;
        }
        if (status != 0) {
            status--;
        }
        else {
            p.getSup().remove(this);
            List<Card> aPioche = new ArrayList<>();
            List<Card> res = new ArrayList<>();
            for (Card c : jeu.getApp().listCards[3]){
                if (Cost.calculerQte(c.getCost()) == 2) aPioche.add(c);
            }
            for (int i=1; i<=3; i++) {
                Random rand = new Random();
                int random = (int)(rand.nextDouble()*aPioche.size());
                res.add(aPioche.get(random));
            }
            jeu.displayCardSelector(p, res, 1, "Choose a card");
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
        this.status = 4;
    }
}
