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

public class SkillView extends VBox {
    public SkillView(Skill skill, List<Cost> cost) {
        super(1);
        HBox costs = new HBox(1);
        for (Cost c : cost) costs.getChildren().add(new CostView(c, !skill.cost().contains(c)));
        costs.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        StackPane picture = new StackPane(Images.width("/images/cards/characters/skills/" + skill.id() + ".png", 70));
        picture.setStyle("-fx-border-color: #c88c56; -fx-border-radius: 50%; -fx-border-width: 5px;");
        picture.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        getChildren().addAll(picture, costs);
        setAlignment(Pos.BOTTOM_CENTER);
        setCursor(Cursor.HAND);
    }
}
