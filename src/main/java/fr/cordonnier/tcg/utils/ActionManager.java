package fr.cordonnier.tcg.utils;

import fr.cordonnier.tcg.modelsBis.game_events.ChoiceRequired;
import fr.cordonnier.tcg.modelsBis.game_events.Damaged;
import fr.cordonnier.tcg.modelsBis.game_events.GameEvent;
import fr.cordonnier.tcg.modelsBis.game_events.SkillUsed;


import java.util.LinkedList;
import java.util.Queue;
import java.util.function.Consumer;

public class ActionManager {
    private Queue<Consumer<Runnable>> fileDAttente = new LinkedList<>();

    // 1. Pour une action avec délai (Animations, projectiles, pauses)
    public void ajouterAction(Consumer<Runnable> action) {
        fileDAttente.add(action);
    }

    // 4. Le lanceur de la machine
    public void jouerProchaineAction(Runnable onAllFinished) {
        if (fileDAttente.isEmpty()) {
            if (onAllFinished != null) onAllFinished.run();
            return;
        }

        Consumer<Runnable> action = fileDAttente.poll();
        action.accept(() -> {
            jouerProchaineAction(onAllFinished);
        });
    }

    private void play(GameEvent e, Runnable done) {
        switch (e) {
            case SkillUsed s      -> board.animateAttack(s, done);
            case Damaged d        -> board.animateDamage(d, done);
            case ChoiceRequired c -> { board.showSelector(c.player()); done.run(); }
        }
    }
}