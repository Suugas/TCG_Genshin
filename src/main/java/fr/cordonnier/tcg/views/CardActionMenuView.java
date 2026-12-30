package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;

public class CardActionMenuView extends VBox {
    public CardActionMenuView(StackPane layout, Card card, Player p, GameEngine engine) {

        ImageView btnValid = new ImageView(ImageCache.getImage("/images/valid.png"));
        ImageView btnInfo = new ImageView(ImageCache.getImage("/images/info.png"));
        ImageView btnDelete = new ImageView(ImageCache.getImage("/images/trash.png"));

        btnValid.setFitWidth(35);
        btnValid.setPreserveRatio(true);
        btnValid.setCursor(Cursor.HAND);

        btnInfo.setFitWidth(35);
        btnInfo.setPreserveRatio(true);
        btnInfo.setCursor(Cursor.HAND);

        btnDelete.setFitWidth(35);
        btnDelete.setPreserveRatio(true);
        btnDelete.setCursor(Cursor.HAND);

        VBox menu = this;
        setSpacing(5);
        getChildren().addAll(btnValid, btnInfo, btnDelete);
        menu.setId("MENU_ACTION");
        menu.setAlignment(Pos.CENTER);
        menu.setStyle("-fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 5;");

        // 1. BOUTON VALIDE : Fait juste disparaître les boutons
        btnValid.setOnMouseClicked(new fr.cordonnier.tcg.controller.ValidCardButtonController(card, p, engine));
        // 2. BOUTON INFO : En attente pour plus tard
        btnInfo.setOnMouseClicked(new fr.cordonnier.tcg.controller.InfoCardButtonController(engine, card, p, layout, menu));

        // 3. BOUTON DELETE : Jette la carte à la poubelle
        btnDelete.setOnMouseClicked(new fr.cordonnier.tcg.controller.TrashCardButtonController(layout, menu, engine, p, card));

    
    }
}
