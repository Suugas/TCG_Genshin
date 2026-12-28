package fr.cordonnier.tcg.views;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Fenêtre modale dans le plateau : titre, éléments à choisir, boutons. */
public class ChoiceDialogView extends VBox {
    public final FlowPane items = new FlowPane(10, 10);
    public final HBox buttons = new HBox(12);

    public ChoiceDialogView(String title) {
        super(18);
        Label label = new Label(title);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 24px;");
        items.setAlignment(Pos.CENTER);
        items.setPrefWrapLength(700);
        buttons.setAlignment(Pos.CENTER);
        getChildren().addAll(label, items, buttons);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(10,15,25,0.92); -fx-padding: 25; -fx-background-radius: 14;");
        setMaxSize(760, USE_PREF_SIZE);
    }

    public Button addButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-font-size: 16px;");
        buttons.getChildren().add(b);
        return b;
    }
}
