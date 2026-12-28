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

public class DeckPileView extends ImageView {
    public DeckPileView(boolean top) {
        super(ImageCache.getImage("/images/cards/pioche_0.png"));
        setFitHeight(250);
        setPreserveRatio(true);
        GridPane.setValignment(this, top ? VPos.TOP : VPos.BOTTOM);
        GridPane.setHalignment(this, HPos.LEFT);
        setRotate(90);
        setTranslateX(-60);
        setTranslateY(top ? -60 : 60);
    }
}
