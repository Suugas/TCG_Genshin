package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;

import java.util.List;

public class _4008 extends SupportCard {

    public _4008() throws Exception {
        super(4008, "Timmie",
                "Triggers automatically once per Round: This card gains 1 Pigeon.\n" +
                        "When this card gains 3 Pigeons, discard this card, then draw 1 card and create Omni Element ×1.",
                true,
                List.of(new Cost(Element.UNALIGNED, 3)),
                0, -1, TypeSupport.COMPANION);
    }

    // ✅ FIN DE MANCHE — gagne 1 pigeon par manche
    @Override
    public void nouveauTour(Player p, GameEngine engine, Runnable actionFin) {
        status++;
        engine.board().updateSupp(engine, p);
        actionFin.run();
    }

    // ✅ DÉBUT DE PHASE D'ACTION — récompense si 3 pigeons
    @Override
    public void onActionPhaseBegin(Player p, GameEngine engine, Runnable actionFin) {
        if (status >= 3) {
            p.getPool().getPool().add(new Dice(Element.OMNI));
            engine.board().updatePool(p, engine);
            p.removeSupportCard(this);
            engine.board().updateSupp(engine, p);
            p.piocherCard(1, engine, actionFin); // ✅ actionFin après pioche
        } else {
            actionFin.run();
        }
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character c) {
        engine.board().updateSupp(engine, p);
    }
}