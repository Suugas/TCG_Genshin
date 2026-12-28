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
import fr.cordonnier.tcg.utils.SpriteAnimation;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

/** Carte jouée affichée au centre avec son halo. */
public class PlayedCardView extends StackPane {
    private final ImageView glow = Images.width("/images/cards/spawn_card.png", 200);

    public PlayedCardView(CardInfo card) {
        getChildren().addAll(Images.width("/images/cards/cards/" + card.id + "_Card.jpg", 200), glow);
    }

    public void play(Runnable done) {
        PauseTransition pause = new PauseTransition(Duration.millis(1000));
        pause.setOnFinished(e -> done.run());
        if (glow.getImage() == null) {
            pause.play();
            return;
        }
        int w = (int) glow.getImage().getWidth() / 4, h = (int) glow.getImage().getHeight();
        glow.setViewport(new Rectangle2D(0, 0, w, h));
        SpriteAnimation sprite = new SpriteAnimation(glow, Duration.millis(500), 4, 4, 0, 0, w, h);
        sprite.setOnFinished(e -> pause.play());
        sprite.play();
    }
}
