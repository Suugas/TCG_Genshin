package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.UseSkill;
import fr.cordonnier.tcg.modelsBis.state.Skill;

public class SkillController implements Runnable {
    private final GameController game;
    private final Skill skill;

    public SkillController(GameController game, Skill skill) {
        this.game = game;
        this.skill = skill;
    }

    @Override
    public void run() {
        if (!game.canAct() || !game.engine.canUseSkill(game.me, skill)) return;
        game.pay(game.engine.skillCost(game.me, skill), skill.name(),
                () -> game.submit(new UseSkill(game.me.seat, skill.id())));
    }
}
