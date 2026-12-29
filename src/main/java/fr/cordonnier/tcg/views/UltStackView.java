package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Pos;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;

public class UltStackView extends VBox {
    public UltStackView(Character c) {

        int nbStacks = c.getMaxEnergy();
        VBox res = this;

        for (int i=1; i<=nbStacks; i++) {
            // On charge les images
            ImageView badge = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Energy_Cost.png"));
            ImageView star = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Star.png"));

            // On définit la taille
            badge.setFitHeight(25);
            badge.setPreserveRatio(true);
            star.setFitHeight(25);
            star.setPreserveRatio(true);

            StackPane stack = new StackPane(badge);
            if (c.stackUlt >= i) {
                stack.getChildren().add(star);
            }
            stack.setAlignment(Pos.CENTER);
            res.getChildren().add(stack);
        }
        res.setAlignment(Pos.TOP_LEFT);
        res.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

    }
}
