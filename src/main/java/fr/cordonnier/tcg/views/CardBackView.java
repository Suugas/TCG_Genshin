package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.utils.ImageCache;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import fr.cordonnier.tcg.utils.*;

public class CardBackView extends ImageView {
    public CardBackView() {
        super(ImageCache.getImage("/images/cards/verso_card.png"));
        setFitWidth(120);
        setPreserveRatio(true);
        setCursor(Cursor.HAND);
    }
}
