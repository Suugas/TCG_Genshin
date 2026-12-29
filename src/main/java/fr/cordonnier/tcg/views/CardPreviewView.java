package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;

public class CardPreviewView extends StackPane {
    public CardPreviewView(Card card) {

        String path = "/images/cards/cards/" + card.getId() + "_Card.jpg";

        ImageView iv = new ImageView(ImageCache.getImage(path));
        iv.setFitWidth(120);
        iv.setPreserveRatio(true);
        iv.setCursor(Cursor.HAND);

        VBox costDisplay = new CostView(card.getCost());
        StackPane.setAlignment(costDisplay, Pos.TOP_LEFT);
        StackPane.setMargin(costDisplay, new Insets(-5, 0, 0, -15));

        // 3. LE CONTENEUR (Modifié pour coller à l'image)
        getChildren().addAll(iv, costDisplay);

    }
}
