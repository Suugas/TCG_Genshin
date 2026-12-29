package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.DicePool;
import fr.cordonnier.tcg.models.Dice;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;

public class DicePoolView extends VBox {
    public DicePoolView(DicePool dicePool) {
        super(0);
        for (Dice d : dicePool.getPool()) getChildren().add(d.affichageCost());
        setAlignment(Pos.TOP_CENTER);
    }
}
