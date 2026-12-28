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
import javafx.scene.paint.Color;
import javafx.util.Duration;

/** Étoile de dégâts qui apparaît sur la cible. */
public class DamageView extends StackPane {
    private final ImageView icon = Images.height("/images/damage_icon.png", 170);
    private final Label damage;

    public DamageView(int amount, Color color) {
        damage = new Label("-" + amount);
        damage.setStyle("-fx-font-size: 120px; -fx-effect: dropshadow(three-pass-box, white, 1, 2.0, 1, 1); -fx-font-weight: bold;");
        damage.setTextFill(color);
        getChildren().addAll(icon, damage);
    }

    /** Position à donner pour centrer l'étoile sur un point. */
    public void centerOn(Point2D p) {
        setLayoutX(p.getX() - icon.getLayoutBounds().getWidth() / 2);
        setLayoutY(p.getY() - icon.getLayoutBounds().getHeight() / 2);
    }

    public void play(Runnable done) {
        Timeline animation = new Timeline(
                frame(0, 0, 0), frame(200, 1.2, null), frame(300, null, 2.0),
                frame(500, 1.0, 1), frame(1500, 1.0, 1), frame(1700, 0.0, 0));
        animation.setOnFinished(e -> done.run());
        animation.play();
    }

    private KeyFrame frame(int ms, Number iconScale, Number textScale) {
        var values = new java.util.ArrayList<KeyValue>();
        if (iconScale != null) {
            values.add(new KeyValue(icon.scaleXProperty(), iconScale));
            values.add(new KeyValue(icon.scaleYProperty(), iconScale));
        }
        if (textScale != null) {
            values.add(new KeyValue(damage.scaleXProperty(), textScale));
            values.add(new KeyValue(damage.scaleYProperty(), textScale));
        }
        return new KeyFrame(Duration.millis(ms), values.toArray(KeyValue[]::new));
    }
}
