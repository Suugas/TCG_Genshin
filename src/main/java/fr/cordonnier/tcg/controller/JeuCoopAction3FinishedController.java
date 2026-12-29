package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;
import fr.cordonnier.tcg.controller.*;

public class JeuCoopAction3FinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.controller.JeuCoopAction3Controller owner;

    public JeuCoopAction3FinishedController(fr.cordonnier.tcg.controller.JeuCoopAction3Controller owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent event) {
                                        owner.owner.sendToNet(CommandCodec.encode(new PhaseOver()));
    }
}
