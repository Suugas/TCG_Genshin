package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.util.List;

public class _4006 extends SupportCard {

    public _4006() throws Exception {
        super(4006, "Liu Su",
                "When Action Phase begins: Create Omni Element ×2.\nUsage(s): 2",
                true,
                List.of(new Cost(Element.MATCHING, 1)),
                2, -1, TypeSupport.COMPANION);
    }

    @Override
    public void nouveauTour(Player p, Jeu jeu, Runnable actionFin) {
        actionFin.run(); // Aucun effet en fin de manche
    }

    // ✅ "When Action Phase begins" → donne 2 OMNI
    @Override
    public void onActionPhaseBegin(Player p, Jeu jeu, Runnable actionFin) {
        if (status > 0) {
            status--;
            p.getPool().getPool().add(new Dice(Element.OMNI));
            p.getPool().getPool().add(new Dice(Element.OMNI));
            jeu.plt.updatePool(p, jeu);
            jeu.plt.updateSupp(jeu, p);
        }
        if (status == 0) p.getSup().remove(this);

        PauseTransition pause = new PauseTransition(Duration.millis(500));
        pause.setOnFinished(e -> actionFin.run());
        pause.play();
    }

    @Override
    public void activation(Player p, Jeu jeu, Card card, Character c) {
        this.status = 2;
        jeu.plt.updateSupp(jeu, p);
    }
}