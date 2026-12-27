package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.GameController;
import fr.cordonnier.tcg.modelsBis.game_events.GameEvent;
import javafx.scene.layout.StackPane;

import java.util.List;

public class GameView extends StackPane {
    private GameController gc;

    public GameView(GameController gc) {
        this.gc = gc;
    }

    public void play(GameEvent e, Runnable done){

    }
}
