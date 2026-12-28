package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.persistence.DeckData;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.util.List;

/** Choix du deck, pseudo et salon. */
public class ConnectionView extends VBox {
    public final ComboBox<String> deck = new ComboBox<>();
    public final TextField pseudo = new TextField();
    public final TextField room = new TextField();
    public final Button connect = new Button("LANCER");
    public final Button back = new Button("Retour");
    public final Label status = new Label();

    public ConnectionView(List<DeckData> decks) {
        super(12);
        decks.forEach(d -> deck.getItems().add(d.name));
        deck.getSelectionModel().selectFirst();
        pseudo.setPromptText("Pseudo");
        room.setPromptText("ID de la room (1000 à 9999)");
        status.setStyle("-fx-text-fill: orange; -fx-font-size: 16px;");
        for (Control c : new Control[]{deck, pseudo, room, connect}) c.setMaxWidth(320);
        getChildren().addAll(deck, pseudo, room, connect, status, back);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #2c3e50;");
    }
}
