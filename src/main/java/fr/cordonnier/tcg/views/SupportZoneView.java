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

public class SupportZoneView extends FlowPane {
    public SupportZoneView(List<SupportView> supports) {
        super(20, 20);
        setPrefWrapLength(100);
        setAlignment(Pos.CENTER);
        if (!supports.isEmpty()) {
            getChildren().addAll(supports);
            return;
        }
        PlaceholderView empty = new PlaceholderView();
        empty.setMaxSize(150, 150);
        getChildren().add(empty);
    }
}
