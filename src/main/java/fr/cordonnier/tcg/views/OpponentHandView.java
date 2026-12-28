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

public class OpponentHandView extends HBox {
    public OpponentHandView(int count) {
        super(-80);
        setAlignment(Pos.BOTTOM_LEFT);
        setTranslateY(-100);
        for (int i = 0; i < count; i++) getChildren().add(new CardBackView(120));
        if (count > 0) return;
        PlaceholderView empty = new PlaceholderView();
        empty.setPrefSize(150, 200);
        getChildren().add(empty);
    }
}
