package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.character.Character;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.layout.*;
import javafx.event.EventHandler;

public class PlateauCoopMouseClicked3Controller implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.cards.EquipementCard c;
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final fr.cordonnier.tcg.models.character.Character charac;
    private final fr.cordonnier.tcg.views.CoopBoardView owner;

    public PlateauCoopMouseClicked3Controller(fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.cards.EquipementCard c, fr.cordonnier.tcg.modelsBis.GameEngine engine, fr.cordonnier.tcg.models.character.Character charac, fr.cordonnier.tcg.views.CoopBoardView owner) {
        this.p = p;
        this.c = c;
        this.engine = engine;
        this.charac = charac;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
                    // TRÃˆS IMPORTANT : On arrÃªte l'animation pour libÃ©rer la mÃ©moire
                    owner.removeIndicEquipement(p);
                    System.out.println("Zone d'invocation cliquÃ©e : On joue " + c.getName());
                    engine.playCard(p, c, null, charac);
                    event.consume();
    }
}
