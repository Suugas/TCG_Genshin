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

/** Recopie le modèle dans la grille et branche les contrôleurs. */
class BoardController {
    private final GameController game;
    private final Map<Integer, List<CharacterView>> characters = new HashMap<>();
    private final Map<Integer, List<SummonView>> summons = new HashMap<>();
    /** Halos et menus ouverts, à retirer au prochain clic. */
    private final List<Runnable> cleanups = new ArrayList<>();
    CardView openCard;
    CharacterView openSwitch;

    BoardController(GameController game) {
        this.game = game;
        game.view.sandglass.setOnMouseClicked(new EndRoundController(game));
    }

    private boolean isTop(PlayerState p) { return p != game.me; }

    void reset() {
        cleanups.forEach(Runnable::run);
        cleanups.clear();
        openCard = null;
        openSwitch = null;
        game.view.setCell(null, 1, 3);
    }

    void addTemporary(javafx.scene.layout.Pane parent, javafx.scene.Node node) {
        parent.getChildren().add(node);
        cleanups.add(() -> parent.getChildren().remove(node));
    }

    void addIndicator(javafx.scene.layout.Region indicator, int col, int row) {
        game.view.addToCell(indicator, col, row);
        cleanups.add(() -> game.view.grid.getChildren().remove(indicator));
    }

    CharacterView character(int index) { return characters.get(game.me.seat).get(index); }
    SummonView summon(int index) { return summons.get(game.me.seat).get(index); }

    void refresh() {
        reset();
        for (int seat = 0; seat < 2; seat++) refresh(game.engine.state().player(seat));
        refreshSkills();
        refreshSandglass();
        game.view.setCell(new DicePoolView(game.me.dice), 4, 1);
    }

    private void refresh(PlayerState p) {
        boolean top = isTop(p);
        int row = top ? 1 : 2;
        Phase phase = game.engine.state().phase;
        List<CharacterView> views = new ArrayList<>();
        for (int i = 0; i < p.fighters.size(); i++) {
            Fighter f = p.fighters.get(i);
            CharacterView v = new CharacterView(f);
            if (i == p.active && f.isAlive()) v.setTranslateY(-30);
            if (!top) v.setOnMouseClicked(new CharacterViewController(game, v, i));
            if (!top && phase == Phase.SELECT && p.active < 0)
                v.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(255, 255, 205, 1), 10, 0.8, 0, 0);");
            views.add(v);
        }
        CharacterZoneView zone = new CharacterZoneView(views);
        zone.setOpacity(phase == Phase.MULLIGAN ? 0 : 1);
        if (top) zone.setRotate(180);
        game.view.setCell(zone, 2, row);

        List<SummonView> summonViews = p.summons.stream().map(SummonView::new).toList();
        SummonZoneView summonZone = new SummonZoneView(summonViews);
        SupportZoneView supportZone = new SupportZoneView(p.supports.stream().map(SupportView::new).toList());
        if (top) {
            summonZone.setRotate(180);
            supportZone.setRotate(180);
        }
        game.view.setCell(summonZone, 3, row);
        game.view.setCell(supportZone, 1, row);
        characters.put(p.seat, views);
        summons.put(p.seat, summonViews);
        game.view.register(p.seat, views, summonViews);
        refreshHand(p);
    }

    private void refreshHand(PlayerState p) {
        boolean hidden = game.engine.state().phase == Phase.MULLIGAN;
        if (isTop(p)) {
            OpponentHandView hand = new OpponentHandView(hidden ? 0 : p.handCount);
            hand.setRotate(180);
            game.view.setCell(hand, 2, 0);
            return;
        }
        List<CardView> cards = new ArrayList<>();
        for (CardInfo card : hidden ? List.<CardInfo>of() : p.hand) {
            CardView v = new CardView(card, 133);
            v.setOnMouseClicked(new CardViewController(game, v));
            cards.add(v);
        }
        game.view.setCell(new HandView(cards, game.view.grid.getWidth(),
                () -> game.view.clearCell(3, GameView.BOTTOM_HAND), this::refreshSkills), 2, GameView.BOTTOM_HAND);
    }

    void refreshSkills() {
        game.view.clearCell(3, GameView.BOTTOM_HAND);
        Fighter front = game.me.front();
        if (front == null || !game.engine.isTurnOf(game.me)) return;
        List<SkillView> skills = new ArrayList<>();
        for (Skill s : front.info.skills) {
            SkillView v = new SkillView(s, game.engine.skillCost(game.me, s));
            v.setOnMouseClicked(new SkillController(game, s));
            skills.add(v);
        }
        game.view.setCell(new SkillBarView(skills), 3, GameView.BOTTOM_HAND);
    }

    private void refreshSandglass() {
        GameState state = game.engine.state();
        SandglassView sandglass = game.view.sandglass;
        if (state.phase == Phase.ACTION) {
            Boolean endedTop = state.nextStarter < 0 ? null : state.nextStarter != game.me.seat;
            sandglass.showTurn(state.turn != game.me.seat, endedTop);
        } else {
            sandglass.hideAll();
        }
    }
}
