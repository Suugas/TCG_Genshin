package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.Duration;
import java.util.List;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuLocalFinishedController implements EventHandler<javafx.event.ActionEvent> {
    public final javafx.scene.layout.StackPane carteFinale;
    public final javafx.scene.layout.Pane layerAnimations;
    public final javafx.scene.image.ImageView fantome;
    private final javafx.scene.layout.StackPane snapNode;
    private final javafx.scene.SnapshotParameters params;
    public final java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser;
    public final fr.cordonnier.tcg.models.cards.Card c;
    public final boolean estJ1;
    public final javafx.scene.text.Text titleDesc;
    public final javafx.scene.text.Text texteDesc;
    public final javafx.scene.layout.VBox description;
    public final int[] cartesArrivees;
    public final int cartesAPiocher;
    public final javafx.scene.control.Button targetBtn;

    public JeuLocalFinishedController(javafx.scene.layout.StackPane carteFinale, javafx.scene.layout.Pane layerAnimations, javafx.scene.image.ImageView fantome, javafx.scene.layout.StackPane snapNode, javafx.scene.SnapshotParameters params, java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser, fr.cordonnier.tcg.models.cards.Card c, boolean estJ1, javafx.scene.text.Text titleDesc, javafx.scene.text.Text texteDesc, javafx.scene.layout.VBox description, int[] cartesArrivees, int cartesAPiocher, javafx.scene.control.Button targetBtn) {
        this.carteFinale = carteFinale;
        this.layerAnimations = layerAnimations;
        this.fantome = fantome;
        this.snapNode = snapNode;
        this.params = params;
        this.cartesADefausser = cartesADefausser;
        this.c = c;
        this.estJ1 = estJ1;
        this.titleDesc = titleDesc;
        this.texteDesc = texteDesc;
        this.description = description;
        this.cartesArrivees = cartesArrivees;
        this.cartesAPiocher = cartesAPiocher;
        this.targetBtn = targetBtn;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                        // On calcule où l'HBox a physiquement placé la carte invisible
                        javafx.geometry.Bounds bounds = carteFinale.localToScene(carteFinale.getBoundsInLocal());
                        javafx.geometry.Bounds layerBounds = layerAnimations.localToScene(layerAnimations.getBoundsInLocal());

                        double targetX = bounds.getMinX() - layerBounds.getMinX() + bounds.getWidth() / 2 - 66;
                        double targetY = bounds.getMinY() - layerBounds.getMinY();

                        TranslateTransition fly = new TranslateTransition(Duration.millis(300), fantome);
                        fly.setToX(targetX - fantome.getLayoutX());
                        fly.setToY(targetY - fantome.getLayoutY());

                        ScaleTransition flipOut = new ScaleTransition(Duration.millis(150), fantome);
                        flipOut.setToX(0);
                        flipOut.setOnFinished(e2 -> fantome.setImage(snapNode.snapshot(params, null)));

                        ScaleTransition flipIn = new ScaleTransition(Duration.millis(150), fantome);
                        flipIn.setToX(1);

                        SequentialTransition seq = new SequentialTransition(fly, flipOut, flipIn);
                        seq.setOnFinished(new fr.cordonnier.tcg.controller.JeuLocalFinishedFinishedController(this));
                        seq.play();
    }
}
