package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import java.util.*;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import fr.cordonnier.tcg.models.*;
import javafx.event.EventHandler;

public class PlayerFinished4Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final java.lang.Runnable fin;
    private final fr.cordonnier.tcg.models.Player owner;

    public PlayerFinished4Controller(fr.cordonnier.tcg.modelsBis.GameEngine engine, java.lang.Runnable fin, fr.cordonnier.tcg.models.Player owner) {
        this.engine = engine;
        this.fin = fin;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                    if (!(engine.board().getOtherPlayer(owner).getFront().pv > 0)){
                        engine.requireReplacement(engine.board().getOtherPlayer(owner), fin);
                    }else fin.run();
    }
}
