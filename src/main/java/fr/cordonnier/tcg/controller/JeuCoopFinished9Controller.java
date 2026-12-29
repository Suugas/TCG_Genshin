package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopFinished9Controller implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.scene.image.ImageView bordpiece;
    private final javafx.scene.control.Label titre;
    private final java.lang.Runnable fin;
    private final fr.cordonnier.tcg.models.jeu.JeuCoop owner;

    public JeuCoopFinished9Controller(javafx.scene.image.ImageView bordpiece, javafx.scene.control.Label titre, java.lang.Runnable fin, fr.cordonnier.tcg.models.jeu.JeuCoop owner) {
        this.bordpiece = bordpiece;
        this.titre = titre;
        this.fin = fin;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
                owner.gameWindow.getChildren().remove(bordpiece);
                owner.gameWindow.getChildren().remove(titre);
                fin.run();
    }
}
