package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import fr.cordonnier.tcg.models.character.characters.ganyu.*;
import javafx.event.EventHandler;

public class ganyu_atk_2Finished2Controller implements EventHandler<javafx.event.ActionEvent> {
    private final java.lang.Runnable fin;

    public ganyu_atk_2Finished2Controller(java.lang.Runnable fin) {
        this.fin = fin;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
                fin.run();
    }
}
