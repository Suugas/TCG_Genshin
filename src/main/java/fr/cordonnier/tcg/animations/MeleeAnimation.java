package fr.cordonnier.tcg.animations;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.modelsBis.GameEngine;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;

/** L'attaquant fonce sur sa cible (animation par défaut). */
public record MeleeAnimation(GameEngine engine, Player joueur, Character attaquant, Character cible, DgtType type) implements Animation {
    @Override
    public void jouer(Runnable impact, Runnable fin) {
        Character playingCharacter = attaquant;
        final double[] posEnd = cible.getPos();
        double dX = posEnd[0] - playingCharacter.getPos()[0];
        double dY = posEnd[1] - playingCharacter.getPos()[1];

        playingCharacter.affichageInGame.setViewOrder(-1);
        playingCharacter.affichageInGame.getParent().setViewOrder(-1);
        PauseTransition pause = new PauseTransition(Duration.millis(500));

        ScaleTransition scale1     = new ScaleTransition(Duration.millis(500), playingCharacter.affichageInGame);
        TranslateTransition translate1 = new TranslateTransition(Duration.millis(500), playingCharacter.affichageInGame);
        RotateTransition rotate1   = new RotateTransition(Duration.millis(300), playingCharacter.affichageInGame);
        ParallelTransition parallel1 = new ParallelTransition(scale1, rotate1, translate1, pause);

        ScaleTransition scale2     = new ScaleTransition(Duration.millis(200), playingCharacter.affichageInGame);
        TranslateTransition translate2 = new TranslateTransition(Duration.millis(200), playingCharacter.affichageInGame);
        ParallelTransition parallel2 = new ParallelTransition(scale2, translate2);

        RotateTransition rotate3   = new RotateTransition(Duration.millis(100), playingCharacter.affichageInGame);
        TranslateTransition translate3 = new TranslateTransition(Duration.millis(100), playingCharacter.affichageInGame);
        ParallelTransition parallel3 = new ParallelTransition(translate3, rotate3);

        scale1.setToX(1.5);
        scale1.setToY(1.5);

        if (engine.board().isPlayer1(joueur)) {
            translate1.setToY(dY / 4);
            translate1.setToX(dX / 4);
            rotate1.setByAngle(Math.toDegrees(Math.atan2(dY, dX)) - 90);
        } else {
            translate1.setToY(-dY / 4);
            translate1.setToX(-dX / 4);
            rotate1.setByAngle(Math.toDegrees(Math.atan2(dY, dX)) + 90);
        }

        scale2.setToY(1);
        scale2.setToX(1);
        if (engine.board().isPlayer1(joueur)) {
            translate2.setToY(-dY * (5.0 / 4));
            translate2.setToX(-dX * (5.0 / 4));
        } else {
            translate2.setToY(dY * (5.0 / 4));
            translate2.setToX(dX * (5.0 / 4));
        }

        translate3.setToX(0);
        translate3.setToY(-15);
        rotate3.setByAngle(0);

        parallel1.setOnFinished(e -> parallel2.play());
        parallel2.setOnFinished(e -> {
            parallel3.play();
            engine.particles().eteincel(cible.getPos()[0], cible.getPos()[1], DgtType.getColor(type), 100, 10, 5);
            impact.run();
            new RecoilAnimation(cible).jouer(() -> {}, fin);
        });
        parallel1.play();
    }
}
