package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.utils.*;
import javafx.event.EventHandler;

public class ParticleSystemFinishedController implements EventHandler<javafx.event.ActionEvent> {

    public ParticleSystemFinishedController() {
    }

    @Override
    public void handle(javafx.event.ActionEvent actionEvent) {
            System.out.println("Déclanchement de l'animation");
    }
}
