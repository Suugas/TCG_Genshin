package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.List;

public class EnergyView extends VBox {
    public EnergyView(int energy, int max) {
        for (int i = 1; i <= max; i++) {
            StackPane stack = new StackPane(Images.height("/images/cards/characters/hud/Genius_Invokation_TCG_Energy_Cost.png", 25));
            if (energy >= i) stack.getChildren().add(Images.height("/images/cards/characters/hud/Genius_Invokation_TCG_Star.png", 25));
            getChildren().add(stack);
        }
        setAlignment(Pos.TOP_LEFT);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
    }
}
