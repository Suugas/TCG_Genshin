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

/** Bulle nom + texte d'une carte, pendant le mulligan ou un choix. */
public class CardTextView extends VBox {
    private final Text title = new Text();
    private final Text text = new Text();

    public CardTextView() {
        super(5);
        title.setStyle("-fx-fill: lightgray; -fx-font-size: 30;");
        text.setStyle("-fx-fill: white; -fx-font-size: 20;");
        title.setWrappingWidth(270);
        text.setWrappingWidth(270);
        getChildren().addAll(title, text);
        setAlignment(Pos.CENTER);
        setMaxSize(280, Region.USE_PREF_SIZE);
        setPadding(new Insets(10));
        setStyle(Images.PANEL);
        setVisible(false);
        StackPane.setAlignment(this, Pos.TOP_LEFT);
        StackPane.setMargin(this, new Insets(80, 0, 20, 40));
    }

    public void show(CardInfo card) {
        title.setText(card.title);
        text.setText(card.description);
        setVisible(true);
    }
}
