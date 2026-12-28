package fr.cordonnier.tcg.controller;

import javafx.animation.PauseTransition;
import javafx.util.Duration;

/** Laisse une seconde à l'écran courant avant de continuer. */
final class Delay {
    private Delay() {}

    static void later(Runnable then) {
        PauseTransition pause = new PauseTransition(Duration.millis(1000));
        pause.setOnFinished(e -> then.run());
        pause.play();
    }
}
