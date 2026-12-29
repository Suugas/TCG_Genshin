package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopFinished5Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.models.jeu.JeuCoop owner;

    public JeuCoopFinished5Controller(fr.cordonnier.tcg.models.jeu.JeuCoop owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
                owner.plt.updateCharac(owner, () -> {});
                owner.gameState = 0;
                for (Player p : owner.plt.listPlayers) p.skillState = 0;
    }
}
