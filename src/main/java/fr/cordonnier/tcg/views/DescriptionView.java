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

/** Description défilante d'une carte. */
public class DescriptionView extends StackPane {
    public DescriptionView(CardInfo card) {
        Text name = new Text(card.title);
        name.setWrappingWidth(210);
        name.setStyle("-fx-fill: lightgray; -fx-font-size: 18px; -fx-font-weight: bold;");
        Text text = new Text(card.description);
        text.setStyle("-fx-fill: white; -fx-font-size: 18px; -fx-font-weight: bold");
        text.setWrappingWidth(210);
        VBox content = new VBox(5, name, text);
        content.setPadding(new Insets(5, 5, 5, 10));
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefWidth(250);
        scroll.setMaxHeight(250);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        Region back = new Region();
        back.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        back.setStyle(Images.PANEL);
        getChildren().addAll(back, scroll);
        setPrefWidth(270);
        setMaxHeight(300);
    }
}
