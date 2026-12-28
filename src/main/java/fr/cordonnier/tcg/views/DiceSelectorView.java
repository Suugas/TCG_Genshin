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

/** Volet de droite pour payer avec ses dés. */
public class DiceSelectorView extends StackPane {
    public final FlowPane dices = new FlowPane();
    public final Label close = new Label(">");
    public final Button valid = new Button("Valider ma sélection");

    public DiceSelectorView(double height) {
        double width = 216;
        dices.setMaxWidth(width / 1.5);
        dices.setAlignment(Pos.CENTER);
        close.setStyle("-fx-background-color: yellow; -fx-border-color: black; -fx-font-size: 15px");
        close.setCursor(Cursor.HAND);
        setAlignment(close, Pos.CENTER_LEFT);
        setAlignment(valid, Pos.BOTTOM_CENTER);
        Region back = new Region();
        back.setMaxSize(width, Double.MAX_VALUE);
        back.setPrefSize(width, Double.MAX_VALUE);
        back.setStyle("-fx-background-color: rgba(200, 140, 86, 0.75);");
        getChildren().addAll(back, dices, close, valid);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setMaxWidth(width);
        StackPane.setMargin(this, new Insets(height / 5, 0, height / 5, 0));
        StackPane.setAlignment(this, Pos.CENTER_RIGHT);
    }
}
