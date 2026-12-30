package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.event.EventHandler;

public class PlateauCoopMouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final javafx.scene.image.ImageView horsAction;
    private final javafx.scene.image.ImageView fleche;
    private final javafx.scene.image.ImageView _01;
    private final javafx.scene.image.ImageView _10;
    private final fr.cordonnier.tcg.views.CoopBoardView owner;

    public PlateauCoopMouseClickedController(fr.cordonnier.tcg.modelsBis.GameEngine engine, javafx.scene.image.ImageView horsAction, javafx.scene.image.ImageView fleche, javafx.scene.image.ImageView _01, javafx.scene.image.ImageView _10, fr.cordonnier.tcg.views.CoopBoardView owner) {
        this.engine = engine;
        this.horsAction = horsAction;
        this.fleche = fleche;
        this._01 = _01;
        this._10 = _10;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
            if (engine.gameState == 1 && !engine.entre2Tour && owner.getPlayingPlayer() == owner.listPlayers[1]) {
                Player joueurActif = owner.getPlayingPlayer();
                if (joueurActif == null) return;
                engine.passTurn(joueurActif);
            } else if (engine.gameState == 2) {
                horsAction.setOpacity(1);
                fleche.setOpacity(0);
                _01.setOpacity(0);
                _10.setOpacity(0);
            }
    }
}
