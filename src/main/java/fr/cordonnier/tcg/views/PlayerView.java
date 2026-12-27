package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.Player;
import javafx.scene.Group;

public class PlayerView extends Group {
    private Player player;

    public PlayerView(Player player) {
        this.player = player;
    }
}
