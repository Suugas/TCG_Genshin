package fr.cordonnier.tcg.models;

import fr.cordonnier.tcg.utils.ImageCache;
import javafx.animation.KeyFrame;
import javafx.scene.Cursor;
import javafx.scene.effect.Bloom;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import javafx.scene.Node;

public enum Element {
    PYRO, HYDRO, ANEMO, ELECTRO, DENDRO, CRYO, GEO, OMNI, UNALIGNED, MATCHING, ENERGY;

    public static Element getElement(int i){
        switch(i){
            case 0:
                return PYRO;
            case 1:
                return HYDRO;
            case 2:
                return ANEMO;
            case 3:
                return ELECTRO;
            case 4:
                return DENDRO;
            case 5:
                return CRYO;
            case 6:
                return GEO;
            default:
                return OMNI;
        }
    }

    public static Element getElement(String i){
        switch(i){
            case "PYRO":
                return PYRO;
            case "HYDRO":
                return HYDRO;
            case "ANEMO":
                return ANEMO;
            case "ELECTRO":
                return ELECTRO;
            case "DENDRO":
                return DENDRO;
            case "CRYO":
                return CRYO;
            case "GEO":
                return GEO;
            default:
                return OMNI;
        }
    }

    public ImageView getViualDice(){
        ImageView iv = new ImageView();
        String nom;
        switch (this){
            case PYRO -> nom = "pyro";
            case HYDRO -> nom = "hydro";
            case ANEMO -> nom = "anemo";
            case ELECTRO -> nom = "electro";
            case DENDRO -> nom = "dendro";
            case CRYO -> nom = "cryo";
            case GEO -> nom = "geo";
            default -> nom = "omni";
        }
        iv.setImage(ImageCache.getImage("/images/dices/faces/" + nom + "_face.png"));
        iv.setCursor(Cursor.HAND);
        iv.setFitWidth(50);
        iv.setPreserveRatio(true);

        return iv;
    }

    public ImageView getVisul(){
        ImageView iv = new ImageView();
        String nom = "anemo";
        switch (this){
            case PYRO -> nom = "pyro";
            case HYDRO -> nom = "hydro";
            case ANEMO -> nom = "anemo";
            case ELECTRO -> nom = "electro";
            case DENDRO -> nom = "dendro";
            case CRYO -> nom = "cryo";
            case GEO -> nom = "geo";
        }
        iv.setImage(fr.cordonnier.tcg.utils.ImageCache.getImage("/images/elements/" + nom + "-element.png"));
        iv.setCursor(Cursor.HAND);
        iv.setFitWidth(35);
        iv.setPreserveRatio(true);

        return iv;
    }

    public ImageView getVisualCost(){
        ImageView iv = new ImageView(ImageCache.getImage("/images/costs/" + this.name().toLowerCase() + "_Cost_1.png"));
        iv.setCursor(Cursor.HAND);
        if (this == Element.OMNI) iv.setFitWidth(35);
        else iv.setFitWidth(35);
        iv.setPreserveRatio(true);
        iv.setEffect(new Bloom(0.725));
        return iv;
    }

    public String toString(){
        String nom = this.name().toLowerCase();
        String formatee = nom.substring(0, 1).toUpperCase() + nom.substring(1);
        return formatee;
    }
}