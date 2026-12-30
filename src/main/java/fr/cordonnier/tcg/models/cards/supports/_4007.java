package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;

import java.util.List;

public class _4007 extends SupportCard {

    public _4007() throws Exception {
        super(4007, "Liben",
                "End Phase: Collect your unused Elemental Dice (Max 1 of each Elemental Type).\n" +
                        "When Action Phase begins: If this card has collected 3 Elemental Dice, " +
                        "draw 2 cards and create Omni Element ×2, then discard this card.",
                true,
                List.of(new Cost(Element.MATCHING, 0)),
                0, -1, TypeSupport.COMPANION);
    }

    @Override
    public void nouveauTour(Player p, GameEngine engine, Runnable actionFin) {
        actionFin.run(); // Aucun effet en fin de manche
    }

    // ✅ FIN DE PHASE — collecte les dés élémentaires
    @Override
    public void onStartEndPhase(Player p, GameEngine engine) {
        if (status >= 3) return;
        collecterDes(p);
        engine.board().updateSupp(engine, p);
        engine.board().updatePool(p, engine);
    }

    // ✅ DÉBUT DE PHASE D'ACTION — récompense si 3 dés collectés
    @Override
    public void onActionPhaseBegin(Player p, GameEngine engine, Runnable actionFin) {
        if (status >= 3) {
            p.getPool().getPool().add(new Dice(Element.OMNI));
            p.getPool().getPool().add(new Dice(Element.OMNI));
            engine.board().updatePool(p, engine);
            p.removeSupportCard(this);
            engine.board().updateSupp(engine, p);
            p.piocherCard(2, engine, actionFin); // ✅ actionFin appelé après pioche
        } else {
            actionFin.run();
        }
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character c) {
        engine.board().updateSupp(engine, p);
    }
}