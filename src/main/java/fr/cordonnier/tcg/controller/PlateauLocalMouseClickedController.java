package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.plateau.*;
import javafx.event.EventHandler;

public class PlateauLocalMouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final javafx.scene.image.ImageView horsAction;
    private final javafx.scene.image.ImageView fleche;
    private final javafx.scene.image.ImageView _01;
    private final javafx.scene.image.ImageView _10;
    private final fr.cordonnier.tcg.models.plateau.PlateauLocal owner;

    public PlateauLocalMouseClickedController(fr.cordonnier.tcg.models.jeu.Jeu jeu, javafx.scene.image.ImageView horsAction, javafx.scene.image.ImageView fleche, javafx.scene.image.ImageView _01, javafx.scene.image.ImageView _10, fr.cordonnier.tcg.models.plateau.PlateauLocal owner) {
        this.jeu = jeu;
        this.horsAction = horsAction;
        this.fleche = fleche;
        this._01 = _01;
        this._10 = _10;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
            if (jeu.gameState == 1 && !jeu.entre2Tour) {
                Player joueurActif = owner.getPlayingPlayer();
                if (joueurActif == null) return;
                joueurActif.endRound(jeu, owner);
            } else if (jeu.gameState == 2) {
                horsAction.setOpacity(1);
                fleche.setOpacity(0);
                _01.setOpacity(0);
                _10.setOpacity(0);
            }
    }
}
