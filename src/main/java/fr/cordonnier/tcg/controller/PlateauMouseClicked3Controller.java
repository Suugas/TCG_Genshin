package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.plateau.*;
import javafx.event.EventHandler;

public class PlateauMouseClicked3Controller implements EventHandler<javafx.scene.input.MouseEvent> {
    private final javafx.animation.FadeTransition clignotement;
    private final fr.cordonnier.tcg.models.cards.Card c;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;

    public PlateauMouseClicked3Controller(javafx.animation.FadeTransition clignotement, fr.cordonnier.tcg.models.cards.Card c, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.jeu.Jeu jeu) {
        this.clignotement = clignotement;
        this.c = c;
        this.p = p;
        this.jeu = jeu;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
            // TRÈS IMPORTANT : On arrête l'animation pour libérer la mémoire
            clignotement.stop();
            System.out.println("Zone d'invocation cliquée : On joue " + c.getName());
            c.executerCarte(p, jeu, null, null);
    }
}
