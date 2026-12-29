package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;
import fr.cordonnier.tcg.controller.*;

public class JeuCoopFinished2Finished2MouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.controller.JeuCoopFinished2Finished2Controller owner;

    public JeuCoopFinished2Finished2MouseClickedController(fr.cordonnier.tcg.controller.JeuCoopFinished2Finished2Controller owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
                            if (!owner.owner.cartesADefausser.contains(owner.owner.c)) {
                                if (owner.owner.cartesADefausser.size() < 5) {
                                    owner.owner.carteFinale.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0.8, 0, 0);");
                                    owner.owner.carteFinale.setTranslateY(-20);
                                    owner.owner.cartesADefausser.add(owner.owner.c);
                                }
                            } else {
                                owner.owner.carteFinale.setStyle("");
                                owner.owner.carteFinale.setTranslateY(0);
                                owner.owner.cartesADefausser.remove(owner.owner.c);
                            }
                            owner.owner.title.setText(owner.owner.c.getName());
                            owner.owner.texte.setText(owner.owner.c.description);
                            owner.owner.description.setVisible(true);
    }
}
