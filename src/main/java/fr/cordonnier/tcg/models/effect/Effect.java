package fr.cordonnier.tcg.models.effect;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class Effect {
    private EffectType type;
    private int value;
    private int duration;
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
        this.icon = "/images/effect/Icon_Buff.png";
    }

    // -------------------------------------------------------
    //                     HOOKS
    // -------------------------------------------------------

    /**
     * Modifie les dégâts infligés par le personnage porteur.
     * Reçoit les dégâts courants (après les autres effets) et retourne les dégâts modifiés.
     */
    public int onDamageDealt(int currentDmg, DgtType dgtType, String skillId, Player p, Jeu jeu, Character owner) {
        return currentDmg;
    }

    /**
     * Modifie le type de dégâts (ex : infusion élémentaire).
     * Appelé avant le calcul des dégâts.
     */
    public DgtType onModifyDgtType(DgtType dgtType, String skillId, Player p, Jeu jeu, Character owner) {
        return dgtType;
    }

    /**
     * Modifie les dégâts reçus par le personnage porteur.
     * Reçoit les dégâts courants et retourne les dégâts après réduction.
     */
    public int onDamageReceived(int currentDmg, DgtType dgtType, Player p, Jeu jeu, Character owner) {
        return currentDmg;
    }

    /**
     * Appelé après que le personnage porteur a utilisé une compétence (atk/skill/ult).
     */
    public void onAfterSkill(String skillId, Player p, Jeu jeu, Character owner) {}

    /**
     * Appelé en fin de tour du joueur porteur.
     */
    public void onEndTurn(Player p, Jeu jeu, Character owner) {}

    /**
     * Appelé en fin de manche (phase de fin).
     */
    public void onEndRound(Player p, Jeu jeu, Character owner) {}

    // -------------------------------------------------------
    //              Gestion du cycle de vie
    // -------------------------------------------------------

    public void triggerEffect() { nouveauTour(); }

    public void nouveauTour() {
        if (duration > 0) duration -= 1;
    }

    /** Marque l'effet comme consommé — il sera retiré après le traitement. */
    protected void consume() { this.consumed = true; }

    public boolean isConsumed() { return consumed; }

    // -------------------------------------------------------
    //                   Affichage
    // -------------------------------------------------------

    public StackPane affichage() {
        StackPane eff = new StackPane();
        ImageView iv = new ImageView(ImageCache.getImage(this.getIcon()));
        iv.setFitWidth(30);
        iv.setPreserveRatio(true);

        Label effectTxt;
        boolean condition = (getDuration() == -1);
        if (condition) effectTxt = new Label("" + getValue());
        else effectTxt = new Label("" + duration);

        effectTxt.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 15px;" +
                        "-fx-effect: dropshadow(three-pass-box, black, 1, 1.0, 0, 0);"
        );
        StackPane.setMargin(effectTxt, new Insets(0, -25, -7, 0));

        eff.getChildren().addAll(iv, effectTxt);
        eff.setAlignment(Pos.BOTTOM_CENTER);
        StackPane.setMargin(eff, new Insets(0, 0, -20, 0));
        return eff;
    }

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