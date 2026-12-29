package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.DicePool;
import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Dice;
import fr.cordonnier.tcg.models.Player;
import java.util.List;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import fr.cordonnier.tcg.utils.*;

public class DiceSelectorView extends FlowPane {
    public DiceSelectorView(DicePool dicePool, Player p, double largeur, List<Cost> costs) {

        FlowPane res = this;
        res.setMaxWidth(largeur/1.5);
        for (Dice d: dicePool.getPool()){
            if (d.getFace() == null) continue; // dés pas encore lancés
            ImageView dice = d.affichageCost();
            dice.setFitWidth(63.16);
            dice.setPreserveRatio(true);
            dice.setOnMouseClicked(new fr.cordonnier.tcg.controller.DiceSelectorViewMouseClickedController(costs, d, dice, p));
            res.getChildren().add(dice);
        }
    }
}
