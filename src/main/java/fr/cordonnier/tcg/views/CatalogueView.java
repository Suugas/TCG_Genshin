package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.*;

/** Catalogue de cartes ou de personnages, avec message d'erreur temporaire. */
public class CatalogueView extends StackPane {
    public final FlowPane items = new FlowPane(10, 10);
    public final Button back = new Button("Retour");

    public CatalogueView(boolean withBack, double wrap) {
        items.setPadding(new Insets(15));
        items.setPrefWrapLength(wrap);
        VBox main = new VBox(10, items);
        if (withBack) main.getChildren().add(back);
        ScrollPane scroll = new ScrollPane(main);
        getChildren().add(scroll);
    }

    public void error(String message) {
        Label label = new Label(message);
        label.setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-text-fill: red; -fx-font-size: 16px;"
                + "-fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5;");
        getChildren().add(label);
        CharacterAnimations.after(2000, () -> getChildren().remove(label));
    }
}
