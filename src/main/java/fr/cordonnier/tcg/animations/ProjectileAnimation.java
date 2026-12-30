package fr.cordonnier.tcg.animations;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.modelsBis.GameEngine;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

/** Tir chargé à distance, avec des étincelles sur toute l'équipe adverse. */
public record ProjectileAnimation(GameEngine engine, Player joueur, Character attaquant, Character cible, DgtType type) implements Animation {
    @Override
    public void jouer(Runnable impact, Runnable fin) {
        attaquant.affichageInGame.setViewOrder(-1);
        attaquant.affichageInGame.getParent().setViewOrder(-1);
        engine.particles().implosion(attaquant.getPos()[0], attaquant.getPos()[1], DgtType.getColor(type), 200, 500);
        attendre(700, () -> {
            engine.particles().shot(attaquant.getPos()[0], attaquant.getPos()[1], cible.getPos()[0], cible.getPos()[1], DgtType.getColor(type), 5);
            attendre(200, () -> {
                for (Character c : engine.board().getOtherPlayer(joueur).getCharac())
                    engine.particles().eteincel(c.getPos()[0], c.getPos()[1], DgtType.getColor(type), 100, 5, 6);
                impact.run();
                new RecoilAnimation(cible).jouer(() -> {}, fin);
            });
        });
    }

    private static void attendre(int ms, Runnable suite) {
        PauseTransition pause = new PauseTransition(Duration.millis(ms));
        pause.setOnFinished(e -> suite.run());
        pause.play();
    }
}
