package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import java.util.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.animation.*;
import javafx.scene.image.ImageView;
import fr.cordonnier.tcg.models.*;
import javafx.event.EventHandler;

public class PlayerFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.scene.image.ImageView fausseCarte;
    private final fr.cordonnier.tcg.models.cards.Card c;
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final fr.cordonnier.tcg.models.Player owner;

    public PlayerFinishedController(javafx.scene.image.ImageView fausseCarte, fr.cordonnier.tcg.models.cards.Card c, fr.cordonnier.tcg.modelsBis.GameEngine engine, fr.cordonnier.tcg.models.Player owner) {
        this.fausseCarte = fausseCarte;
        this.c = c;
        this.engine = engine;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            fausseCarte.setImage(ImageCache.getImage("/images/cards/cards/" + c.getId() + "_Card.jpg"));

            // Si c'est le Joueur 1, on s'assure que la carte est tournée pour lui faire face
            if (owner == engine.board().listPlayers[0]) fausseCarte.setRotate(180);
    }
}
