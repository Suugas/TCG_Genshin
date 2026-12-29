package fr.cordonnier.tcg.utils;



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
}
