package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.util.Duration;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;
import fr.cordonnier.tcg.controller.*;

public class JeuLocalFinishedFinishedController implements EventHandler<javafx.event.ActionEvent> {
    public final fr.cordonnier.tcg.controller.JeuLocalFinishedController owner;

    public JeuLocalFinishedFinishedController(fr.cordonnier.tcg.controller.JeuLocalFinishedController owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e2) {
                            // Fin de l'animation : on supprime le fantôme et on révèle la vraie carte cliquable
                            owner.carteFinale.setOpacity(1);
                            owner.layerAnimations.getChildren().remove(owner.fantome);

                            owner.carteFinale.setOnMouseClicked(new fr.cordonnier.tcg.controller.JeuLocalFinishedFinishedMouseClickedController(this));

                            owner.cartesArrivees[0]++;
                            if (owner.cartesArrivees[0] == owner.cartesAPiocher) {
                                FadeTransition showUI = new FadeTransition(Duration.millis(500), owner.targetBtn);
                                showUI.setToValue(1.0);
                                showUI.play();
                            }
    }
}
