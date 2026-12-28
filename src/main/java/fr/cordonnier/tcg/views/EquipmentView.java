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

/** Emplacement d'équipement : vide tant que rien n'est équipé. */
public class EquipmentView extends StackPane {
    public EquipmentView(CardInfo card, String kind) {
        setAlignment(Pos.CENTER);
        if (card != null) getChildren().addAll(
                Images.height("/images/cards/characters/hud/icon_items.png", 40),
                Images.height("/images/cards/characters/hud/Genius_Invokation_TCG_" + kind + ".png", 26));
    }
}
