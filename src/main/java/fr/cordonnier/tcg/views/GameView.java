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
import fr.cordonnier.tcg.modelsBis.game_events.*;
import fr.cordonnier.tcg.utils.Announcer;
import fr.cordonnier.tcg.utils.ParticleSystem;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.util.Duration;

/** La fenêtre de jeu : fond, grille 5 x 4, particules et brouillard, comme à l'origine. */
public class GameView extends StackPane {
    public static final int BOTTOM_HAND = 3;

    public final GridPane grid = new GridPane();
    public final Region fog = new Region();
    public final Pane effects = new Pane();
    public final SandglassView sandglass = new SandglassView();
    private final Pane particleLayer = new Pane();
    private final ParticleSystem particles;
    private final DeckPileView topPile = new DeckPileView(true);
    private final DeckPileView bottomPile = new DeckPileView(false);
    private final Map<Integer, List<CharacterView>> characters = new HashMap<>();
    private final Map<Integer, List<SummonView>> summons = new HashMap<>();
    private final Rectangle2D screen = javafx.stage.Screen.getPrimary().getBounds();
    private final int localSeat;

    public GameView(int localSeat) {
        this.localSeat = localSeat;
        Image background = ImageCache.getImage("/images/backgrounds/monstadt_background_tcg.png");
        ImageView bg = new ImageView(background);
        bg.setPreserveRatio(true);
        particleLayer.setMouseTransparent(true);
        particles = new ParticleSystem(particleLayer, screen.getWidth(), screen.getHeight());
        effects.setMouseTransparent(true);
        fog.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        fog.setStyle("-fx-background-color: rgba(0,0,0,0.5)");
        fog.setVisible(false);
        fog.setMouseTransparent(false);
        getChildren().addAll(bg, grid, particleLayer, fog, effects);
        buildGrid();
        widthProperty().addListener((o, a, b) -> updateBackground(bg, background));
        heightProperty().addListener((o, a, b) -> updateBackground(bg, background));
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);
    }

    private void buildGrid() {
        grid.setAlignment(Pos.CENTER);
        for (int percent : new int[]{20, 30, 30, 20}) {
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(percent);
            grid.getRowConstraints().add(row);
        }
        for (int i = 0; i < 5; i++) grid.getColumnConstraints().add(new ColumnConstraints());
        grid.setGridLinesVisible(true);
        grid.minWidthProperty().bind(widthProperty());
        grid.maxWidthProperty().bind(widthProperty());
        grid.minHeightProperty().bind(heightProperty());
        grid.maxHeightProperty().bind(heightProperty());
        heightProperty().addListener((o, a, b) -> resizeColumns(b.doubleValue()));
        grid.add(topPile, 0, 1);
        grid.add(bottomPile, 0, 2);
        grid.add(sandglass, 0, 1, 1, 2);
    }

    private void resizeColumns(double h) {
        double[] pref = {0.15, 0.2, 0.3, 0.2, 0.15};
        double[] max = {-1, 0.30, 0.60, 0.30, -1};
        for (int i = 0; i < 5; i++) {
            ColumnConstraints col = grid.getColumnConstraints().get(i);
            col.setPrefWidth(screen.getWidth() * pref[i]);
            if (max[i] > 0) col.setMaxWidth(h * max[i]);
        }
    }

    private void updateBackground(ImageView bg, Image image) {
        if (image == null) return;
        double scale = Math.max(Math.max(getWidth() / image.getWidth(), getHeight() / image.getHeight()), 0.8);
        bg.setFitWidth(image.getWidth() * scale);
        bg.setFitHeight(image.getHeight() * scale);
    }

    private static boolean in(Node n, int col, int row) {
        Integer c = GridPane.getColumnIndex(n), r = GridPane.getRowIndex(n);
        return (c == null ? 0 : c) == col && (r == null ? 0 : r) == row;
    }

    public void clearCell(int col, int row) { grid.getChildren().removeIf(n -> in(n, col, row)); }

    public void setCell(Node node, int col, int row) {
        clearCell(col, row);
        if (node != null) grid.add(node, col, row);
    }

    public void addToCell(Node node, int col, int row) { grid.add(node, col, row); }

    /** Masque le plateau pendant le choix des dés. */
    public void hideBoard() {
        int[][] cells = {{1, 1}, {1, 2}, {2, 0}, {2, 3}, {3, 0}, {3, 3}, {3, 1}, {3, 2}, {4, 1}, {4, 2}};
        for (Node n : grid.getChildren())
            for (int[] c : cells) if (in(n, c[0], c[1])) n.setVisible(false);
    }

    public void register(int seat, List<CharacterView> views, List<SummonView> summonViews) {
        characters.put(seat, views);
        summons.put(seat, summonViews);
    }

    public CharacterView character(int seat, int index) { return characters.get(seat).get(index); }
    public DeckPileView bottomPile() { return bottomPile; }
    private boolean isTop(int seat) { return seat != localSeat; }
    public Point2D center(Node n) { return CharacterAnimations.center(n); }

    private void announce(Announcer kind, int round, Boolean top, Runnable done) {
        int seconds = Announcer.getAnnouncer(kind, this, round, top);
        CharacterAnimations.after(seconds * 1000, done);
    }

    /** Joue un évènement puis appelle done. */
    public void play(GameEvent event, Runnable done) {
        switch (event) {
            case SkillUsed s -> attack(s, done);
            case Damaged d -> damage(d, done);
            case Announced a -> announced(a, done);
            case ChoiceRequired c -> announce(Announcer.CHOOSING_CHARAC_IF_DEAD, 0, isTop(c.player()), done);
            case CardPlayed c -> playedCard(c.card(), done);
            case CardsDrawn d -> CardAnimations.draw(effects, center(isTop(d.player()) ? topPile : bottomPile),
                    isTop(d.player()), d.cards(), d.count(), done);
            case CardsReturned r -> CardAnimations.discard(effects, center(isTop(r.player()) ? topPile : bottomPile),
                    isTop(r.player()), r.cards(), done);
            case SummonActed s -> summonAttack(s, done);
            case GameOver g -> endScreen(done);
        }
    }

    private void attack(SkillUsed s, Runnable done) {
        CharacterView from = character(s.player(), s.attacker());
        CharacterView to = character(s.targetPlayer(), s.target());
        var color = DamageColors.of(s.type());
        Runnable impact = () -> {
            Point2D p = center(to);
            particles.eteincel(p.getX(), p.getY(), color, 100, 10, 5);
            done.run();
        };
        if (s.skillId().equals("ganyu_atk_2")) CharacterAnimations.frostflake(particles, from, to, color, impact);
        else CharacterAnimations.attack(from, to, isTop(s.player()), impact);
    }

    private void damage(Damaged d, Runnable done) {
        CharacterView target = character(d.player(), d.fighter());
        DamageView popup = new DamageView(d.amount(), DamageColors.of(d.type()));
        popup.setManaged(false);
        Pane holder = new Pane(popup);
        holder.setMouseTransparent(true);
        getChildren().add(holder);
        popup.autosize();
        popup.centerOn(sceneToLocal(center(target)));
        popup.play(() -> getChildren().remove(holder));
        target.updateHealth(d.hpAfter());
        CharacterAnimations.hit(target, done);
    }

    private void announced(Announced a, Runnable done) {
        Boolean top = a.player() < 0 ? null : isTop(a.player());
        if (a.kind() == Announcement.TURN) {
            RotateTransition turn = new RotateTransition(Duration.seconds(0.5), sandglass.arrow());
            turn.setByAngle(180);
            turn.play();
        }
        announce(Announcer.valueOf(a.kind().name()), a.round(), top, done);
    }

    private void playedCard(CardInfo card, Runnable done) {
        PlayedCardView view = new PlayedCardView(card);
        getChildren().add(view);
        view.play(() -> {
            getChildren().remove(view);
            done.run();
        });
    }

    private void summonAttack(SummonActed s, Runnable done) {
        List<SummonView> mine = summons.get(s.player());
        CharacterView to = character(1 - s.player(), s.target());
        Point2D end = center(to);
        Point2D start = s.index() >= 0 && s.index() < mine.size() ? center(mine.get(s.index())) : end;
        if (s.summon() == SummonInfo.DENDRO_CORE)
            particles.explosion(start.getX(), start.getY(), javafx.scene.paint.Color.LIGHTGREEN, 100, 20);
        else particles.shot(start.getX(), start.getY(), end.getX(), end.getY(), DamageColors.of(s.summon().type), 20);
        CharacterAnimations.after(1000, done);
    }

    private void endScreen(Runnable done) {
        Label end = new Label("FIN");
        end.setAlignment(Pos.CENTER);
        end.setStyle("-fx-text-fill: Red; -fx-font-weight: bold; -fx-font-size: 500px;");
        grid.add(end, 0, 0, 5, 4);
        CharacterAnimations.after(2000, done);
    }

    /** Tirage à pile ou face d'ouverture. */
    public void flipCoin(boolean iStart, Runnable done) {
        CoinView coin = new CoinView();
        fog.setVisible(true);
        getChildren().add(coin);
        int turns = 2 + new Random().nextInt(6);
        RotateTransition rotate = new RotateTransition(Duration.millis(300), coin);
        rotate.setByAngle(180);
        rotate.setCycleCount(turns);
        rotate.setOnFinished(e -> coinResult(coin, iStart, turns, done));
        rotate.play();
    }

    private void coinResult(CoinView coin, boolean iStart, int turns, Runnable done) {
        Label title = new Label(iStart ? "You start first" : "Opponent starts");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 50; -fx-font-weight: bold;");
        getChildren().add(title);
        StackPane.setAlignment(title, Pos.TOP_CENTER);
        StackPane.setMargin(title, new Insets(150, 0, 0, 0));
        coin.reveal(iStart ? 0 : 1);
        CharacterAnimations.after(300 * turns, () -> {
            getChildren().removeAll(coin, title);
            done.run();
        });
    }

    /** Fait arriver les cartes de la main de départ. */
    public void deal(StartingHandView hand, List<CardView> cards, Runnable done) {
        int[] arrived = {0};
        Runnable one = () -> {
            if (++arrived[0] == cards.size()) done.run();
        };
        for (int i = 0; i < cards.size(); i++)
            CardAnimations.deal(hand.cardLayer, center(bottomPile), cards.get(i), i, one);
    }

    /** Pioche après le mulligan. */
    public void drawCards(List<CardInfo> cards, Runnable done) {
        if (cards.isEmpty()) done.run();
        else CardAnimations.draw(effects, center(bottomPile), false, cards, cards.size(), done);
    }
}
