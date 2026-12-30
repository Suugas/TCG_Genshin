package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import javafx.event.EventHandler;

public class SummonsFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.cards.Summons owner;

    public SummonsFinishedController(fr.cordonnier.tcg.modelsBis.GameEngine engine, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.cards.Summons owner) {
        this.engine = engine;
        this.p = p;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            engine.board().grid.applyCss();
            engine.board().grid.layout();

            Character cible = engine.board().getOtherPlayer(p).getFront();

            if (cible != null) {
                final double startX = owner.getPos()[0];
                final double startY = owner.getPos()[1];
                double endX = cible.getPos()[0];
                double endY = cible.getPos()[1];

                owner.activation_hit(engine, p, cible, startX, startY, endX, endY);

                // Dégâts standard (pour tous sauf 5003 qui a son propre calcul)
                int degatsFinaux = cible.calculDmgReceived(owner.damage, owner.element, p, engine);
                cible.pv -= degatsFinaux;
                engine.board().updateCharac(engine, () -> {});
                engine.testFin();
            }
    }
}
