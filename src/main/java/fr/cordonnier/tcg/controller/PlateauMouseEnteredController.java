package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.scene.layout.*;
import javafx.event.EventHandler;

public class PlateauMouseEnteredController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final javafx.animation.Timeline exiting;
    private final javafx.animation.Timeline entring;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;

    public PlateauMouseEnteredController(javafx.animation.Timeline exiting, javafx.animation.Timeline entring, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.modelsBis.GameEngine engine) {
        this.exiting = exiting;
        this.entring = entring;
        this.p = p;
        this.engine = engine;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
                exiting.stop();
                entring.play();
                p.hideSkills(engine);
    }
}
