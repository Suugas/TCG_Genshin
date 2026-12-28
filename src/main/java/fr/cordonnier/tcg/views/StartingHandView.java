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

/** Écran de la main de départ. */
public class StartingHandView extends StackPane {
    public final Pane cardLayer = new Pane();
    public final HBox cards = new HBox(17);
    public final CardTextView description = new CardTextView();
    public final Label title = new Label("Starting Hand");
    public final Button valid = new Button("Confirmer");
    public final VBox ui = new VBox(250, title, valid);

    public StartingHandView(double height) {
        GridPane background = twoRows();
        GridPane descriptions = twoRows();
        title.setStyle("-fx-font-size: 100; -fx-text-fill: white;");
        ui.setAlignment(Pos.CENTER);
        ui.setOpacity(0);
        StackPane uiBox = new StackPane(ui);
        uiBox.setPickOnBounds(false);
        background.add(uiBox, 0, 1);
        StackPane textBox = new StackPane(description);
        textBox.setPickOnBounds(false);
        descriptions.add(textBox, 0, 1);
        cards.setAlignment(Pos.CENTER);
        cards.setPickOnBounds(false);
        cards.setLayoutY(height * 0.75 - 93);
        cards.minWidthProperty().bind(cardLayer.widthProperty());
        cardLayer.getChildren().add(cards);
        cardLayer.setPickOnBounds(false);
        setPickOnBounds(false);
        getChildren().addAll(background, cardLayer, descriptions);
    }

    private static GridPane twoRows() {
        GridPane grid = new GridPane();
        RowConstraints row = new RowConstraints();
        row.setPercentHeight(50);
        ColumnConstraints col = new ColumnConstraints();
        col.setPercentWidth(100);
        col.setHalignment(HPos.CENTER);
        grid.getRowConstraints().addAll(row, row);
        grid.getColumnConstraints().add(col);
        grid.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        grid.setPickOnBounds(false);
        return grid;
    }
}
