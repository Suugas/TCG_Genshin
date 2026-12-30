package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;

public class SwitchMenuView extends VBox {
    public SwitchMenuView(StackPane layout, Character c, Player p, GameEngine engine) {

        ImageView btnReload = new ImageView(ImageCache.getImage("/images/reload.png"));

        btnReload.setFitWidth(35);
        btnReload.setPreserveRatio(true);
        btnReload.setCursor(Cursor.HAND);

        VBox menu = this;
        getChildren().add(btnReload);
        menu.setId("MENU_SWITCH");
        menu.setAlignment(Pos.CENTER);
        menu.setStyle("-fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 5;");

        btnReload.setOnMouseClicked(new fr.cordonnier.tcg.controller.SwitchMenuViewMouseClickedController(p, engine, c, layout, menu));

    
    }
}
