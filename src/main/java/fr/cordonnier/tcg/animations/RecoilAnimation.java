package fr.cordonnier.tcg.animations;

import fr.cordonnier.tcg.models.character.Character;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.util.Duration;

/** Recul du personnage qui subit un coup. */
public record RecoilAnimation(Character cible) implements Animation {
    @Override
    public void jouer(Runnable impact, Runnable fin) {
        impact.run();
        Node node = cible.affichageInGame;
        if (node == null) {
            fin.run();
            return;
        }
        Timeline recul = new Timeline(
                image(node, 0, 0, 1.0, Interpolator.LINEAR, Interpolator.LINEAR),
                image(node, 50, 40, 1.0, Interpolator.EASE_OUT, Interpolator.LINEAR),
                image(node, 100, 40, 1.2, Interpolator.LINEAR, Interpolator.EASE_OUT),
                image(node, 225, 0, 1.0, Interpolator.EASE_BOTH, Interpolator.EASE_BOTH));
        recul.setOnFinished(e -> fin.run());
        recul.play();
    }

    private static KeyFrame image(Node node, int ms, double y, double echelle, Interpolator iy, Interpolator ie) {
        return new KeyFrame(Duration.millis(ms),
                new KeyValue(node.translateYProperty(), y, iy),
                new KeyValue(node.scaleXProperty(), echelle, ie),
                new KeyValue(node.scaleYProperty(), echelle, ie));
    }
}
