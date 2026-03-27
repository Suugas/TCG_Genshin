package fr.cordonnier.tcg.models;

import javafx.scene.Node;
import javafx.scene.image.ImageView;

public class Dice {
    private Element face;
    public boolean isClicked = false;

    public Dice(){}

    public Dice(Element ele){
        this.face = ele;
    }

    public static Element lancer(){
        Element[] elements = Element.values();
        int i = (int)(Math.random()*8);
        return elements[i];
    }

    public void changerFace(Element ele){
        this.face = ele;
    }

    public Element getFace(){
        return face;
    }

    public ImageView affichageDice(){
        return getFace().getViualDice();
    }

    public ImageView affichageCost(){
        return getFace().getVisualCost();
    }

    public String toString(){
        return face.toString();
    }
}
