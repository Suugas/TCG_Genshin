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

/** Sablier : indique le tour et sert à finir la manche. */
public class SandglassView extends StackPane {
    private final ImageView outOfAction = new ImageView(ImageCache.getImage("/images/sandglass_off.png"));
    private final ImageView arrow = new ImageView(ImageCache.getImage("/images/sandglass.png"));
    private final ImageView bottomEnded = new ImageView(ImageCache.getImage("/images/sandglass_0-1.png"));
    private final ImageView topEnded = new ImageView(ImageCache.getImage("/images/sandglass_1-0.png"));

    public SandglassView() {
        getChildren().addAll(outOfAction, arrow, bottomEnded, topEnded);
        hideAll();
    }

    public void hideAll() {
        for (Node n : getChildren()) n.setOpacity(0);
    }

    /** endedTop : vrai/faux si ce joueur a fini sa manche en premier, null si personne. */
    public void showTurn(boolean topPlays, Boolean endedTop) {
        hideAll();
        arrow.setOpacity(1);
        arrow.setRotate(topPlays ? 180 : 0);
        if (endedTop != null) (endedTop ? topEnded : bottomEnded).setOpacity(1);
    }

    public void showEnded() {
        hideAll();
        outOfAction.setOpacity(1);
    }

    public ImageView arrow() { return arrow; }
}
