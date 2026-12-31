package fr.cordonnier.tcg.animations;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.modelsBis.GameEngine;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

public record BuffAnimation(GameEngine engine, Character lanceur, DgtType type) implements Animation {
    @Override
    public void jouer(Runnable impact, Runnable fin) {
        engine.particles().implosion(lanceur.getPos()[0], lanceur.getPos()[1], DgtType.getColor(type), 200, 500);
        PauseTransition pause = new PauseTransition(Duration.millis(500));
        pause.setOnFinished(e -> {
            impact.run();   // l'effet s'applique
            fin.run();
        });
        pause.play();
    }
}