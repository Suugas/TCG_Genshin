package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuLocalMouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final boolean[] relanceFaite;
    private final int indexJoueur;
    private final fr.cordonnier.tcg.models.Dice de;
    private final javafx.scene.paint.PhongMaterial materielDe;

    public JeuLocalMouseClickedController(boolean[] relanceFaite, int indexJoueur, fr.cordonnier.tcg.models.Dice de, javafx.scene.paint.PhongMaterial materielDe) {
        this.relanceFaite = relanceFaite;
        this.indexJoueur = indexJoueur;
        this.de = de;
        this.materielDe = materielDe;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
                            if (relanceFaite[indexJoueur]) return;
                            de.isClicked = !de.isClicked;
                            if (de.isClicked) materielDe.setDiffuseColor(Color.rgb(200, 100, 100));
                            else materielDe.setDiffuseColor(Color.WHITE);
    }
}
