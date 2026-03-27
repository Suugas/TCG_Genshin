package fr.cordonnier.tcg.utils;

import java.util.LinkedList;
import java.util.Queue;

public class ActionManager {
    private Queue<GameAction> fileDAttente = new LinkedList<>();

    // Ajouter une action à la fin de la file
    public void ajouterAction(GameAction action) {
        fileDAttente.add(action);
    }

    // Lancer la file, et exécuter onAllFinished quand la boîte est vide
    public void jouerProchaineAction(Runnable onAllFinished) {
        if (fileDAttente.isEmpty()) {
            if (onAllFinished != null) onAllFinished.run();
            return;
        }

        // On sort la première action de la file
        GameAction action = fileDAttente.poll();

        // On l'exécute, et on lui dit "Quand tu as fini, rappelle cette méthode pour la suivante"
        action.executer(() -> {
            jouerProchaineAction(onAllFinished);
        });
    }
}