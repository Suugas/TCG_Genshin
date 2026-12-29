package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import fr.cordonnier.tcg.utils.*;

public class SupportZoneCardView extends StackPane {
    public SupportZoneCardView(SupportCard card) {

        String path = "/images/cards/cards/Support/" + card.getId() + "_Card.png";
        ImageView iv = new ImageView(ImageCache.getImage(path));

        // 4. REDIMENSIONNEMENT FINAL
        // Maintenant que l'image est un carré parfait, on l'affiche en 50x50
        iv.setFitWidth(100);
        iv.setPreserveRatio(true);

        // 3. LE CONTENEUR (Modifié pour coller à l'image)
        StackPane cardLayout = this;

        // On force le StackPane à ne pas être plus grand que l'ImageView
        cardLayout.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        // 2. Le badge des PV

        StackPane durLabel = card.getDisplayDuration();
        // Alignement des PV
        StackPane.setAlignment(durLabel, Pos.TOP_RIGHT);
        StackPane.setMargin(durLabel, new Insets(-10, -10, 0, 0));

        cardLayout.getChildren().addAll(iv, durLabel);

        // Effet visuel au survol (facultatif mais recommandé pour le feedback)
        cardLayout.setOnMouseEntered(e -> cardLayout.setStyle("-fx-border-color: yellow; -fx-border-width: 3px;"));
        cardLayout.setOnMouseExited(e -> cardLayout.setStyle("-fx-border-color: transparent;"));

        cardLayout.setCursor(Cursor.HAND);
        card.affichageZone = this;
    }
}
