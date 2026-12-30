package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import java.util.List;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopAction4Controller implements EventHandler<javafx.event.ActionEvent> {
    private final java.util.List<fr.cordonnier.tcg.models.Cost> costs;
    private final fr.cordonnier.tcg.models.Player p;
    private final boolean conso;
    private final java.lang.Runnable action;
    private final fr.cordonnier.tcg.views.CoopGameView owner;

    public JeuCoopAction4Controller(java.util.List<fr.cordonnier.tcg.models.Cost> costs, fr.cordonnier.tcg.models.Player p, boolean conso, java.lang.Runnable action, fr.cordonnier.tcg.views.CoopGameView owner) {
        this.costs = costs;
        this.p = p;
        this.conso = conso;
        this.action = action;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
        owner.engine.confirmDiceSelection(p, costs, conso, action);
    }
}
