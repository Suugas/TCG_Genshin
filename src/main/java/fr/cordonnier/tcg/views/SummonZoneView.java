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

public class SummonZoneView extends FlowPane {
    public SummonZoneView(List<SummonView> summons) {
        super(10, 10);
        setPrefWrapLength(200);
        setAlignment(Pos.CENTER);
        if (!summons.isEmpty()) {
            getChildren().addAll(summons);
            return;
        }
        PlaceholderView empty = new PlaceholderView();
        empty.setPrefSize(150, 200);
        getChildren().add(empty);
    }
}
