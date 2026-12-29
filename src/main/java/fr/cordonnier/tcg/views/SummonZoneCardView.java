package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import fr.cordonnier.tcg.utils.*;

public class SummonZoneCardView extends StackPane {
    public SummonZoneCardView(Summons card) {

        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/cards/Summon/" + card.getId() + "_Card.png"));

        // 4. REDIMENSIONNEMENT FINAL
        // Maintenant que l'image est un carré parfait, on l'affiche en 50x50
        iv.setFitWidth(100);
        iv.setFitHeight(100);

        // 2. Le badge de la durée
        StackPane duree = card.getDisplayDuration();

        // Le badge des dégas
        StackPane dmg = card.getDisplayDamage();

        // 3. LE CONTENEUR (Modifié pour coller à l'image)
        StackPane cardLayout = this;

        // On force le StackPane à ne pas être plus grand que l'ImageView

        cardLayout.getChildren().addAll(iv, duree, dmg);

        // Alignement de la durée
        StackPane.setAlignment(duree, Pos.TOP_RIGHT);
        StackPane.setMargin(duree, new Insets(-10, -10, 0, 0));

        // Alignement des dégas
        StackPane.setAlignment(dmg, Pos.BOTTOM_LEFT);

        card.affichageZone = this;
    }
}
