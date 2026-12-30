package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;

public class CardView extends StackPane {
    public CardView(Card card, Player p, GameEngine engine) {

        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/cards/" + card.getId() + "_Card.jpg"));
        iv.setFitWidth(133);
        iv.setPreserveRatio(true);
        iv.setCursor(Cursor.HAND);

        VBox costDisplay = new CostView(card.getCost());

        // 3. LE CONTENEUR (Modifié pour coller à l'image)
        StackPane cardLayout = this;
        getChildren().addAll(iv, costDisplay);

        // On force le StackPane à ne pas être plus grand que l'ImageView
        cardLayout.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        StackPane.setAlignment(costDisplay, Pos.TOP_LEFT);

        // Décalage négatif pour l'effet "débordement" sur le coin
        StackPane.setMargin(costDisplay, new Insets(-5, 0, 0, -15));

        cardLayout.setOnMouseClicked(new fr.cordonnier.tcg.controller.CardViewController(p, cardLayout, engine, card));        // Effet visuel au survol (facultatif mais recommandé pour le feedback)
        card.affichageInGame = this;
    }
}
