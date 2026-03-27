package fr.cordonnier.tcg.models;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.util.List;

public class Cost {
    private Element element;
    private int qte;

    public Cost(){}

    public Cost(Element element, int qte){
        this.element = element;
        this.qte = qte;
    }

    public Cost(Cost c){
        this.element = c.getElement();
        this.qte = c.getQte();
    }

    public static int calculerQte(List<Cost> list){
        int res = 0;
        for(Cost c: list){
            res += c.getQte();
        }
        return res;
    }

    public Element getElement() {
        return element;
    }

    public int getQte() {
        return qte;
    }

    public void setElement(Element element) {
        this.element = element;
    }

    public void setQte(int qte) {
        this.qte = qte;
    }

    public StackPane getCostDisplay(){
        ImageView iv = element.getVisualCost();
        if (element == Element.OMNI) iv.setFitWidth(36);
        else iv.setFitWidth(40);
        iv.setPreserveRatio(true);
        Label c = new Label("" + qte);
        c.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 25px;" +
                        "-fx-effect: dropshadow(three-pass-box, black, 0.5, 0.5, 0, 0);"
        );
        return new StackPane(iv, c);
    }

    @Override
    public String toString(){
        return "Element : " + this.element + " - Quantité : " + this.qte;
    }
}
