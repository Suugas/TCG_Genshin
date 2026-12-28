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

/** Carte avec ses coûts : 133 px en main, 120 px dans les menus. */
public class CardView extends StackPane {
    private final CardInfo card;

    public CardView(CardInfo card, double width) {
        this.card = card;
        ImageView iv = Images.width("/images/cards/cards/" + card.id + "_Card.jpg", width);
        iv.setCursor(Cursor.HAND);
        CostListView costs = new CostListView(card.cost);
        setAlignment(costs, Pos.TOP_LEFT);
        setMargin(costs, new Insets(-5, 0, 0, -15));
        getChildren().addAll(iv, costs);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
    }

    public CardInfo getCard() { return card; }
}
