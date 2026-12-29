package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.modelsBis.commands.Command;

/** Reçoit les commandes venant du réseau et les transmet au moteur. */
public class GameController {
    private final GameEngine engine;

    public GameController(GameEngine engine) {
        this.engine = engine;
    }

    public void submit(Command command) {
        if (engine.isLegal(command)) engine.execute(command);
        else System.err.println("Commande refusée : " + command);
    }
}
