package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import java.util.List;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopAction5Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.models.Player p;
    private final java.util.List<fr.cordonnier.tcg.models.cards.Card> cardclicked;
    private final javafx.scene.layout.StackPane res;
    private final fr.cordonnier.tcg.views.CoopGameView owner;

    public JeuCoopAction5Controller(fr.cordonnier.tcg.models.Player p, java.util.List<fr.cordonnier.tcg.models.cards.Card> cardclicked, javafx.scene.layout.StackPane res, fr.cordonnier.tcg.views.CoopGameView owner) {
        this.p = p;
        this.cardclicked = cardclicked;
        this.res = res;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            p.getMain().addAll(cardclicked);
            owner.gameWindow.getChildren().remove(res);
            owner.fog.setVisible(false);

            owner.plt.updatePlat(owner.engine);
            owner.plt.updateCharac(owner.engine, () -> {});
    }
}
