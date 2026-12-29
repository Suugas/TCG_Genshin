package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import java.awt.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.utils.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.control.Button;
import fr.cordonnier.tcg.*;
import javafx.event.EventHandler;

public class AppAction2Controller implements EventHandler<javafx.event.ActionEvent> {
    private final boolean[] gameMode;
    private final javafx.scene.control.Button modeButton;
    private final javafx.scene.layout.VBox joueur1;
    private final javafx.scene.control.Label p2Name;

    public AppAction2Controller(boolean[] gameMode, javafx.scene.control.Button modeButton, javafx.scene.layout.VBox joueur1, javafx.scene.control.Label p2Name) {
        this.gameMode = gameMode;
        this.modeButton = modeButton;
        this.joueur1 = joueur1;
        this.p2Name = p2Name;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            if (gameMode[0]) {
                modeButton.setText("⚫Passer Offline");
                gameMode[0] = false;
                joueur1.setVisible(false);
                p2Name.setVisible(false);
            } else {
                modeButton.setText("⚪Passer Online");
                gameMode[0] = true;
                joueur1.setVisible(true);
                p2Name.setVisible(true);
            }
    }
}
