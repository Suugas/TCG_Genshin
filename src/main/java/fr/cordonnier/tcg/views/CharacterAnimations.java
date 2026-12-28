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
import fr.cordonnier.tcg.utils.ParticleSystem;
import javafx.animation.*;
import javafx.util.Duration;

/** Animations d'attaque et de recul, reprises de Skill, Ganyu atk 2 et Character. */
final class CharacterAnimations {
    private CharacterAnimations() {}

    static Point2D center(Node n) {
        Bounds b = n.localToScene(n.getBoundsInLocal());
        return new Point2D(b.getMinX() + b.getWidth() / 2, b.getMinY() + b.getHeight() / 2);
    }

    /** Élan, charge puis retour. impact est appelé quand le coup porte. */
    static void attack(Node attacker, Node target, boolean top, Runnable impact) {
        Point2D from = center(attacker), to = center(target);
        double dX = to.getX() - from.getX(), dY = to.getY() - from.getY();
        attacker.setViewOrder(-1);
        attacker.getParent().setViewOrder(-1);
        double sign = top ? 1 : -1;
        ScaleTransition scale1 = new ScaleTransition(Duration.millis(500), attacker);
        TranslateTransition translate1 = new TranslateTransition(Duration.millis(500), attacker);
        RotateTransition rotate1 = new RotateTransition(Duration.millis(300), attacker);
        ParallelTransition wind = new ParallelTransition(scale1, rotate1, translate1, new PauseTransition(Duration.millis(500)));
        ScaleTransition scale2 = new ScaleTransition(Duration.millis(200), attacker);
        TranslateTransition translate2 = new TranslateTransition(Duration.millis(200), attacker);
        ParallelTransition charge = new ParallelTransition(scale2, translate2);
        TranslateTransition translate3 = new TranslateTransition(Duration.millis(100), attacker);
        scale1.setToX(1.5);
        scale1.setToY(1.5);
        translate1.setToY(sign * dY / 4);
        translate1.setToX(sign * dX / 4);
        rotate1.setByAngle(Math.toDegrees(Math.atan2(dY, dX)) - 90 * sign);
        scale2.setToY(1);
        scale2.setToX(1);
        translate2.setToY(-sign * dY * (5.0 / 4));
        translate2.setToX(-sign * dX * (5.0 / 4));
        translate3.setToX(0);
        translate3.setToY(-15);
        wind.setOnFinished(e -> charge.play());
        charge.setOnFinished(e -> land(translate3, impact));
        wind.play();
    }

    private static void land(TranslateTransition back, Runnable impact) {
        back.play();
        impact.run();
    }

    /** Frostflake Arrow : implosion puis flèche de particules. */
    static void frostflake(ParticleSystem particles, Node attacker, Node target, javafx.scene.paint.Color color, Runnable impact) {
        Point2D from = center(attacker), to = center(target);
        particles.implosion(from.getX(), from.getY(), color, 200, 500);
        after(700, () -> {
            particles.shot(from.getX(), from.getY(), to.getX(), to.getY(), color, 5);
            after(200, impact);
        });
    }

    static void after(int millis, Runnable then) {
        PauseTransition pause = new PauseTransition(Duration.millis(millis));
        pause.setOnFinished(e -> then.run());
        pause.play();
    }

    /** Secousse de la cible. */
    static void hit(Node n, Runnable done) {
        Timeline animation = new Timeline(
                frame(n, 0, 0, 1.0), frame(n, 50, 40, 1.0), frame(n, 100, 40, 1.2), frame(n, 225, n.getTranslateY(), 1.0));
        animation.setOnFinished(e -> done.run());
        animation.play();
    }

    private static KeyFrame frame(Node n, int ms, double y, double scale) {
        return new KeyFrame(Duration.millis(ms),
                new KeyValue(n.translateYProperty(), y, Interpolator.EASE_BOTH),
                new KeyValue(n.scaleXProperty(), scale, Interpolator.EASE_OUT),
                new KeyValue(n.scaleYProperty(), scale, Interpolator.EASE_OUT));
    }
}
