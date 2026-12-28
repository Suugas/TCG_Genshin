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
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.util.Duration;

/** Halo doré clignotant sur une cible possible. */
public class IndicatorView extends Region {
    public IndicatorView() {
        setStyle("-fx-background-color: rgba(255, 215, 0, 0.3); -fx-border-color: gold; -fx-border-width: 3px;"
                + "-fx-border-radius: 10px; -fx-background-radius: 5px;");
        setCursor(Cursor.HAND);
        FadeTransition blink = new FadeTransition(Duration.seconds(0.8), this);
        blink.setFromValue(0.2);
        blink.setToValue(0.9);
        blink.setCycleCount(Animation.INDEFINITE);
        blink.setAutoReverse(true);
        blink.play();
    }
}
