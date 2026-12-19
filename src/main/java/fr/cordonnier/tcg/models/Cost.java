package fr.cordonnier.tcg.models;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;

public class Cost {
    private Element element;
    private int qte;
    private boolean reduit = false;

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

    // Dans Cost.java
    public static List<Cost> appliquerReduction(List<Cost> coutBase, List<CostReduction> reductions)
    {
        List<Cost> resultat = new ArrayList<>();
        for (Cost c : coutBase) resultat.add(new Cost(c));

        for (CostReduction cr : reductions) {
            if (!cr.estDisponible()) continue;

            boolean aEteUtilisee = false;
            int aRetirer;

            for (Cost reduction : cr.getReduction()) {
                aRetirer = reduction.getQte();

                for (Cost c : resultat) {
                    if (aRetirer <= 0) break;
                    if (c.getElement() == reduction.getElement()
                            || reduction.getElement() == Element.UNALIGNED) {
                        int retrait = Math.min(c.getQte(), aRetirer);
                        c.setQte(Math.max(0, c.getQte() - retrait));
                        c.setReduit(true);
                        aRetirer -= retrait;
                        aEteUtilisee = true;
                    }
                }
            }
        }
        resultat.removeIf(c -> c.getQte() <= 0 && !c.isReduit());
        return resultat;
    }

    public Element getElement() {
        return element;
    }
    public int getQte() {
        return qte;
    }
    public boolean isReduit() {
        return reduit;
    }

    public void setElement(Element element) {
        this.element = element;
    }
    public void setQte(int qte) {
        this.qte = qte;
    }
    public void setReduit(boolean reduit) {
        this.reduit = reduit;
    }

    public StackPane getCostDisplay()
    {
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

    public StackPane getCostDisplay(boolean reduit)
    {
        ImageView iv = element.getVisualCost();
        if (element == Element.OMNI) iv.setFitWidth(36);
        else iv.setFitWidth(40);
        iv.setPreserveRatio(true);

        String couleur = reduit ? "#00ff88" : "white"; // vert si réduit, blanc sinon

        Label c = new Label("" + qte);
        c.setStyle(
                "-fx-text-fill: " + couleur + ";" +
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