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

/** Fabrique d'ImageView et styles partagés, repris à l'identique du jeu d'origine. */
final class Images {
    private Images() {}

    static ImageView width(String path, double w) {
        ImageView iv = new ImageView(ImageCache.getImage(path));
        iv.setFitWidth(w);
        iv.setPreserveRatio(true);
        return iv;
    }

    static ImageView height(String path, double h) {
        ImageView iv = new ImageView(ImageCache.getImage(path));
        iv.setFitHeight(h);
        iv.setPreserveRatio(true);
        return iv;
    }

    static Label outlined(String text, int size) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: " + size + "px;"
                + "-fx-effect: dropshadow(three-pass-box, black, 1, 1.0, 0, 0);");
        return label;
    }

    static final String PANEL = "-fx-background-color: rgba(42, 51, 58.6, 0.95); -fx-background-radius: 5%;"
            + "-fx-border-color: gray; -fx-border-width: 1px; -fx-border-radius: 5%;";
}
