package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.plateau.*;
import javafx.event.EventHandler;

public class PlateauCoopMouseExitedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final javafx.animation.Timeline entring;
    private final javafx.animation.Timeline exiting;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;

    public PlateauCoopMouseExitedController(javafx.animation.Timeline entring, javafx.animation.Timeline exiting, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.jeu.Jeu jeu) {
        this.entring = entring;
        this.exiting = exiting;
        this.p = p;
        this.jeu = jeu;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
                    entring.stop();
                    exiting.play();
                    if (p.getFront() != null)
                        Platform.runLater(() -> {
                            p.getFront().displaySkillCharac(p, jeu);
                        });
    }
}
