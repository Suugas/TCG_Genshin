package fr.cordonnier.tcg.models.effect;

import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.util.List;

public class Effect {
    private EffectType type;
    private int value;    // Ex: 2 points de bouclier, ou +1 ATK
    private int duration; // Ex: Dure 2 tours (optionnel, mais très utile en TCG)
    private EffectTag tag;
    public int status;

    public Effect(EffectType type, int value, int duration, int status, EffectTag tag) {
        this.type = type;
        this.value = value;
        this.duration = duration;
        this.tag = tag;
        this.status = 0;
    }

    public StackPane affichage(){
        StackPane eff = new StackPane();

        String path;
        // Le path
        List<EffectType> listBuff = List.of(
                EffectType.ATK_UP,
                EffectType.WORKOUT,
                EffectType.Flower_Feather,
                EffectType.Called_In_For_Cleanup,
                EffectType.Prophecy_of_Submersion
        );
        if (listBuff.contains(type))
            path = "/images/effect/Icon_Buff.png";
        else
            path = "/images/effect/Icon_" + getType().name() + ".png";
        // On définit l'image
        javafx.scene.image.ImageView iv = new ImageView(ImageCache.getImage(path));
        iv.setFitWidth(30);
        iv.setPreserveRatio(true);

        // On définit les VALEURS
        Label effectTxt;
        boolean condition = (getDuration() == -1);
        if (condition)effectTxt = new Label("" + getValue());
        else effectTxt = new Label("" + duration);

        effectTxt.setStyle(
                "-fx-text-fill: white;" +               // Le texte en blanc
                        "-fx-font-weight: bold;" +              // En gras
                        "-fx-font-size: 15px;" +                // Taille de la police
                        "-fx-effect: dropshadow(three-pass-box, black, 1, 1.0, 0, 0);"
        );
        StackPane.setMargin(effectTxt, new Insets(0, -25, -7, 0));

        eff.getChildren().addAll(iv, effectTxt);
        eff.setAlignment(Pos.BOTTOM_CENTER);
        StackPane.setMargin(eff, new Insets(0, 0, -20, 0));
        return eff;
    }

    public void triggerEffect(){
        nouveauTour();
    }
    public void nouveauTour(){
        if (duration > 0){
            duration -= 1;
        }
    }

    //----------------------------------------------
    //             GETTER / SETTER
    //----------------------------------------------

    public EffectType getType() { return type; }

    public void setValue(int value) {
        this.value = value;
    }

    public int getValue() { return value; }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public int getDuration() {
        return duration;
    }

    public EffectTag getTag() {
        return tag;
    }

    public void setShield_Crystallize(int val){
        if (type == EffectType.SHIELD_Crystallize) value = val;
    }
}