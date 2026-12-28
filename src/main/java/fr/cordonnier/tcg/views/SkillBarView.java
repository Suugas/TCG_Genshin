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

public class SkillBarView extends HBox {
    public SkillBarView(List<SkillView> skills) {
        super(5);
        getChildren().addAll(skills);
        setAlignment(Pos.BOTTOM_CENTER);
    }
}
