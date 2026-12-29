package fr.cordonnier.tcg.controller;

import java.util.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.animation.*;
import javafx.scene.image.ImageView;
import fr.cordonnier.tcg.models.*;
import javafx.event.EventHandler;

public class PlayerFinished2Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final javafx.scene.image.ImageView fausseCarte;
    private final int index;
    private final int cartesAPiocher;
    private final java.lang.Runnable finAction;
    private final fr.cordonnier.tcg.models.Player owner;

    public PlayerFinished2Controller(fr.cordonnier.tcg.models.jeu.Jeu jeu, javafx.scene.image.ImageView fausseCarte, int index, int cartesAPiocher, java.lang.Runnable finAction, fr.cordonnier.tcg.models.Player owner) {
        this.jeu = jeu;
        this.fausseCarte = fausseCarte;
        this.index = index;
        this.cartesAPiocher = cartesAPiocher;
        this.finAction = finAction;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            jeu.plt.grid.getChildren().remove(fausseCarte);
            if (index == cartesAPiocher - 1) {
                jeu.plt.updateMainP(jeu, owner);
            }
            finAction.run();
    }
}
