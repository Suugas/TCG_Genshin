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

public class CoinView extends ImageView {
    public CoinView() { super(ImageCache.getImage("/images/coin/bord.png")); }

    public void reveal(int side) { setImage(ImageCache.getImage("/images/coin/coin_" + side + ".png")); }
}
