package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import fr.cordonnier.tcg.models.character.characters.ganyu.*;
import javafx.event.EventHandler;

public class ganyu_atk_2Finished3Controller implements EventHandler<javafx.event.ActionEvent> {
    private final java.lang.Runnable actionFin;

    public ganyu_atk_2Finished3Controller(java.lang.Runnable actionFin) {
        this.actionFin = actionFin;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
                actionFin.run();
    }
}
