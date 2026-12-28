package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.*;

/** Salle d'attente en ligne. */
public class WaitingView extends StackPane {
    private final Label text = new Label("CONNEXION ...");

    public WaitingView() {
        text.setStyle("-fx-text-fill: black; -fx-font-size: 20px; -fx-font-weight: bold;");
        getChildren().add(text);
        setPrefSize(700, 500);
        setStyle("-fx-background-color: white");
    }

    public void waiting() { text.setText("En attente d'un autre joueur..."); }

    public void starting() {
        text.setText("Lancement...");
        text.setStyle("-fx-text-fill: green; -fx-font-size: 24px; -fx-font-weight: bold;");
    }

    public void error(String message) {
        text.setText(message);
        text.setStyle("-fx-text-fill: red; -fx-font-size: 16px; -fx-font-weight: bold;");
    }
}
