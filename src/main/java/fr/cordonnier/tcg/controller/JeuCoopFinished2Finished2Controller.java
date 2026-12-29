package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.util.Duration;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;
import fr.cordonnier.tcg.controller.*;

public class JeuCoopFinished2Finished2Controller implements EventHandler<javafx.event.ActionEvent> {
    public final fr.cordonnier.tcg.controller.JeuCoopFinishedController owner;

    public JeuCoopFinished2Finished2Controller(fr.cordonnier.tcg.controller.JeuCoopFinishedController owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e2) {
                        // Carte finale visible, fantôme supprimé
                        owner.carteFinale.setOpacity(1);
                        owner.layerCartes.getChildren().remove(owner.fantome);

                        // Clic sur la carte finale dans la HBox
                        owner.carteFinale.setOnMouseClicked(new fr.cordonnier.tcg.controller.JeuCoopFinished2Finished2MouseClickedController(this));

                        owner.cartesArrivees[0]++;
                        if (owner.cartesArrivees[0] == owner.cartesAPiocher) {
                            FadeTransition showUI = new FadeTransition(Duration.millis(500), owner.uiBox);
                            showUI.setToValue(1.0);
                            showUI.play();
                        }
    }
}
