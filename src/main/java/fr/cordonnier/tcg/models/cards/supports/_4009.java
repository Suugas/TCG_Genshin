package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;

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
    public void nouveauTour(Player p, GameEngine engine, Runnable actionFin) {
        if (duration > 0) {
            duration -= 1;
        }
        if (status > 0) {
            status--;
            p.piocherCard(2, engine, () -> {
                if (status == 0) {
                    p.removeSupportCard(this);
                    engine.board().updateSupp(engine, p);
                }
                actionFin.run();
            });
        } else {
            actionFin.run();
        }
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character c) {
        Runnable reset = () -> {
            engine.board().updateSupp(engine, p);
            engine.board().updateCharac(engine, () -> {
            });
        };
        this.status = 2;
        engine.board().updateSupp(engine, p);
    }
}
