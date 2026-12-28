package fr.cordonnier.tcg.views;

import javafx.animation.PauseTransition;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public class BannerView extends StackPane {
    private final Label text = new Label();

    public BannerView() {
        text.setStyle("-fx-background-color: rgba(0,0,0,0.75); -fx-text-fill: white; -fx-font-size: 34px; -fx-padding: 14 50;");
        getChildren().add(text);
        setMouseTransparent(true);
        setVisible(false);
    }

    public void announce(String message, Runnable done) {
        text.setText(message);
        setVisible(true);
        PauseTransition pause = new PauseTransition(Duration.millis(800));
        pause.setOnFinished(e -> finish(done));
        pause.play();
    }

    private void finish(Runnable done) {
        setVisible(false);
        done.run();
    }
}
