package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.utils.ImageCache;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/** Charge une image, ou affiche un texte si elle manque. */
final class Images {
    private Images() {}

    static Node of(String path, double width, String fallback) {
        Image image = ImageCache.getImage(path);
        if (image == null) {
            Label label = new Label(fallback);
            label.setWrapText(true);
            label.setMaxWidth(width);
            label.setMinWidth(Math.min(width, 30));
            label.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-background-color: #4a5568; -fx-padding: 3;");
            return label;
        }
        ImageView view = new ImageView(image);
        view.setFitWidth(width);
        view.setPreserveRatio(true);
        return view;
    }

    static final String OUTLINED = "-fx-text-fill: white; -fx-font-weight: bold; -fx-effect: dropshadow(one-pass-box, black, 3, 1.0, 0, 0);";
}
