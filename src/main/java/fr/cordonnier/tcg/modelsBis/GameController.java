package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.modelsBis.commands.Command;
import fr.cordonnier.tcg.modelsBis.game_events.GameEvent;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.views.GameView;

import java.util.ArrayDeque;
import java.util.Deque;

public class GameController{
    private final Deque<Command> inbox;
    private boolean busy;
    private GameEngine engine;
    private final ActionManager animations;
    private GameView gameView;

    public GameController(Player p1, Player p2) {
        this.inbox = new ArrayDeque<>();
        this.engine = new GameEngine(p1, p2);
        this.animations = new ActionManager();
    }

    public void submit(Command c) {   // clics ET réseau passent ici
        inbox.add(c);
        next();
    }

    private void next() {
        if (busy || inbox.isEmpty()) return;
        Command c = inbox.poll();
        if (!engine.isLegal(c)) { next(); return; }
        busy = true;
        for (GameEvent e : engine.execute(c))
            animations.ajouterAction(done -> gameView.play(e, done));
        animations.jouerProchaineAction(() -> { busy = false; next(); });
    }
}
