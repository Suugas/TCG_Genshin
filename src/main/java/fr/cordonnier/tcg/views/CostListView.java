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

/** Coûts en colonne sur une carte. */
public class CostListView extends VBox {
    public CostListView(List<Cost> costs) {
        for (Cost c : costs) {
            ImageView iv = CostView.icon(c.element());
            iv.setFitWidth(50);
            Label label = Images.outlined("" + c.qte(), 40);
            StackPane cost = new StackPane(iv, label);
            cost.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            getChildren().add(cost);
        }
    }
}
