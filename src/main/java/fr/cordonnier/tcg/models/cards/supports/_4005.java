package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.util.List;

public class _4005 extends SupportCard {

    public _4005() throws Exception {
        super(4005, "Paimon",
                "When Action Phase begins: Create Omni Element ×2.\nUsage(s): 2",
                true,
                List.of(new Cost(Element.MATCHING, 3)),
                2, -1, TypeSupport.COMPANION);
    }

    @Override
    public void nouveauTour(Player p, GameEngine engine, Runnable actionFin) {
        actionFin.run(); // Aucun effet en fin de manche
    }

    // ✅ "When Action Phase begins" → donne 2 OMNI
    @Override
    public void onActionPhaseBegin(Player p, GameEngine engine, Runnable actionFin) {
        if (status > 0) {
            status--;
            p.getPool().getPool().add(new Dice(Element.OMNI));
            p.getPool().getPool().add(new Dice(Element.OMNI));
            engine.board().updatePool(p, engine);
            engine.board().updateSupp(engine, p);
        }
        if (status == 0) p.getSup().remove(this);

        // Pause pour que le joueur voie les dés apparaître
        PauseTransition pause = new PauseTransition(Duration.millis(500));
        pause.setOnFinished(e -> actionFin.run());
        pause.play();
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character c) {
        engine.board().updateSupp(engine, p);
    }
}