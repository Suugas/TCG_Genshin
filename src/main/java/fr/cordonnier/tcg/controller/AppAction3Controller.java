package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import java.awt.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.jeu.Network;
import fr.cordonnier.tcg.utils.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import fr.cordonnier.tcg.*;
import javafx.event.EventHandler;

public class AppAction3Controller implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.scene.control.TextField champId;
    private final javafx.scene.control.TextField champPort;
    private final javafx.scene.control.Label labelErreur;
    private final javafx.stage.Stage popup;
    private final java.lang.Boolean gameMode;
    private final fr.cordonnier.tcg.App owner;

    public AppAction3Controller(javafx.scene.control.TextField champId, javafx.scene.control.TextField champPort, javafx.scene.control.Label labelErreur, javafx.stage.Stage popup, java.lang.Boolean gameMode, fr.cordonnier.tcg.App owner) {
        this.champId = champId;
        this.champPort = champPort;
        this.labelErreur = labelErreur;
        this.popup = popup;
        this.gameMode = gameMode;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            String id = champId.getText().trim();
            String portStr = champPort.getText().trim();

            if (id.isEmpty()) {
                labelErreur.setText("Le pseudo ne peut pas être vide.");
                return;
            }
            int idRoom;
            try {
                idRoom = Integer.parseInt(portStr);
                if (idRoom < 1000 || idRoom > 9999) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                labelErreur.setText("ID invalide.");
                return;
            }

            popup.close();
            // ✅ Lance Network avec l'IP et le port saisis
            new Network(owner, owner.primaryStage, gameMode, id, idRoom);
    }
}
