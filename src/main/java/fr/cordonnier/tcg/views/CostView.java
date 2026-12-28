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
import javafx.scene.effect.Bloom;

/** Pastille de coût des compétences (et dés de la réserve). */
public class CostView extends StackPane {
    public CostView(Cost cost, boolean reduced) {
        ImageView iv = icon(cost.element());
        iv.setFitWidth(cost.element() == Element.OMNI ? 36 : 40);
        Label c = new Label("" + cost.qte());
        c.setStyle("-fx-text-fill: " + (reduced ? "#00ff88" : "white") + "; -fx-font-weight: bold; -fx-font-size: 25px;"
                + "-fx-effect: dropshadow(three-pass-box, black, 0.5, 0.5, 0, 0);");
        getChildren().addAll(iv, c);
    }

    public static ImageView icon(Element element) {
        ImageView iv = Images.width("/images/costs/" + element.name().toLowerCase() + "_Cost_1.png", 35);
        iv.setCursor(Cursor.HAND);
        iv.setEffect(new Bloom(0.725));
        return iv;
    }
}
