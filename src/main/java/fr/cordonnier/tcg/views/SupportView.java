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

public class SupportView extends StackPane {
    public SupportView(Support s) {
        ImageView iv = Images.width("/images/cards/cards/Support/" + s.card.id + "_Card.png", 100);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        getChildren().add(iv);
        if (s.card != CardInfo.DAWN_WINERY) {
            CounterView counter = new CounterView(new ImageView(ImageCache.getImage("/images/cards/cards/hud/chronometre.png")), "" + s.counter);
            setAlignment(counter, Pos.TOP_RIGHT);
            setMargin(counter, new Insets(-10, -10, 0, 0));
            getChildren().add(counter);
        }
        setOnMouseEntered(e -> setStyle("-fx-border-color: yellow; -fx-border-width: 3px;"));
        setOnMouseExited(e -> setStyle("-fx-border-color: transparent;"));
        setCursor(Cursor.HAND);
    }
}
