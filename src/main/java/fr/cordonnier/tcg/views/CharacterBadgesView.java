package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;

public class CharacterBadgesView extends VBox {
    public CharacterBadgesView(Character c) {

        // 1. Le badge des PV
        Label hpLabel = new Label(String.valueOf(c.pv));
        hpLabel.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 25px;" +
                        "-fx-effect: dropshadow(three-pass-box, black, 1, 1.0, 0, 0);"
        );
        ImageView hpIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Health.png"));
        hpLabel.setAlignment(Pos.CENTER);
        hpIv.setFitHeight(65);
        hpIv.setPreserveRatio(true);
        StackPane hpPane = new StackPane(hpIv, hpLabel);

        // 2. Le badge des Armes
        StackPane weaponPane = new StackPane();
        weaponPane.setAlignment(Pos.CENTER);
        if (c.weapon != null){
            ImageView fondArmesIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/icon_items.png"));
            fondArmesIv.setFitHeight(40);
            fondArmesIv.setPreserveRatio(true);
            ImageView weaponIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Weapon.png"));
            weaponIv.setFitHeight(26);
            weaponIv.setPreserveRatio(true);

            weaponPane.getChildren().addAll(fondArmesIv, weaponIv);
        }

        // 3. Le badge des Artéfacts
        StackPane artePane = new StackPane();
        artePane.setAlignment(Pos.CENTER);
        if (c.arte != null){
            ImageView fondArteIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/icon_items.png"));
            fondArteIv.setFitHeight(40);
            fondArteIv.setPreserveRatio(true);
            ImageView arteIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Artifact.png"));
            arteIv.setFitHeight(26);
            arteIv.setPreserveRatio(true);

            artePane.getChildren().addAll(fondArteIv, arteIv);
        }

        // 4. Le badge des Talent
        StackPane talentPane = new StackPane();
        talentPane.setAlignment(Pos.CENTER);
        if (c.talent != null){
            ImageView fondTalentIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/icon_items.png"));
            fondTalentIv.setFitHeight(40);
            fondTalentIv.setPreserveRatio(true);
            ImageView talentIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Talent.png"));
            talentIv.setFitHeight(26);
            talentIv.setPreserveRatio(true);

            talentPane.getChildren().addAll(fondTalentIv, talentIv);
        }

        VBox res = this;
        getChildren().addAll(hpPane, weaponPane, artePane, talentPane);
        res.setAlignment(Pos.TOP_LEFT);
        res.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        res.setSpacing(3);

    }
}
