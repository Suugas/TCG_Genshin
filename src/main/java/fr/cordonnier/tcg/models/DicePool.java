package fr.cordonnier.tcg.models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Pair;


public class DicePool {
    private List<Dice> pool = new ArrayList<>();

    public DicePool(int i){
        for(int j=0; j<i; j++){
            pool.add(new Dice());
        }
    }

    public DicePool(List<Dice> l){
        pool = l;
    }

    public void lancerDices(){
        for (Dice d: pool) {
            d.changerFace(Dice.lancer());
        }
        for (int j=0; j<pool.size(); j++) {
            int i = 0;
            while (pool.get(i).getFace() != Element.OMNI && (pool.size()-1 != i)) {
                i++;
            }
            pool.add(pool.get(i));
            pool.remove(pool.get(i));
        }
    }

    public void afficher(){
        String res = "Tes dés seront :\n";
        for(Dice d: pool){
            res += "[" + d.getFace() + "] ";
        }
        System.out.println(res);
    }

    public Node affichagePool(){
        VBox vB = new VBox(0);
        for(Dice d: pool) vB.getChildren().add(d.affichageCost());
        return vB;
    }

    public FlowPane displayPoolForSelector(Player p, double largeur, List<Cost> costs){
        FlowPane res = new FlowPane();
        res.setMaxWidth(largeur/1.5);
        for (Dice d: getPool()){
            ImageView dice = d.affichageCost();
            dice.setFitWidth(63.16);
            dice.setPreserveRatio(true);
            dice.setOnMouseClicked(event -> {
                int nbCosts = 0;
                for(Cost c: costs) if (c.getElement() != Element.ENERGY) nbCosts += c.getQte();
                System.out.println("NB de cost : " + nbCosts);

                if (d.isClicked) {
                    dice.setStyle("");
                    p.selectedDices.remove(d);
                    d.isClicked = false;
                }
                else if (p.selectedDices.size() != nbCosts){
                    dice.setStyle("-fx-effect: dropshadow(three-pass-box, gold, 3, 1.0, 0, 0);");
                    p.selectedDices.add(d);
                    d.isClicked = true;
                }
            });
            res.getChildren().add(dice);
        }
        return res;
    }

    public int compterDice(Element ele){
        int res = 0;
        for(Dice d: pool){
            if ((d.getFace() == ele) || d.getFace() == Element.OMNI){
                res++;
            }
        }
        return res;
    }

    public void ajouterDice(Dice d){
        if(pool.size() < 16){
            pool.add(d);
            System.out.println("Vous venez d'obtenir un dé : " + d.getFace());
        }else{
            System.out.println("Vous ne pouvez plus gagner de dé");
        }
    }

    public void retirerDice(List<Cost> cost){
        for(Cost c: cost){
            int i = 0;
            while(c.getElement() != pool.get(i).getFace()){
                i++;
            }
            if (i != cost.size()){
                pool.remove(i);
            }
        }
    }

    public static Dice rechercherDice(Element faceCherchee, List<Dice> lPool) {
        if (faceCherchee != Element.UNALIGNED){
            for(Dice d: lPool){
                if (faceCherchee == d.getFace()) return d;
            }
            for(Dice d: lPool){
                if (d.getFace() == Element.OMNI) return d;
            }
        }else{
            for(Dice d: lPool){
                if (d.getFace() != Element.OMNI) return d;
            }
            return lPool.getFirst();
        }
        return null;
    }

    public static List<Dice> rechercherDices(List<Cost> costs, List<Dice> lPool, Player p){
        List<Dice> lPoolTmp = new ArrayList<>(lPool);
        List<Dice> res = new ArrayList<>();
        boolean ult = false;
        System.out.println("Le cost : " + costs);

        // On parcours les couts
        for(Cost c: costs){
            System.out.println(c);
            if (c.getElement() == Element.UNALIGNED) {
                if (lPoolTmp.size() >= c.getQte()) for (int i = 0; i < c.getQte(); i++) {
                    res.add(lPoolTmp.getFirst());
                    lPoolTmp.remove(lPoolTmp.getFirst());
                }
            }else if (c.getElement() == Element.ENERGY){
                System.out.println("Energy");
                if (c.getQte() < p.getFront().getData().getStackUlt()) return null;
                else ult = true;
            } else if (c.getElement() == Element.MATCHING) {
                // Trouver l'élément majoritaire dans le pool (hors OMNI)
                Element elementChoisi = null;
                for (Dice d : lPoolTmp) {
                    if (d.getFace() != Element.OMNI) {
                        elementChoisi = d.getFace();
                        break;
                    }
                }

                // Si que des OMNI, on prend n'importe quel élément
                if (elementChoisi == null) elementChoisi = Element.PYRO;

                // On cherche c.getQte() dés de cet élément (ou OMNI)
                List<Dice> tmpL = new ArrayList<>();
                Iterator<Dice> it = lPoolTmp.iterator();
                final Element eleF = elementChoisi;

                while (it.hasNext() && tmpL.size() < c.getQte()) {
                    Dice d = it.next();
                    if (d.getFace() == eleF || d.getFace() == Element.OMNI) {
                        tmpL.add(d);
                        it.remove();
                    }
                }

                if (tmpL.size() == c.getQte()) res.addAll(tmpL);
                else return null;
            }else {
                // cas CLASSIC
                int nbCost = 0;
                List<Dice> tmpL = new ArrayList<>();
                Iterator<Dice> it = lPoolTmp.iterator();

                while (it.hasNext() && nbCost < c.getQte()) {
                    Dice d = it.next();
                    if (d.getFace() == c.getElement() || d.getFace() == Element.OMNI) {
                        tmpL.add(d);
                        it.remove(); // Retire le dé de la liste temporaire pour ne pas le recompter
                        nbCost++;
                    }
                }
                if (nbCost == c.getQte()) res.addAll(tmpL);
                else return null;
            }
        }
        if (ult) p.getFront().getData().setStackUlt(0);
        return res;
    }

    public static void resetDices(List<Dice> list){
        for (Dice d: list){
            d.isClicked = false;
        }
    }

    /**
     * rechercher un Element qui n'est pas celui du front ni Omni
     * @param p je joueur qui possède le pool
     * @return le dé recherché
     */
    public static Dice rechercherDiceVoulu(Player p){
        for (Dice d: p.getPool().getPool()){
            if (!(d.getFace() == p.getFront().getElement() || d.getFace() == Element.OMNI)){
                return d;
            }
        }
        return null;
    }

    public static Dice getDice(Element ele, List<Dice> list){
        for(Dice d: list){
            if (d.getFace() == ele || d.getFace() == Element.OMNI) return d;
        }
        return null;
    }

    public List<Dice> getPool() {
        return pool;
    }

    public void setPool(List<Dice> pool) {
        this.pool = pool;
    }

    public String toString(){
        String res = "La pool :\n";
        for(Dice e: pool){
            res += "[" + e.getFace() + "] ";
        }
        return res;
    }
}
