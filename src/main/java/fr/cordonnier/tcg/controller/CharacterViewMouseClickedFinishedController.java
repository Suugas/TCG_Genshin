package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.*;
import javafx.event.EventHandler;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.controller.*;

public class CharacterViewMouseClickedFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final java.lang.Runnable fin;

    public CharacterViewMouseClickedFinishedController(java.lang.Runnable fin) {
        this.fin = fin;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
                                fin.run();
    }
}
