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
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.util.Duration;

/** Main du joueur local : se déploie au survol. */
public class HandView extends HBox {
    private final Timeline entering, exiting;

    public HandView(List<CardView> cards, double gridWidth, Runnable onOpen, Runnable onClose) {
        super(-80);
        setAlignment(Pos.BOTTOM_CENTER);
        double origin = -20 + 136.8;
        setTranslateY(origin);
        entering = new Timeline(new KeyFrame(Duration.millis(50),
                new KeyValue(spacingProperty(), -7.8 * cards.size() + 31.4),
                new KeyValue(translateYProperty(), 0),
                new KeyValue(translateXProperty(), gridWidth * 0.10)));
        exiting = new Timeline(new KeyFrame(Duration.millis(50),
                new KeyValue(spacingProperty(), -80),
                new KeyValue(translateYProperty(), origin),
                new KeyValue(translateXProperty(), 0)));
        setPickOnBounds(false);
        if (cards.isEmpty()) {
            PlaceholderView empty = new PlaceholderView();
            empty.setPrefSize(150, 200);
            getChildren().add(empty);
            return;
        }
        getChildren().addAll(cards);
        setOnMouseEntered(e -> open(onOpen));
        setOnMouseExited(e -> close(onClose));
    }

    private void open(Runnable after) {
        exiting.stop();
        entering.play();
        after.run();
    }

    private void close(Runnable after) {
        entering.stop();
        exiting.play();
        after.run();
    }
}
