package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import java.awt.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.utils.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.*;
import javafx.event.EventHandler;

public class AppActionController implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.App owner;

    public AppActionController(fr.cordonnier.tcg.App owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            owner.showMenu();
    }
}
