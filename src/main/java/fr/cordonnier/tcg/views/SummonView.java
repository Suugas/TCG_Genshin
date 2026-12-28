package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.List;

public class SummonView extends StackPane {
    public SummonView(Summon s) {
        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/cards/Summon/" + s.info.id + "_Card.png"));
        iv.setFitWidth(100);
        iv.setFitHeight(100);
        String icon = s.info == SummonInfo.REFLECTION ? "shield" : "sandglass";
        CounterView usages = new CounterView(new ImageView(ImageCache.getImage("/images/cards/cards/hud/" + icon + ".png")), "" + s.usages);
        CounterView dmg = new CounterView(new ImageView(ImageCache.getImage("/images/types_damage/" + s.info.type.name() + "-dmg.png")), "" + s.info.dmg);
        getChildren().addAll(iv, usages, dmg);
        setAlignment(usages, Pos.TOP_RIGHT);
        setMargin(usages, new Insets(-10, -10, 0, 0));
        setAlignment(dmg, Pos.BOTTOM_LEFT);
    }
}
