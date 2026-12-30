package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import java.util.*;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import fr.cordonnier.tcg.models.*;
import javafx.event.EventHandler;

public class PlayerFinished5Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final fr.cordonnier.tcg.models.Player owner;

    public PlayerFinished5Controller(fr.cordonnier.tcg.modelsBis.GameEngine engine, fr.cordonnier.tcg.models.Player owner) {
        this.engine = engine;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                owner.getFront().disableDisplaySkillCharac(owner, engine);
    }
}
