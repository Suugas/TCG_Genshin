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

public class SkillController implements EventHandler<MouseEvent> {
    private final GameController game;
    private final Skill skill;

    public SkillController(GameController game, Skill skill) {
        this.game = game;
        this.skill = skill;
    }

    @Override
    public void handle(MouseEvent event) {
        if (!game.canAct() || !game.engine.canUseSkill(game.me, skill)) return;
        List<Cost> cost = game.engine.skillCost(game.me, skill);
        if (!Costs.canPay(game.me.dice, cost)) return;
        new DiceSelectionController(game, cost, new SkillDescriptionView(skill), this::pay).open();
    }

    private void pay(List<Element> dice) {
        game.engine.pay(game.me, dice);
        game.submit(new UseSkill(game.me.seat, skill.id()));
    }
}
