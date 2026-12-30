package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DicePool;
import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import java.util.List;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class SwitchMenuViewMouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final fr.cordonnier.tcg.models.character.Character c;
    private final javafx.scene.layout.StackPane layout;
    private final javafx.scene.layout.VBox menu;

    public SwitchMenuViewMouseClickedController(fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.modelsBis.GameEngine engine, fr.cordonnier.tcg.models.character.Character c, javafx.scene.layout.StackPane layout, javafx.scene.layout.VBox menu) {
        this.p = p;
        this.engine = engine;
        this.c = c;
        this.layout = layout;
        this.menu = menu;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent e) {
        engine.switchCharacter(p, c, () -> layout.getChildren().remove(menu));
        e.consume();
    }
}
