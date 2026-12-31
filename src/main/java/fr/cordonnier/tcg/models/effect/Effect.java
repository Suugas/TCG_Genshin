package fr.cordonnier.tcg.models.effect;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class Effect {
    private EffectType type;
    protected int value;
    protected int duration;
    private EffectTag tag;
    public int status;
    private String icon;
    protected boolean consumed = false; // ✅ marqueur de suppression

    // ✅ Constructeur nouveau (icon explicite)
    public Effect(EffectType type, int duration, String icon) {
        this.type = type;
        this.duration = duration;
        this.status = 0;
        this.icon = icon;
    }

    // ✅ Constructeur legacy (rétrocompatibilité avec l'ancien code)
    public Effect(EffectType type, int value, int duration, int status, EffectTag tag) {
        this.type = type;
        this.value = value;
        this.duration = duration;
        this.status = status;
        this.tag = tag;
        this.icon = "/images/effect/UI_Gcg_Buff_Common_Buff.png";
    }

    // -------------------------------------------------------
    //                     HOOKS
    // -------------------------------------------------------

    /**
     * Modifie les dégâts infligés par le personnage porteur.
     * Reçoit les dégâts courants (après les autres effets) et retourne les dégâts modifiés.
     */
    public int onDamageDealt(int currentDmg, DgtType dgtType, String skillId, Player p, GameEngine engine, Character owner) {
        return currentDmg;
    }

    /**
     * Modifie le type de dégâts (ex : infusion élémentaire).
     * Appelé avant le calcul des dégâts.
     */
    public DgtType onModifyDgtType(DgtType dgtType, String skillId, Player p, GameEngine engine, Character owner) {
        return dgtType;
    }

    /**
     * Modifie les dégâts reçus par le personnage porteur.
     * Reçoit les dégâts courants et retourne les dégâts après réduction.
     */
    public int onDamageReceived(int currentDmg, DgtType dgtType, Player p, GameEngine engine, Character owner) {
        return currentDmg;
    }

    /**
     * Appelé après que le personnage porteur a utilisé une compétence (atk/skill/ult).
     */
    public void onAfterSkill(String skillId, Player p, GameEngine engine, Character owner) {}

    /**
     * Appelé en fin de tour du joueur porteur.
     */
    public void onEndTurn(Player p, GameEngine engine, Character owner) {}

    /**
     * Appelé en fin de manche (phase de fin).
     */
    public void onEndRound(Player p, GameEngine engine, Character owner) {}

    // -------------------------------------------------------
    //              Gestion du cycle de vie
    // -------------------------------------------------------

    /** Règle la valeur, la durée et la catégorie d'un effet à sa création. */
    public Effect configure(int value, int duration, EffectTag tag) {
        this.value = value;
        this.duration = duration;
        this.tag = tag;
        this.icon = "/images/effect/Icon_Buff.png"; // icône affichée jusqu'ici
        return this;
    }

    public void triggerEffect() { nouveauTour(); }

    public void nouveauTour() {
        if (duration > 0) duration -= 1;
    }

    /** Marque l'effet comme consommé — il sera retiré après le traitement. */
    protected void consume() { this.consumed = true; }

    public boolean isConsumed() { return consumed; }

    public void addValue(int qte){
        value += qte;
    }
    public void subValue(int qte){
        value -= qte;
    }

    // -------------------------------------------------------
    //                   Affichage
    // -------------------------------------------------------



    // -------------------------------------------------------
    //                  Getters / Setters
    // -------------------------------------------------------

    public EffectType getType() { return type; }
    public void setValue(int value) { this.value = value; }
    public int getValue() { return value; }
    public void setDuration(int duration) { this.duration = duration; }
    public int getDuration() { return duration; }
    public EffectTag getTag() { return tag; }
    public String getIcon() { return icon; }
    public void setShield_Crystallize(int val) {
        if (type == EffectType.SHIELD_Crystallize) value = val;
    }
}