package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.CardInfo;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class DescriptionView extends VBox {
    private final Label title = new Label();
    private final Label text = new Label();

    public DescriptionView() {
        super(6);
        title.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        text.setStyle("-fx-text-fill: white;");
        title.setWrapText(true);
        text.setWrapText(true);
        getChildren().addAll(title, text);
        setMaxSize(220, USE_PREF_SIZE);
        setPrefWidth(220);
        setStyle("-fx-background-color: rgba(30,40,55,0.95); -fx-padding: 10; -fx-background-radius: 8;");
        setVisible(false);
        setMouseTransparent(true);
    }

    public void show(CardInfo card) {
        title.setText(card.title);
        text.setText(card.description);
        setVisible(true);
    }
}
