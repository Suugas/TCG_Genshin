package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.jeu.JeuLocal;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;

public class CharacterView extends StackPane {
    public CharacterView(Character c, Player p, Jeu jeu, Runnable actionSuivante) {

        if (c.pv <= 0){
            getChildren().add(new CharacterPortraitView(c));
            return;
        }
        String path = "/images/cards/characters/" + c.id.toString() + "_character_card.png";

        // 1. L'image de fond
        Image img = ImageCache.getImage(path);
        ImageView iv = new ImageView(img);
        iv.setFitWidth(133);
        iv.setPreserveRatio(true);

        // Les badges de pv et d'indications de stuff
        VBox hpBox = new CharacterBadgesView(c);

        // Les stack d'Ult
        VBox stackUlt = new UltStackView(c);
        StackPane.setAlignment(stackUlt, Pos.TOP_RIGHT);
        StackPane.setMargin(stackUlt, new Insets(15, -26, 0, 0));

        StackPane cardLayout = this;

        // On force le StackPane à ne pas être plus grand que l'ImageView
        cardLayout.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        // On définit les ELEMENTS appliqué
        HBox hBEleAppl = new AppliedElementsView(c);
        hBEleAppl.setAlignment(Pos.TOP_CENTER);
        StackPane.setAlignment(hBEleAppl, Pos.TOP_CENTER);
        StackPane.setMargin(hBEleAppl, new Insets(-35, 0, 0, 0));

        cardLayout.getChildren().addAll(iv, hpBox, stackUlt, hBEleAppl, new EffectListView(c));

        // On définit l'effet FROZEN
        if (c.isEffectApplied(EffectType.FROZEN)){
            VBox fr = new VBox();
            fr.setAlignment(Pos.CENTER);
            fr.setStyle("-fx-background-color: rgba(226,252,251,0.5); -fx-border-radius: 5%;");
            cardLayout.getChildren().add(fr);
        }

        // Alignement des PV
        StackPane.setAlignment(hpBox, Pos.TOP_LEFT);
        StackPane.setMargin(hpBox, new Insets(-10, 0, 0, -20));

        // --- RENDRE LA CARTE CLIQUABLE ---
        cardLayout.setOnMouseClicked(new fr.cordonnier.tcg.controller.CharacterViewMouseClickedController(jeu, p, c, actionSuivante, cardLayout));

        cardLayout.setCursor(Cursor.HAND);
        if (p.getFront() == null && jeu.plt != null && (!jeu.plt.isPlayer1(p) || jeu instanceof JeuLocal)) cardLayout.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(255, 255, 205, 1), 10, 0.8, 0, 0);");
        c.affichageInGame = this;
    }
}
