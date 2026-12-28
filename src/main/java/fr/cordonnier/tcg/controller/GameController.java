package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;
import fr.cordonnier.tcg.modelsBis.GameState.Phase;
import fr.cordonnier.tcg.modelsBis.commands.Command;
import fr.cordonnier.tcg.modelsBis.game_events.GameEvent;
import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.net.Protocol;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.views.*;
import java.util.*;
import java.util.function.Consumer;

/** Fait le lien : clics et réseau -> Command -> moteur -> animations -> mise à jour des vues. */
public class GameController {
    final GameEngine engine;
    final GameView view;
    final PlayerState me;
    final Runnable quit;
    private final Consumer<String> network;
    private final List<Command> inbox = new ArrayList<>();
    private final ActionManager animations = new ActionManager();
    private final BoardController board;
    private boolean busy;
    private String overlayKey = "";
    /** Carte en attente d'une cible. */
    CardInfo targeting;

    public GameController(GameEngine engine, GameView view, Consumer<String> network, Runnable quit) {
        this.engine = engine;
        this.view = view;
        this.network = network;
        this.quit = quit;
        this.me = engine.state().localPlayer();
        this.board = new BoardController(this);
        refresh();
    }

    public GameEngine engine() { return engine; }
    public boolean canAct() { return !busy; }

    /** Commande du joueur local : appliquée puis envoyée à l'adversaire. */
    public boolean submit(Command c) {
        if (busy || !engine.isLegal(c)) return false;
        network.accept(Protocol.encode(c));
        run(c);
        return true;
    }

    /** Commande reçue du réseau : attend son tour si une animation est en cours. */
    public void receive(Command c) {
        inbox.add(c);
        next();
    }

    private void next() {
        if (busy) return;
        for (int i = 0; i < inbox.size(); i++) {
            if (!engine.isLegal(inbox.get(i))) continue;
            run(inbox.remove(i));
            return;
        }
    }

    private void run(Command c) {
        busy = true;
        targeting = null;
        closeOverlay();
        for (GameEvent e : engine.execute(c)) animations.ajouterAction(done -> view.play(e, done));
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

    /** Ouvre la fenêtre imposée par la phase, s'il y en a une. */
    private void syncOverlay() {
        Phase phase = engine.state().phase;
        List<CardInfo> offer = engine.pendingCardChoice();
        String key = phase == Phase.OVER ? "over"
                : offer != null ? "offer" + System.identityHashCode(offer)
                : phase == Phase.MULLIGAN && !me.ready ? "mulligan"
                : phase == Phase.ROLL && !me.ready ? "roll" + engine.state().round : "";
        if (key.equals(overlayKey)) return;
        closeOverlay();
        overlayKey = key;
        if (key.equals("over")) new GameOverController(this).open();
        else if (offer != null) new CardChoiceController(this, offer).open();
        else if (key.equals("mulligan")) new MulliganController(this).open();
        else if (key.startsWith("roll")) new RollController(this).open();
    }

    void closeOverlay() {
        overlayKey = "";
        view.closeOverlay();
    }

    /** Fait choisir les dés puis exécute la suite. */
    void pay(List<Cost> costs, String title, Runnable then) {
        if (Costs.diceCount(costs) == 0) then.run();
        else new DiceSelectionController(this, costs, title, then).open();
    }
}
