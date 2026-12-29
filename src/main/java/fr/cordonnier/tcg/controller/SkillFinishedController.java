package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.animation.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.character.*;
import javafx.event.EventHandler;

public class SkillFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.animation.ParallelTransition parallel3;
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final fr.cordonnier.tcg.models.character.Character c;
    private final fr.cordonnier.tcg.models.DgtType typeEffectif;
    private final int dmg;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.character.Character playingCharacter;
    private final java.lang.Runnable actionFin;
    private final java.lang.Runnable apresAttaque;
    private final fr.cordonnier.tcg.models.character.Skill owner;

    public SkillFinishedController(javafx.animation.ParallelTransition parallel3, fr.cordonnier.tcg.models.jeu.Jeu jeu, fr.cordonnier.tcg.models.character.Character c, fr.cordonnier.tcg.models.DgtType typeEffectif, int dmg, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.character.Character playingCharacter, java.lang.Runnable actionFin, java.lang.Runnable apresAttaque, fr.cordonnier.tcg.models.character.Skill owner) {
        this.parallel3 = parallel3;
        this.jeu = jeu;
        this.c = c;
        this.typeEffectif = typeEffectif;
        this.dmg = dmg;
        this.p = p;
        this.playingCharacter = playingCharacter;
        this.actionFin = actionFin;
        this.apresAttaque = apresAttaque;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent actionEvent) {
            parallel3.play();
            jeu.particleSystem.eteincel(c.getPos()[0], c.getPos()[1], DgtType.getColor(typeEffectif), 100, 10, 5);
            c.pv -= c.calculDmgReceived(dmg, typeEffectif, p, jeu);
            // ✅ Déclenche les hooks personnage + cartes après l'animation
            playingCharacter.declencherEffetsApresAction(p, jeu, owner.id);

            // ✅ subirAttaqueAnimation est le dernier à finir (225ms > parallel3 100ms)
            // Tout se passe dans son callback pour éviter les remplacements de nodes pendant l'animation
            c.subirAttaqueAnimation(jeu, () -> {
                actionFin.run();                                                      // effets personnage (invocations, Ice Lotus, etc.)
                jeu.plt.updateCharacPlayer(jeu.plt.getOtherPlayer(p), jeu, () -> {}); // ✅ HP défenseur mis à jour après animation
                jeu.plt.updateCharacPlayer(p, jeu, () -> {});                         // ✅ stackUlt attaquant mis à jour après animation
                apresAttaque.run();                                                   // → finTour
            });
    }
}
