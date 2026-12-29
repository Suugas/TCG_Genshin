package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.plateau.*;
import javafx.event.EventHandler;

public class PlateauCoopMouseEnteredController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final javafx.animation.Timeline exiting;
    private final javafx.animation.Timeline entring;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;

    public PlateauCoopMouseEnteredController(javafx.animation.Timeline exiting, javafx.animation.Timeline entring, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.jeu.Jeu jeu) {
        this.exiting = exiting;
        this.entring = entring;
        this.p = p;
        this.jeu = jeu;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
                    exiting.stop();
                    entring.play();
                    p.hideSkills(jeu);
    }
}
