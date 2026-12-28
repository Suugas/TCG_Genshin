package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.GameOverView;

public class GameOverController {
    private final GameController game;

    public GameOverController(GameController game) { this.game = game; }

    public void open() {
        GameOverView view = new GameOverView(game.me.alive());
        view.addButton("Menu principal").setOnAction(e -> game.quit.run());
        game.view.openOverlay(view);
    }
}
