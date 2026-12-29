package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;
import fr.cordonnier.tcg.controller.*;

public class JeuLocalFinishedFinishedMouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.controller.JeuLocalFinishedFinishedController owner;

    public JeuLocalFinishedFinishedMouseClickedController(fr.cordonnier.tcg.controller.JeuLocalFinishedFinishedController owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
                                if (!owner.owner.cartesADefausser.contains(owner.owner.c)) {
                                    if (owner.owner.cartesADefausser.size() < 5) {
                                        owner.owner.carteFinale.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0.8, 0, 0);");
                                        owner.owner.carteFinale.setTranslateY(owner.owner.estJ1 ? 20 : -20);
                                        owner.owner.cartesADefausser.add(owner.owner.c);
                                    }
                                } else {
                                    owner.owner.carteFinale.setStyle("");
                                    owner.owner.carteFinale.setTranslateY(0);
                                    owner.owner.cartesADefausser.remove(owner.owner.c);
                                }
                                owner.owner.titleDesc.setText(owner.owner.c.getName());
                                owner.owner.texteDesc.setText(owner.owner.c.description);
                                owner.owner.description.setVisible(true);
    }
}
