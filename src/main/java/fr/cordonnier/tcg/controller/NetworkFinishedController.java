package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import java.io.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class NetworkFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final int whoStarts;
    private final fr.cordonnier.tcg.models.jeu.Network owner;

    public NetworkFinishedController(int whoStarts, fr.cordonnier.tcg.models.jeu.Network owner) {
        this.whoStarts = whoStarts;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            ((JeuCoop) owner.jeu).setIdStartPlayer(whoStarts);
            owner.jeu.sendToNet(owner.jeu.p2.getDeck().toString());
            owner.jeu.launch();
    }
}
