package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.Duration;
import java.util.List;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopFinishedController implements EventHandler<javafx.event.ActionEvent> {
    public final javafx.scene.layout.StackPane carteFinale;
    public final javafx.scene.layout.Pane layerCartes;
    public final javafx.scene.image.ImageView fantome;
    public final javafx.scene.layout.StackPane snapNode;
    public final javafx.scene.SnapshotParameters params;
    public final java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser;
    public final fr.cordonnier.tcg.models.cards.Card c;
    public final javafx.scene.text.Text title;
    public final javafx.scene.text.Text texte;
    public final javafx.scene.layout.VBox description;
    public final int[] cartesArrivees;
    public final int cartesAPiocher;
    public final javafx.scene.layout.VBox uiBox;

    public JeuCoopFinishedController(javafx.scene.layout.StackPane carteFinale, javafx.scene.layout.Pane layerCartes, javafx.scene.image.ImageView fantome, javafx.scene.layout.StackPane snapNode, javafx.scene.SnapshotParameters params, java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser, fr.cordonnier.tcg.models.cards.Card c, javafx.scene.text.Text title, javafx.scene.text.Text texte, javafx.scene.layout.VBox description, int[] cartesArrivees, int cartesAPiocher, javafx.scene.layout.VBox uiBox) {
        this.carteFinale = carteFinale;
        this.layerCartes = layerCartes;
        this.fantome = fantome;
        this.snapNode = snapNode;
        this.params = params;
        this.cartesADefausser = cartesADefausser;
        this.c = c;
        this.title = title;
        this.texte = texte;
        this.description = description;
        this.cartesArrivees = cartesArrivees;
        this.cartesAPiocher = cartesAPiocher;
        this.uiBox = uiBox;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                    // Lire la position de la carte dans la HBox une fois layoutée
                    javafx.geometry.Bounds bounds = carteFinale.localToScene(carteFinale.getBoundsInLocal());
                    javafx.geometry.Bounds layerBounds = layerCartes.localToScene(layerCartes.getBoundsInLocal());
                    double targetX = bounds.getMinX() - layerBounds.getMinX() + bounds.getWidth() / 2 - 66;
                    double targetY = bounds.getMinY() - layerBounds.getMinY();

                    TranslateTransition fly = new TranslateTransition(Duration.millis(300), fantome);
                    fly.setToX(targetX - fantome.getLayoutX());
                    fly.setToY(targetY - fantome.getLayoutY());

                    ScaleTransition flipOut = new ScaleTransition(Duration.millis(150), fantome);
                    flipOut.setToX(0);
                    flipOut.setOnFinished(new fr.cordonnier.tcg.controller.JeuCoopFinishedFinishedController(this));

                    ScaleTransition flipIn = new ScaleTransition(Duration.millis(150), fantome);
                    flipIn.setToX(1);

                    SequentialTransition seq = new SequentialTransition(fly, flipOut, flipIn);
                    seq.setOnFinished(new fr.cordonnier.tcg.controller.JeuCoopFinished2Finished2Controller(this));
                    seq.play();
    }
}
