package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.game_events.*;
import fr.cordonnier.tcg.modelsBis.state.DgtType;
import fr.cordonnier.tcg.utils.ParticleSystem;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import java.util.*;

/** Plateau complet, de taille fixe puis mis à l'échelle de la fenêtre. */
public class GameView extends StackPane {
    private static final double W = 1280, H = 900;

    public final PlayerView mine = new PlayerView(false);
    public final PlayerView theirs = new PlayerView(true);
    public final SkillBarView skills = new SkillBarView();
    public final EndRoundButtonView endRound = new EndRoundButtonView();
    public final DescriptionView description = new DescriptionView();
    private final BannerView banner = new BannerView();
    private final Pane particleLayer = new Pane();
    private final ParticleSystem particles = new ParticleSystem(particleLayer, W, H);
    private final StackPane overlay = new StackPane();
    private final Map<Integer, List<CharacterView>> characters = new HashMap<>();
    private final Map<Integer, PlayerView> seats = new HashMap<>();
    private final int localSeat;

    public GameView(int localSeat) {
        this.localSeat = localSeat;
        seats.put(localSeat, mine);
        seats.put(1 - localSeat, theirs);
        HBox middle = new HBox(30, skills, endRound);
        middle.setAlignment(Pos.CENTER);
        VBox board = new VBox(theirs, middle, mine);
        board.setAlignment(Pos.CENTER);
        StackPane fixed = new StackPane(board, description, particleLayer, banner, overlay);
        fixed.setMinSize(W, H);
        fixed.setMaxSize(W, H);
        StackPane.setAlignment(description, Pos.CENTER_LEFT);
        particleLayer.setMouseTransparent(true);
        overlay.setPickOnBounds(false);
        fixed.scaleXProperty().bind(javafx.beans.binding.Bindings.min(widthProperty().divide(W), heightProperty().divide(H)));
        fixed.scaleYProperty().bind(fixed.scaleXProperty());
        getChildren().add(new Group(fixed));
        setStyle("-fx-background-color: #1d2b3a;");
        var background = fr.cordonnier.tcg.utils.ImageCache.getImage("/images/backgrounds/background.jpg");
        if (background != null) board.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundImage(
                background, null, null, javafx.scene.layout.BackgroundPosition.CENTER,
                new javafx.scene.layout.BackgroundSize(100, 100, true, true, false, true))));
    }

    public void register(int seat, List<CharacterView> views) {
        characters.put(seat, views);
        seats.get(seat).characters.getChildren().setAll(views);
    }

    public PlayerView seat(int seat) { return seats.get(seat); }
    public CharacterView character(int seat, int index) { return characters.get(seat).get(index); }

    public void openOverlay(Node node) { overlay.getChildren().setAll(node); }
    public void closeOverlay() { overlay.getChildren().clear(); }
    public boolean hasOverlay() { return !overlay.getChildren().isEmpty(); }

    private int direction(int seat) { return seat == localSeat ? -1 : 1; }

    /** Joue un évènement puis appelle done. */
    public void play(GameEvent event, Runnable done) {
        switch (event) {
            case SkillUsed s -> {
                shoot(character(s.player(), s.attacker()), character(s.targetPlayer(), s.target()), s.type());
                character(s.player(), s.attacker()).animateAttack(direction(s.player()), done);
            }
            case Damaged d -> character(d.player(), d.fighter()).animateDamage(d.amount(), d.hpAfter(), done);
            case Announced a -> banner.announce(a.text(), done);
            case ChoiceRequired c -> banner.announce(c.player() == localSeat
                    ? "Choisissez un remplaçant" : "L'adversaire choisit un remplaçant", done);
            case GameOver g -> banner.announce("Partie terminée", done);
        }
    }

    private void shoot(Node from, Node to, DgtType type) {
        Point2D a = center(from), b = center(to);
        Color color = switch (type) {
            case PYRO -> Color.ORANGERED;
            case HYDRO -> Color.DODGERBLUE;
            case CRYO -> Color.PALETURQUOISE;
            case ELECTRO -> Color.MEDIUMPURPLE;
            case GEO -> Color.GOLD;
            case ANEMO -> Color.AQUAMARINE;
            case DENDRO -> Color.YELLOWGREEN;
            default -> Color.WHITE;
        };
        particles.shot(a.getX(), a.getY(), b.getX(), b.getY(), color, 20);
    }

    private Point2D center(Node node) {
        Bounds bounds = node.localToScene(node.getBoundsInLocal());
        return particleLayer.sceneToLocal(bounds.getCenterX(), bounds.getCenterY());
    }
}
