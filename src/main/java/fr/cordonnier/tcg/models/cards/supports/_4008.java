package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;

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
    public void nouveauTour(Player p, Jeu jeu, Runnable actionFin) {
        status++;
        jeu.plt.updateSupp(jeu, p);
        actionFin.run();
    }

    // ✅ DÉBUT DE PHASE D'ACTION — récompense si 3 pigeons
    @Override
    public void onActionPhaseBegin(Player p, Jeu jeu, Runnable actionFin) {
        if (status >= 3) {
            p.getPool().getPool().add(new Dice(Element.OMNI));
            jeu.plt.updatePool(p, jeu);
            p.removeSupportCard(this);
            jeu.plt.updateSupp(jeu, p);
            p.piocherCard(1, jeu, actionFin); // ✅ actionFin après pioche
        } else {
            actionFin.run();
        }
    }

    @Override
    public void activation(Player p, Jeu jeu, Card card, Character c) {
        jeu.plt.updateSupp(jeu, p);
    }
}