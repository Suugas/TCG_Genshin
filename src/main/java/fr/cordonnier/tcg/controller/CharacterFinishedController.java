package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.characters.*;
import javafx.animation.*;
import javafx.scene.layout.*;
import java.util.*;
import fr.cordonnier.tcg.models.character.*;
import javafx.event.EventHandler;

public class CharacterFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final java.lang.Runnable actionDeFin;

    public CharacterFinishedController(java.lang.Runnable actionDeFin) {
        this.actionDeFin = actionDeFin;
    }

    @Override
    public void handle(javafx.event.ActionEvent event) {
                if (actionDeFin != null) {
                    actionDeFin.run();
                }
    }
}
