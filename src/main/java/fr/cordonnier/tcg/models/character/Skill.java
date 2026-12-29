package fr.cordonnier.tcg.models.character;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.jeu.JeuCoop;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

//@JsonIgnoreProperties(ignoreUnknown = true)
public class Skill {
    public String id;
    public String name;
    public String description;
    public List<Cost> costs;
    public DgtType dgtType;
    public int dmg, heal;
    public boolean giveUltStack;
    @JsonIgnore
    public VBox skillView;
    @JsonIgnore
    public Node costView;

    public Skill(){
        costs = new ArrayList<>();
    }

    public Skill(String id, String name, String description, List<Cost> cost, DgtType dgtType, int dmg, int heal, boolean giveUltStack)
    {
        this.id = id;
        this.name = name;
        this.description = description;
        this.costs = cost;
        this.dgtType = dgtType;
        this.dmg = dmg;
        this.heal = heal;
    }

    public static Skill copier(Skill skill)
    {
        return new Skill(skill.getId(), skill.getName(), skill.getDescription(), skill.getCost(),  skill.dgtType, skill.dmg, skill.heal,  skill.giveUltStack);
    }





    public void lancerSkill(Character charac, Player p, Jeu jeu)
    {
        if (jeu instanceof JeuCoop && p.isPlaying()) ((JeuCoop)jeu).getNetwork().send(CommandCodec.encode(new UseSkill(getId())));
        Character playingCharacter = p.getFront();

        // ✅ 1. Modification du type de dégâts (infusions)
        DgtType typeEffectif = playingCharacter.modifyDgtType(this.dgtType, this.id, p, jeu);

        // ✅ 2. Calcul des dégâts via les effets (additive + multiplicative)
        int dmg = playingCharacter.applyDamageEffects(this.dmg, typeEffectif, this.id, p, jeu);

        charac.apply(typeEffectif);
        if (giveUltStack) playingCharacter.stackUlt++;

        jeu.skillSelected = null;
        jeu.plt.grid.applyCss();
        jeu.plt.grid.layout();

        final DgtType typeEffectifFinal = typeEffectif;
        this.animation(dmg, typeEffectifFinal, charac, p, jeu,
                () -> {
                    // When the Crane Returned
                    if (p.conditions.getOrDefault(Condition.CRANE_EFFECT, false) && id.contains("skill")) {
                        p.conditions.put(Condition.CRANE_EFFECT, false);
                        Character next = p.getNextCharacter();
                        if (next != null) p.switchFront(next, jeu);
                    }
                },
                () -> jeu.plt.finTour(jeu)
        );
    }

    public void animation(int dmg, DgtType typeEffectif, Character c, Player p, Jeu jeu, Runnable actionFin, Runnable apresAttaque)
    {
        Character playingCharacter = p.getFront();
        final double[] posEnd = c.getPos();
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
            translate2.setToY(-dY * (5.0 / 4));
            translate2.setToX(-dX * (5.0 / 4));
        } else {
            translate2.setToY(dY * (5.0 / 4));
            translate2.setToX(dX * (5.0 / 4));
        }

        translate3.setToX(0);
        translate3.setToY(-15);
        rotate3.setByAngle(0);

        parallel1.setOnFinished(actionEvent -> parallel2.play());

        parallel2.setOnFinished(new fr.cordonnier.tcg.controller.SkillFinishedController(parallel3, jeu, c, typeEffectif, dmg, p, playingCharacter, actionFin, apresAttaque, this));

        // ✅ parallel3 ne déclenche plus rien — actionFin déplacé dans subirAttaqueAnimation
        parallel3.setOnFinished(actionEvent -> {});

        parallel1.play();
    }

    //----------------------------------------------
    //             GETTER / SETTER
    //----------------------------------------------

    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getDescription() {
        return description;
    }
    public List<Cost> getCost() {
        return costs;
    }
    public DgtType getDgtType() {
        return dgtType;
    }
    public int getDmg() {
        return dmg;
    }
    public int getHeal() {
        return heal;
    }

    public void setId(String id) {
        this.id = id;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setCost(List<Cost> cost) {
        this.costs = cost;
    }
    public void setDgtType(DgtType dgtType) {
        this.dgtType = dgtType;
    }
    public void setHeal(int heal) {
        this.heal = heal;
    }
    public void setDmg(int dmg) {
        this.dmg = dmg;
    }
}