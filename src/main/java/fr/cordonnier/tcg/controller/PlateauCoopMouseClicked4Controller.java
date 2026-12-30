package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.layout.*;
import javafx.event.EventHandler;

public class PlateauCoopMouseClicked4Controller implements EventHandler<javafx.scene.input.MouseEvent> {
    private final javafx.animation.FadeTransition clignotement;
    private final fr.cordonnier.tcg.models.cards.Card c;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;

    public PlateauCoopMouseClicked4Controller(javafx.animation.FadeTransition clignotement, fr.cordonnier.tcg.models.cards.Card c, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.modelsBis.GameEngine engine) {
        this.clignotement = clignotement;
        this.c = c;
        this.p = p;
        this.engine = engine;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
            // TRÃˆS IMPORTANT : On arrÃªte l'animation pour libÃ©rer la mÃ©moire
            clignotement.stop();
            System.out.println("Zone d'invocation cliquÃ©e : On joue " + c.getName());
            engine.playCard(p, c, null, null);
    }
}
