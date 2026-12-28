package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;
import fr.cordonnier.tcg.modelsBis.GameState;
import fr.cordonnier.tcg.modelsBis.GameState.Phase;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.modelsBis.game_events.*;
import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.views.*;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import java.util.*;
import fr.cordonnier.tcg.net.Protocol;
import fr.cordonnier.tcg.utils.ActionManager;
import java.util.function.Consumer;

/** Fait le lien : clics et réseau -> Command -> moteur -> animations -> mise à jour des vues. */
public class GameController {
    final GameEngine engine;
    final GameView view;
    final PlayerState me;
    final Runnable quit;
    final BoardController board;
    private final Consumer<String> network;
    private final List<Command> inbox = new ArrayList<>();
    private final ActionManager animations = new ActionManager();
    private boolean busy = true;
    private boolean started;
    private String overlayKey = "";
    private javafx.scene.Node overlay;

    public GameController(GameEngine engine, GameView view, Consumer<String> network, Runnable quit) {
        this.engine = engine;
        this.view = view;
        this.network = network;
        this.quit = quit;
        this.me = engine.state().localPlayer();
        this.board = new BoardController(this);
    }

    /** Pile ou face, puis main de départ. */
    public void start() {
        board.refresh();
        view.flipCoin(me.seat == 0, this::opened);
    }

    private void opened() {
        started = true;
        finished();
    }

    public boolean canAct() { return !busy; }

    /** Bloque les clics et le réseau le temps d'une animation propre à l'écran. */
    void hold(boolean value) {
        busy = value;
        if (!value) next();
    }

    /** Commande du joueur local : appliquée puis envoyée à l'adversaire. */
    public boolean submit(Command c) {
        if (busy || !engine.isLegal(c)) return false;
        network.accept(Protocol.encode(c));
        run(c);
        return true;
    }

    public void receive(Command c) {
        inbox.add(c);
        next();
    }

    private void next() {
        if (busy || !started) return;
        for (int i = 0; i < inbox.size(); i++) {
            if (!engine.isLegal(inbox.get(i))) continue;
            run(inbox.remove(i));
            return;
        }
    }

    private void run(Command c) {
        busy = true;
        List<GameEvent> events = engine.execute(c);
        if (!overlayKey.equals(wantedOverlay())) closeOverlay();
        for (GameEvent e : events) animations.ajouterAction(done -> view.play(e, done));
        animations.jouerProchaineAction(this::finished);
    }

    private void finished() {
        busy = false;
        refresh();
        next();
    }

    void refresh() {
        board.refresh();
        syncOverlay();
    }

    private String wantedOverlay() {
        Phase phase = engine.state().phase;
        List<CardInfo> offer = engine.pendingCardChoice();
        if (phase == Phase.OVER) return "over";
        if (offer != null) return "offer" + System.identityHashCode(offer);
        if (phase == Phase.MULLIGAN) return "mulligan";
        if (phase == Phase.ROLL) return "roll" + engine.state().round;
        return "";
    }

    /** Ouvre l'écran imposé par la phase, s'il y en a un. */
    private void syncOverlay() {
        String key = wantedOverlay();
        if (key.equals(overlayKey)) return;
        closeOverlay();
        overlayKey = key;
        if (key.equals("over")) quit.run();
        else if (key.equals("mulligan")) new StartingHandController(this).open();
        else if (key.startsWith("roll")) new RollController(this).open();
        else if (key.startsWith("offer")) new CardChoiceController(this, engine.pendingCardChoice()).open();
    }

    void openOverlay(javafx.scene.Node node) {
        overlay = node;
        view.fog.setVisible(true);
        view.getChildren().add(node);
    }

    void closeOverlay() {
        overlayKey = "";
        if (overlay == null) return;
        view.getChildren().remove(overlay);
        overlay = null;
        view.fog.setVisible(false);
    }
}
