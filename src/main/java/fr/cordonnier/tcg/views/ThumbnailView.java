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

/** Vignette d'une carte dans un deck ou le catalogue. */
public class ThumbnailView extends ImageView {
    public ThumbnailView(CardInfo card) {
        super(ImageCache.getImage("/images/cards/cards/" + (card == null ? "verso" : card.id + "_Card") + ".jpg"));
        if (card == null) setImage(ImageCache.getImage("/images/cards/verso_card.png"));
        setFitWidth(100);
        setPreserveRatio(true);
        setCursor(Cursor.HAND);
    }
}
