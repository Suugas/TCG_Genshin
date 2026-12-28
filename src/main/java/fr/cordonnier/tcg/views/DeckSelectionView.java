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

public class DeckSelectionView extends VBox {
    public final Button back = new Button("Retour");
    public final Button choose = new Button("Selectionnez un deck");
    public final Button play = new Button("LANCER");
    public final Button mode = new Button("⚫Passer Offline");
    private final VBox selected = new VBox(20);

    public DeckSelectionView(List<CharacterList> characters) {
        super(10);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #c88c56");
        back.setStyle("-fx-font-size: 20px;");
        Label title = new Label("Sélection des Decks", back);
        title.setStyle("-fx-font-size: 50px; -fx-text-fill: lightgray;");
        Label name = new Label("Joueur 2");
        name.setStyle("-fx-font-size: 75px; -fx-text-fill: lightgray;");
        name.setVisible(false);
        choose.setPrefWidth(200);
        play.setStyle("-fx-font-size: 30px");
        show(characters);
        VBox player = new VBox(10, name, selected, choose);
        player.setAlignment(Pos.CENTER);
        HBox list = new HBox(10, player);
        list.setAlignment(Pos.CENTER);
        list.setStyle("-fx-background-color: rgb(22, 31, 38.6); -fx-border-color: lightgray; -fx-border-width: 3px;"
                + "-fx-border-radius: 5%; -fx-background-radius: 35.35;");
        list.setPadding(new Insets(30));
        list.setMaxWidth(Region.USE_PREF_SIZE);
        getChildren().addAll(title, list, mode, play);
    }

    public void show(List<CharacterList> characters) {
        Label spacer = new Label("Joueur 2");
        spacer.setStyle("-fx-font-size: 75px; -fx-text-fill: lightgray;");
        selected.getChildren().setAll(spacer, new DeckView(characters), choose);
    }
}
