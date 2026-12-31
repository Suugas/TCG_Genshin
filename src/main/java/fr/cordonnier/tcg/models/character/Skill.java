package fr.cordonnier.tcg.models.character;

import fr.cordonnier.tcg.animations.Animation;
import fr.cordonnier.tcg.animations.MeleeAnimation;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.modelsBis.GameEngine;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javafx.scene.Node;
import javafx.scene.layout.*;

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
        this.giveUltStack = giveUltStack;
    }

    public static Skill copier(Skill skill)
    {
        return new Skill(skill.getId(), skill.getName(), skill.getDescription(), skill.getCost(),  skill.dgtType, skill.dmg, skill.heal,  skill.giveUltStack);
    }

    public void lancerSkill(Character charac, Player p, GameEngine engine)
    {
        Character attaquant = p.getFront();
        // ✅ 1. Modification du type de dégâts (infusions)
        DgtType typeEffectif = attaquant.modifyDgtType(this.dgtType, this.id, p, engine);
        // ✅ 2. Calcul des dégâts via les effets (additive + multiplicative)
        int degats = attaquant.applyDamageEffects(this.dmg, typeEffectif, this.id, p, engine);
        resoudre(degats, typeEffectif, charac, p, engine, () -> apresImpact(charac, p, engine));
    }

    /** Effets propres à la compétence, appliqués après le coup. */
    protected void apresImpact(Character cible, Player p, GameEngine engine)
    {
        // When the Crane Returned
        if (p.conditions.getOrDefault(Condition.CRANE_EFFECT, false) && id.contains("skill")) {
            p.conditions.put(Condition.CRANE_EFFECT, false);
            Character next = p.getNextCharacter();
            if (next != null) p.switchFront(next, engine);
        }
    }

    /** Animation jouée par la compétence : à redéfinir pour en changer. */
    protected Animation creerAnimation(Character attaquant, Character cible, Player p, GameEngine engine, DgtType type)
    {
        return new MeleeAnimation(engine, p, attaquant, cible, type);
    }

    /** Résout une compétence qui termine le tour. */
    protected void resoudre(int degats, DgtType type, Character cible, Player p, GameEngine engine, Runnable effets)
    {
        resoudre(degats, type, cible, p, engine, effets, engine::endTurn);
    }

    public void resoudre(int degats, DgtType type, Character cible, Player p, GameEngine engine,
                         Runnable effets, Runnable ensuite)
    {
        Character attaquant = p.getFront();
        cible.apply(type);
        majEnergie(attaquant);
        engine.skillSelected = null;
        engine.board().grid.applyCss();
        engine.board().grid.layout();

        creerAnimation(attaquant, cible, p, engine, type).jouer(
                () -> {
                    cible.pv -= cible.calculDmgReceived(degats, type, p, engine);
                    attaquant.declencherEffetsApresAction(p, engine, id);
                },
                () -> {
                    effets.run();
                    engine.board().updateCharacPlayer(engine.board().getOtherPlayer(p), engine, () -> {});
                    engine.board().updateCharacPlayer(p, engine, () -> {});
                    ensuite.run();
                });
    }

    protected void resoudreSansDegats(Player p, GameEngine engine, Animation animation, Runnable effets) {
        Character lanceur = p.getFront();
        majEnergie(lanceur);
        engine.skillSelected = null;

        animation.jouer(
                () -> {
                    effets.run();
                    lanceur.declencherEffetsApresAction(p, engine, id);   // passifs
                },
                () -> {
                    apresImpact(null, p, engine);                         // Grue
                    engine.board().updateCharacPlayer(p, engine, () -> {});
                    engine.endTurn();
                });
    }

    /** Une compétence normale charge le déchaînement, un déchaînement le vide. */
    private void majEnergie(Character attaquant)
    {
        if (giveUltStack) {
            attaquant.stackUlt = Math.min(attaquant.getMaxEnergy(), attaquant.stackUlt + 1);
        } else if (costs.stream().anyMatch(c -> c.getElement() == Element.ENERGY)) {
            attaquant.stackUlt = 0;
        }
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