package fr.cordonnier.tcg.views;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DeckEditorView extends BorderPane {
    public final VBox deckList = new VBox(6);
    public final DeckView content = new DeckView();
    public final TextField newName = new TextField("Nouveau deck");
    public final Button create = new Button("Créer");
    public final Button back = new Button("Enregistrer et revenir");
    public final Label message = new Label("Cliquez sur un personnage ou une carte pour le remplacer.");

    public DeckEditorView() {
        VBox left = new VBox(10, back, deckList, newName, create);
        left.setStyle("-fx-padding: 10;");
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        setLeft(left);
        setCenter(scroll);
        setBottom(message);
        BorderPane.setAlignment(message, Pos.CENTER);
    }
}
