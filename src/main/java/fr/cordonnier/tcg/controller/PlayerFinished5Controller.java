package fr.cordonnier.tcg.controller;

import java.util.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.animation.*;
import fr.cordonnier.tcg.models.*;
import javafx.event.EventHandler;

public class PlayerFinished5Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final fr.cordonnier.tcg.models.Player owner;

    public PlayerFinished5Controller(fr.cordonnier.tcg.models.jeu.Jeu jeu, fr.cordonnier.tcg.models.Player owner) {
        this.jeu = jeu;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                owner.getFront().disableDisplaySkillCharac(owner, jeu);
    }
}
