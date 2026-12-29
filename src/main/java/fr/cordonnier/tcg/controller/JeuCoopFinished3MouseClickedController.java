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

public class JeuCoopFinished3MouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.controller.JeuCoopFinished3Controller owner;

    public JeuCoopFinished3MouseClickedController(fr.cordonnier.tcg.controller.JeuCoopFinished3Controller owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
                            if (!owner.cartesADefausser.contains(owner.c)) {
                                if (owner.cartesADefausser.size() < 5) {
                                    owner.fausseCarte.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0.8, 0, 0);");
                                    owner.fausseCarte.setTranslateY(owner.fausseCarte.getTranslateY() - 20);
                                    owner.cartesADefausser.add(owner.c);
                                }
                            } else {
                                owner.fausseCarte.setStyle("");
                                owner.fausseCarte.setTranslateY(owner.fausseCarte.getTranslateY() + 20);
                                owner.cartesADefausser.remove(owner.c);
                            }

                            // Affiche la description de LA carte cliquée, uniquement pour CE joueur
                            owner.title.setText(owner.c.getName());
                            owner.texte.setText(owner.c.description);
                            owner.description.setVisible(true);
    }
}
