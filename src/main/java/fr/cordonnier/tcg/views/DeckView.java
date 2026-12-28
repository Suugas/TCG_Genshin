package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.*;

/** Les trois personnages d'un deck, en éventail. */
public class DeckView extends StackPane {
    public DeckView(List<CharacterList> characters) {
        setAlignment(Pos.CENTER);
        double[] rotations = {-15, 0, 15}, offsets = {-60, 0, 60};
        for (int i = 0; i < characters.size() && i < 3; i++) {
            ImageView card = CharacterView.portrait(characters.get(i), 100);
            card.setRotate(rotations[i]);
            card.setTranslateX(offsets[i]);
            if (i != 1) card.setTranslateY(10);
            getChildren().add(card);
        }
    }
}
