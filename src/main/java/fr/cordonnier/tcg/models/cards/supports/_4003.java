package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class _4003 extends SupportCard {

    public _4003() throws Exception {
        super(4003, "Masters of the Night-Wind",
                "This card begins with 4 Spiritspeaking.\nAfter you Select: Spiritspeaking -1.\n" +
                        "At the start of the Action Phase: If Spiritspeaking is 0, this card is removed, " +
                        "and you can Select one of 3 random 2-cost Support Cards to be created.",
                true,
                List.of(new Cost(Element.MATCHING, 0)),
                4, -1, TypeSupport.LOCATION);
    }

    // ✅ FIN DE MANCHE — décrémente le compteur
    @Override
    public void nouveauTour(Player p, GameEngine engine, Runnable actionFin) {
        if (status > 0) status--;
        engine.board().updateSupp(engine, p);
        actionFin.run();
    }

    // ✅ DÉBUT DE PHASE D'ACTION — si status == 0, affiche le sélecteur
    @Override
    public void onActionPhaseBegin(Player p, GameEngine engine, Runnable actionFin) {
        if (status == 0) {
            p.getSup().remove(this);
            engine.board().updateSupp(engine, p);

            List<Card> aPioche = new ArrayList<>();
            for (Card c : engine.getApp().listCards[3]) {
                if (Cost.calculerQte(c.getCost()) == 2) aPioche.add(c);
            }
            List<Card> res = new ArrayList<>();
            Random rand = new Random();
            for (int i = 0; i < 3; i++) {
                res.add(aPioche.get((int)(rand.nextDouble() * aPioche.size())));
            }
            // ✅ Sélecteur non-bloquant — actionFin appelé immédiatement
            engine.displayCardSelector(p, res, 1, "Choose a card");
        }
        actionFin.run(); // ✅ toujours continuer la chaîne
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character c) {
        this.status = 4;
        engine.board().updateSupp(engine, p);
    }
}