package fr.cordonnier.tcg.utils;

import java.util.LinkedList;
import java.util.Queue;
import java.util.function.Consumer;

/** File d'animations : chaque action appelle son Runnable quand elle a fini. */
public class ActionManager {
    private final Queue<Consumer<Runnable>> fileDAttente = new LinkedList<>();

    public void ajouterAction(Consumer<Runnable> action) { fileDAttente.add(action); }

    public void jouerProchaineAction(Runnable onAllFinished) {
        if (fileDAttente.isEmpty()) {
            if (onAllFinished != null) onAllFinished.run();
            return;
        }
        fileDAttente.poll().accept(() -> jouerProchaineAction(onAllFinished));
    }
}
