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

public class DicePoolView extends VBox {
    public DicePoolView(List<Element> pool) {
        for (Element e : pool) getChildren().add(CostView.icon(e));
        setAlignment(Pos.TOP_CENTER);
    }
}
