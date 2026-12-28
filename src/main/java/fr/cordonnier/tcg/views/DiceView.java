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

/** Dé sélectionnable dans le volet de paiement. */
public class DiceView extends StackPane {
    public DiceView(Element face) {
        ImageView iv = CostView.icon(face);
        iv.setFitWidth(63.16);
        getChildren().add(iv);
    }

    public void select(boolean selected) {
        setStyle(selected ? "-fx-effect: dropshadow(three-pass-box, gold, 3, 1.0, 0, 0);" : "");
    }
}
