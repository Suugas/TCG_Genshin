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
import javafx.animation.*;
import javafx.util.Duration;

/** Pioche et défausse, reprises de Player. */
final class CardAnimations {
    private CardAnimations() {}

    private static ImageView flying(Image image, double width, double x, double y) {
        ImageView iv = new ImageView(image);
        iv.setFitWidth(width);
        iv.setPreserveRatio(true);
        iv.setLayoutX(x - 50);
        iv.setLayoutY(y - 70);
        return iv;
    }

    private static Image front(CardInfo card) {
        return ImageCache.getImage("/images/cards/cards/" + (card == null ? "" : card.id + "_Card.jpg"));
    }

    private static Image back() { return ImageCache.getImage("/images/cards/verso_card.png"); }

    static void draw(Pane layer, Point2D pile, boolean top, List<CardInfo> cards, int count, Runnable done) {
        double w = layer.getWidth(), h = layer.getHeight(), spacing = 150;
        for (int i = 0; i < count; i++) {
            int index = i;
            CardInfo card = i < cards.size() ? cards.get(i) : null;
            ImageView fake = flying(back(), 133, pile.getX(), pile.getY());
            layer.getChildren().add(fake);
            double x = w / 2 - (count - 1) * spacing / 2.0 + i * spacing;
            double y = top ? h * 0.5 - 180 : h * 0.5 + 180;
            TranslateTransition fly = move(fake, 300, x - pile.getX(), y - pile.getY());
            ScaleTransition out = scale(fake, 0), in = scale(fake, 1);
            out.setOnFinished(e -> turn(fake, card == null ? back() : front(card), top));
            TranslateTransition away = move(fake, 300, w / 2 - pile.getX(), (top ? 100 : h - 100) - pile.getY());
            SequentialTransition all = new SequentialTransition(new PauseTransition(Duration.millis(i * 100)),
                    fly, out, in, new PauseTransition(Duration.millis(800)), away);
            all.setOnFinished(e -> landed(layer, fake, index == count - 1 ? done : null));
            all.play();
        }
    }

    static void discard(Pane layer, Point2D pile, boolean top, List<CardInfo> cards, Runnable done) {
        double w = layer.getWidth(), h = layer.getHeight(), spacing = 180;
        double startX = w / 2, startY = top ? 100 : h - 100;
        for (int i = 0; i < cards.size(); i++) {
            int index = i;
            ImageView fake = flying(front(cards.get(i)), 165.3, startX, startY);
            if (top) fake.setRotate(180);
            layer.getChildren().add(fake);
            double x = w / 2 - (cards.size() - 1) * spacing / 2.0 + i * spacing;
            double y = top ? h * 0.25 : h * 0.75;
            ScaleTransition out = scale(fake, 0), in = scale(fake, 1);
            out.setOnFinished(e -> fake.setImage(back()));
            SequentialTransition all = new SequentialTransition(new PauseTransition(Duration.millis(i * 100)),
                    move(fake, 250, x - startX, y - startY), new PauseTransition(Duration.millis(400)),
                    out, in, move(fake, 300, pile.getX() - startX, pile.getY() - startY));
            all.setOnFinished(e -> landed(layer, fake, index == cards.size() - 1 ? done : null));
            all.play();
        }
    }

    private static void turn(ImageView card, Image image, boolean top) {
        card.setImage(image);
        if (top) card.setRotate(180);
    }

    private static void landed(Pane layer, Node card, Runnable done) {
        layer.getChildren().remove(card);
        if (done != null) done.run();
    }

    private static TranslateTransition move(Node n, int ms, double x, double y) {
        TranslateTransition t = new TranslateTransition(Duration.millis(ms), n);
        t.setToX(x);
        t.setToY(y);
        return t;
    }

    private static ScaleTransition scale(Node n, double x) {
        ScaleTransition t = new ScaleTransition(Duration.millis(150), n);
        t.setToX(x);
        return t;
    }

    /** Carte de la main de départ : vole depuis la pioche puis se retourne. */
    static void deal(Pane layer, Point2D pile, StackPane target, int index, Runnable done) {
        ImageView ghost = flying(back(), 133, pile.getX(), pile.getY());
        ghost.setManaged(false);
        layer.getChildren().add(ghost);
        CharacterAnimations.after(index * 100 + 50, () -> {
            Bounds b = target.localToScene(target.getBoundsInLocal());
            Image face = front(((CardView) target).getCard());
            TranslateTransition fly = move(ghost, 300, b.getMinX() + b.getWidth() / 2 - 66 - ghost.getLayoutX(), b.getMinY() - ghost.getLayoutY());
            ScaleTransition out = scale(ghost, 0);
            out.setOnFinished(e -> ghost.setImage(face));
            SequentialTransition all = new SequentialTransition(fly, out, scale(ghost, 1));
            all.setOnFinished(e -> reveal(layer, ghost, target, done));
            all.play();
        });
    }

    private static void reveal(Pane layer, Node ghost, Node target, Runnable done) {
        target.setOpacity(1);
        layer.getChildren().remove(ghost);
        done.run();
    }
}
