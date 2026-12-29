package fr.cordonnier.tcg.controller;

import java.util.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.animation.*;
import fr.cordonnier.tcg.models.*;
import javafx.event.EventHandler;

public class PlayerFinished4Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final java.lang.Runnable fin;
    private final fr.cordonnier.tcg.models.Player owner;

    public PlayerFinished4Controller(fr.cordonnier.tcg.models.jeu.Jeu jeu, java.lang.Runnable fin, fr.cordonnier.tcg.models.Player owner) {
        this.jeu = jeu;
        this.fin = fin;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                    if (!(jeu.plt.getOtherPlayer(owner).getFront().pv > 0)){
                        jeu.displayCharacterSelector(jeu.plt.getOtherPlayer(owner), fin);
                    }else fin.run();
    }
}
