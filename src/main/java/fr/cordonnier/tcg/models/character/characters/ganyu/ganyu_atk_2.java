package fr.cordonnier.tcg.models.character.characters.ganyu;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.jeu.JeuCoop;
import fr.cordonnier.tcg.utils.ActionManager;
import javafx.animation.*;
import javafx.util.Duration;

import java.util.List;

public class ganyu_atk_2 extends Skill {
    public ganyu_atk_2(){
        super(
                "ganyu_atk_2",
                "Frostflake Arrow",
                "Deals 2 Cryo DMG, deals 2 Piercing DMG to all opposing characters on standby.",
                List.of(new Cost(Element.CRYO, 5)),
                DgtType.CRYO,
                2,
                0,
                true
        );
    }

    @Override
    public void animation(int dmg, DgtType typeEffectif, Character c, Player p, Jeu jeu, Runnable actionFin, Runnable apresAttaque) {
        Character playingCharacter = p.getFront();
        final double[] posEnd = c.getPos();
        double dX = posEnd[0] - playingCharacter.getPos()[0];
        double dY = posEnd[1] - playingCharacter.getPos()[1];

        playingCharacter.affichageInGame.setViewOrder(-1);
        playingCharacter.affichageInGame.getParent().setViewOrder(-1);
        PauseTransition pause = new PauseTransition(Duration.millis(500));

        ScaleTransition scale1 = new ScaleTransition(Duration.millis(500), playingCharacter.affichageInGame);
        TranslateTransition translate1 = new TranslateTransition(Duration.millis(500), playingCharacter.affichageInGame);
        RotateTransition rotate1 = new RotateTransition(Duration.millis(300), playingCharacter.affichageInGame);
        ParallelTransition parallel1 = new ParallelTransition(scale1, rotate1, translate1, pause);

        ScaleTransition scale2 = new ScaleTransition(Duration.millis(200), playingCharacter.affichageInGame);
        TranslateTransition translate2 = new TranslateTransition(Duration.millis(200), playingCharacter.affichageInGame);
        ParallelTransition parallel2 = new ParallelTransition(scale2, translate2);

        RotateTransition rotate3 = new RotateTransition(Duration.millis(100), playingCharacter.affichageInGame);
        TranslateTransition translate3 = new TranslateTransition(Duration.millis(100), playingCharacter.affichageInGame);
        ParallelTransition parallel3 = new ParallelTransition(translate3, rotate3);

        scale1.setToX(1.5);
        scale1.setToY(1.5);

        if (jeu.plt.isPlayer1(p)) {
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
        if (jeu.plt.isPlayer1(p)) {
            translate2.setToY(-dY * (5 / 4));
            translate2.setToX(-dX * (5 / 4));
        } else {
            translate2.setToY(dY * (5 / 4));
            translate2.setToX(dX * (5 / 4));
        }

        translate3.setToX(0);
        translate3.setToY(-15);
        rotate3.setByAngle(0);

        ActionManager animation = new ActionManager();
        animation.ajouterAction(fin -> {
            jeu.particleSystem.implosion(playingCharacter.getPos()[0], playingCharacter.getPos()[1], DgtType.getColor(dgtType), 200, 500);
            PauseTransition pauseTir = new PauseTransition(Duration.millis(700));
            pauseTir.setOnFinished(new fr.cordonnier.tcg.controller.ganyu_atk_2FinishedController(fin));
            pauseTir.play();
        });
        animation.ajouterAction(fin -> {
            jeu.particleSystem.shot(playingCharacter.getPos()[0], playingCharacter.getPos()[1], c.getPos()[0], c.getPos()[1], DgtType.getColor(dgtType), 5);
            PauseTransition pauseTir = new PauseTransition(Duration.millis(200));
            pauseTir.setOnFinished(new fr.cordonnier.tcg.controller.ganyu_atk_2Finished2Controller(fin));
            pauseTir.play();
        });
        animation.jouerProchaineAction(() -> {
            for (Character charac : jeu.plt.getOtherPlayer(p).getCharac())
                jeu.particleSystem.eteincel(charac.getPos()[0], charac.getPos()[1], DgtType.getColor(dgtType), 100, 5, 6);
            c.pv -= c.calculDmgReceived(dmg, typeEffectif, p, jeu);
            playingCharacter.declencherEffetsApresAction(p, jeu, this.id);
            jeu.plt.updateCharacPlayer(jeu.plt.getOtherPlayer(p), jeu, () -> {
            });
            // :white_check_mark: apresAttaque remplace plt.finTour(app)
            c.subirAttaqueAnimation(jeu, apresAttaque);
            PauseTransition pauseTir = new PauseTransition(Duration.millis(500));
            pauseTir.setOnFinished(new fr.cordonnier.tcg.controller.ganyu_atk_2Finished3Controller(actionFin));
            pauseTir.play();
        });
    }

    public void lancerSkill(Character charac, Player p, Jeu jeu) {
        if (jeu instanceof JeuCoop && p.isPlaying()) ((JeuCoop)jeu).getNetwork().send(CommandCodec.encode(new UseSkill(getId())));
        Character playingCharacter = p.getFront();

        DgtType typeEffectif = this.dgtType;

        int dmg = this.dmg + playingCharacter.calculDmgBuff(typeEffectif, p);

        charac.apply(typeEffectif);
        if (giveUltStack) {
            playingCharacter.stackUlt++;
            System.out.println("[ENERGY] " + playingCharacter.name + " stackUlt = " + playingCharacter.stackUlt);
        }

        jeu.skillSelected = null;
        jeu.plt.grid.applyCss();
        jeu.plt.grid.layout();

        final DgtType typeEffectifFinal = typeEffectif;
        this.animation(dmg, typeEffectifFinal, charac, p, jeu,
                () -> {
                    // ✅ Ganyu atk_2 — Frostflake Arrow : 2 PIERCING sur le banc adverse
                    for (Character c : jeu.plt.getOtherPlayer(p).getCharac()) {
                        if (c != null && c != charac && c.pv > 0) {
                            c.pv -= c.calculDmgReceived(2, DgtType.PIERCING, p, jeu);
                        }
                    }
                    jeu.plt.updateCharac(jeu, () -> {});
                },
                () -> jeu.plt.finTour(jeu)
        );
    }
}
