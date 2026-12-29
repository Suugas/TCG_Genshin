package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.cards.Card;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import fr.cordonnier.tcg.utils.*;

public class CardDescriptionView extends StackPane {
    public CardDescriptionView(Card card) {

        Text nom = new Text(card.getName());
        nom.setWrappingWidth(210);
        nom.setStyle("-fx-fill: lightgray; " +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;");

        Text text = new Text(card.description);
        text.setStyle("-fx-fill: white; -fx-font-size: 18px;" +
                "-fx-font-weight: bold");
        text.setWrappingWidth(210);

        VBox textDescription = new VBox(5, nom, text);
        textDescription.setPadding(new Insets(5, 5, 5, 10));

        ScrollPane scroll = new ScrollPane(textDescription);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);  // ✅ pas de scroll horizontal
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefWidth(250);
        scroll.setMaxHeight(250);
        scroll.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;"
        );

        Region background = new Region();
        background.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE); // ✅ remplit le StackPane
        background.setStyle(
                "-fx-background-color: rgba(42, 51, 58.6, 0.95);" +
                        "-fx-background-radius: 5%;" +
                        "-fx-border-color: gray;" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 5%;"
        );

        StackPane res = this;
        getChildren().addAll(background, scroll);
        res.setPrefWidth(270);  // ✅ taille pilotée par le StackPane
        res.setMaxHeight(300);

    }
}
