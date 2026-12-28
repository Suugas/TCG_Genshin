package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameState.Phase;
import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.views.*;
import javafx.scene.input.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Recopie le modèle dans les vues et branche les contrôleurs. */
class BoardController {
    private final GameController game;

    BoardController(GameController game) {
        this.game = game;
        for (int seat = 0; seat < 2; seat++) game.view.register(seat, createCharacters(seat));
        game.view.endRound.setOnAction(e -> new EndRoundController(game).handle(e));
    }

    private List<CharacterView> createCharacters(int seat) {
        List<CharacterView> views = new ArrayList<>();
        List<Fighter> fighters = game.engine.state().player(seat).fighters;
        for (int i = 0; i < fighters.size(); i++) {
            CharacterView v = new CharacterView(fighters.get(i).id(), fighters.get(i).info.name);
            if (seat == game.me.seat) v.addEventHandler(MouseEvent.MOUSE_CLICKED, new CharacterViewController(game, v, i));
            views.add(v);
        }
        return views;
    }

    void refresh() {
        for (int seat = 0; seat < 2; seat++) refresh(game.engine.state().player(seat));
        refreshSkills();
        game.view.endRound.setDisable(!game.engine.isTurnOf(game.me));
        game.view.description.setVisible(false);
    }

    private void refresh(PlayerState p) {
        PlayerView v = game.view.seat(p.seat);
        boolean mine = p == game.me;
        String turn = game.engine.isTurnOf(p) ? " ◀ à jouer" : p.endedRound ? " (a fini)" : "";
        v.name.setText((mine ? "Vous" : "Adversaire") + turn);
        v.pile.update(p.deckCount);
        v.dice.update(p.dice);
        for (int i = 0; i < p.fighters.size(); i++) {
            CharacterView c = game.view.character(p.seat, i);
            c.hideAction();
            c.update(p.fighters.get(i));
            c.setFront(i == p.active, mine ? -1 : 1);
            c.highlight(mine && canTarget(i));
        }
        v.summons.update(summonViews(p));
        v.supports.update(p.supports.stream().map(SupportView::new).toList());
        if (mine) refreshHand(v);
        else v.hand.getChildren().setAll(java.util.stream.IntStream.range(0, p.handCount)
                .mapToObj(i -> new CardBackView(60)).toList());
    }

    private boolean canTarget(int index) {
        return game.targeting != null && game.targeting.target == CardInfo.Target.CHARACTER
                && game.engine.canPlay(game.me, game.targeting, index);
    }

    private List<SummonView> summonViews(PlayerState p) {
        List<SummonView> views = new ArrayList<>();
        for (int i = 0; i < p.summons.size(); i++) {
            SummonView v = new SummonView(p.summons.get(i));
            if (p == game.me) v.addEventHandler(MouseEvent.MOUSE_CLICKED, new SummonViewController(game, i));
            views.add(v);
        }
        return views;
    }

    private void refreshHand(PlayerView v) {
        v.hand.getChildren().clear();
        for (CardInfo card : game.me.hand) {
            var cost = game.me.front() == null ? card.cost : game.engine.cardCost(game.me, card);
            CardView c = new CardView(card, 90, cost);
            c.addEventHandler(MouseEvent.MOUSE_CLICKED, new CardViewController(game, c));
            v.hand.getChildren().add(c);
        }
    }

    private void refreshSkills() {
        game.view.skills.getChildren().clear();
        Fighter front = game.me.front();
        if (front == null || game.engine.state().phase != Phase.ACTION) return;
        for (Skill s : front.info.skills) {
            List<Cost> cost = game.engine.skillCost(game.me, s);
            boolean enabled = game.engine.canUseSkill(game.me, s) && Costs.canPay(game.me.dice, cost);
            SkillController controller = new SkillController(game, s);
            game.view.skills.getChildren().add(new SkillView(s, cost, controller, enabled));
        }
    }
}
