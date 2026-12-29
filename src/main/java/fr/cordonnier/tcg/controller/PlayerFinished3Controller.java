package fr.cordonnier.tcg.controller;

import java.util.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.animation.*;
import javafx.scene.image.ImageView;
import fr.cordonnier.tcg.models.*;
import javafx.event.EventHandler;

public class PlayerFinished3Controller implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.scene.image.ImageView fausseCarte;

    public PlayerFinished3Controller(javafx.scene.image.ImageView fausseCarte) {
        this.fausseCarte = fausseCarte;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            fausseCarte.setImage(ImageCache.getImage("/images/cards/verso_card.png"));
    }
}
