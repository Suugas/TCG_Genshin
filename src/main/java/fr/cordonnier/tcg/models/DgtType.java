package fr.cordonnier.tcg.models;

import fr.cordonnier.tcg.utils.ImageCache;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

public enum DgtType {
    PYRO,
    HYDRO,
    CRYO,
    ELECTRO,
    GEO,
    ANEMO,
    DENDRO,
    PHYSICAL,
    PIERCING;

    public static Color getColor(DgtType type){
        switch (type){
            case PYRO -> {
                return Color.rgb(255,51, 51, 1);
            }case HYDRO -> {
                return Color.BLUE;
            }case CRYO -> {
                return Color.LIGHTBLUE;
            }case ELECTRO -> {
                return Color.PURPLE;
            }case GEO -> {
                return Color.ORANGE;
            }case ANEMO -> {
                return Color.LIGHTCYAN;
            }case DENDRO -> {
                return Color.GREEN;
            }case PHYSICAL -> {
                return Color.rgb(56, 56, 56);
            }case PIERCING -> {
                return Color.rgb(56, 56, 56);
            }
        }
        return Color.BLACK;
    }

    public static DgtType convertElementToDgtType(Element ele){
        DgtType res = DgtType.PHYSICAL;
        switch (ele){
            case GEO -> res = DgtType.GEO;
            case CRYO -> res = DgtType.CRYO;
            case PYRO -> res = DgtType.PYRO;
            case ANEMO -> res = DgtType.ANEMO;
            case HYDRO -> res = DgtType.HYDRO;
            case DENDRO -> res = DgtType.DENDRO;
            case ELECTRO -> res = DgtType.ELECTRO;
        }
        return res;
    }

    public ImageView getVisul(){
        ImageView iv = new ImageView();
        iv.setImage(ImageCache.getImage("/images/types_damage/" + this.name() + "-dmg.png"));
        iv.setCursor(Cursor.HAND);
        iv.setFitWidth(35);
        iv.setPreserveRatio(true);
        return iv;
    }

}
