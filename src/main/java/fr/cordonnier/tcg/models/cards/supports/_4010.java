package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.CostReduction;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;

import java.util.List;

public class _4010 extends SupportCard {

    public _4010() throws Exception {
        super(
                4010,
                "Dawn Winery",
                "When you perform \"Switch Character\": Spend 1 fewer Elemental Die. (Twice per Round)",
                true,
                List.of(new Cost(Element.MATCHING, 3)),
                0,
                -1,
                TypeSupport.LOCATION
        );
    }

    @Override
    public void nouveauTour(Player p, GameEngine engine, Runnable actionFin) {
        if (duration > 0) {
            duration -= 1;
        }
        actionFin.run();
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character c) {
        Runnable reset = () -> {
            engine.board().updateSupp(engine, p);
            engine.board().updateCharac(engine, () -> {
            });
        };
        // 2 utilisations par manche, recharge chaque manche
        p.switchReductions.add(new CostReduction(
                List.of(new Cost(Element.UNALIGNED, 1)),
                2,
                2
        ));
        reset.run();
    }
}
