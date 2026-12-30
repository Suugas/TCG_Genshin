package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopMouseClicked2Controller implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.views.CoopGameView owner;

    public JeuCoopMouseClicked2Controller(fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.views.CoopGameView owner) {
        this.p = p;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
            p.skillState = 1;
            owner.gameWindow.getChildren().removeIf(node -> "selectDice".equals(node.getId()));
            owner.fog.setVisible(false);
            owner.plt.updatePlat(owner.engine); // Pour réafficher les skills si besoin
    }
}
