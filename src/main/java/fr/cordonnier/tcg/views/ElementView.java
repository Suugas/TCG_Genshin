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

public class ElementView extends ImageView {
    public ElementView(Element element) {
        super(ImageCache.getImage("/images/elements/" + element.name().toLowerCase() + "-element.png"));
        setFitWidth(35);
        setPreserveRatio(true);
        setCursor(Cursor.HAND);
    }
}
