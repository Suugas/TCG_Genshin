package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;
import fr.cordonnier.tcg.controller.*;

public class JeuCoopFinishedFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.controller.JeuCoopFinishedController owner;

    public JeuCoopFinishedFinishedController(fr.cordonnier.tcg.controller.JeuCoopFinishedController owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e2) {
                        owner.fantome.setImage(owner.snapNode.snapshot(owner.params, null));
    }
}
