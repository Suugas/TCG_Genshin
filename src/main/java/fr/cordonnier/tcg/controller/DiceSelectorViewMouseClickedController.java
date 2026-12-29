package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Dice;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import java.util.List;
import javafx.event.EventHandler;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class DiceSelectorViewMouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final java.util.List<fr.cordonnier.tcg.models.Cost> costs;
    private final fr.cordonnier.tcg.models.Dice d;
    private final javafx.scene.image.ImageView dice;
    private final fr.cordonnier.tcg.models.Player p;

    public DiceSelectorViewMouseClickedController(java.util.List<fr.cordonnier.tcg.models.Cost> costs, fr.cordonnier.tcg.models.Dice d, javafx.scene.image.ImageView dice, fr.cordonnier.tcg.models.Player p) {
        this.costs = costs;
        this.d = d;
        this.dice = dice;
        this.p = p;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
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
    }
}
