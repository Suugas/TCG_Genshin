package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopFinished2Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.views.CoopGameView owner;

    public JeuCoopFinished2Controller(fr.cordonnier.tcg.views.CoopGameView owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
                owner.plt.updateCharac(owner.engine, () -> {});
                owner.engine.gameState = 0;
                for (Player pl : owner.plt.listPlayers) pl.skillState = 0;
    }
}
