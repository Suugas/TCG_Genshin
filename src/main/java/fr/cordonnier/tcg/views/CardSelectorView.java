package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.List;

/** Choix d'une carte parmi plusieurs (Masters of the Night-Wind). */
public class CardSelectorView extends StackPane {
    public final HBox cards = new HBox(60);
    public final Button valid = new Button("Confirmer");
    public final CardTextView description = new CardTextView();

    public CardSelectorView(String title) {
        Label label = new Label(title);
        label.setStyle("-fx-font-size: 100; -fx-text-fill: white;");
        cards.setAlignment(Pos.CENTER);
        VBox main = new VBox(80, label, cards, valid);
        main.setAlignment(Pos.CENTER);
        getChildren().addAll(main, description);
    }
}
