package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.Summon;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;

public class SummonView extends StackPane {
    public SummonView(Summon summon) {
        Label usages = new Label(String.valueOf(summon.usages));
        Label dmg = new Label("⚔" + summon.info.dmg);
        usages.setStyle(Images.OUTLINED + "-fx-font-size: 20px;");
        dmg.setStyle(Images.OUTLINED + "-fx-font-size: 16px;");
        getChildren().addAll(Images.of("/images/cards/cards/Summon/" + summon.info.id + "_Card.png", 75, summon.info.title), usages, dmg);
        setAlignment(usages, Pos.TOP_RIGHT);
        setAlignment(dmg, Pos.BOTTOM_LEFT);
        setMinSize(75, 105);
        setMaxSize(75, 105);
        setStyle("-fx-cursor: hand;");
        Tooltip.install(this, new Tooltip(summon.info.title));
    }
}
