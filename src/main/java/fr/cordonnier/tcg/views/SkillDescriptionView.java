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

public class SkillDescriptionView extends VBox {
    public SkillDescriptionView(Skill skill) {
        super(5);
        HBox costs = new HBox(1);
        for (Cost c : skill.cost()) costs.getChildren().add(new CostView(c, false));
        costs.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        Text title = new Text(skill.name());
        title.setStyle("-fx-fill: lightgray; -fx-font-size: 20; -fx-font-weight: bold");
        StackPane cost = new StackPane(costs);
        cost.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        cost.setAlignment(Pos.TOP_LEFT);
        VBox names = new VBox(title, cost);
        names.setAlignment(Pos.TOP_LEFT);
        HBox header = new HBox(2, Images.width("/images/cards/characters/skills/" + skill.id() + ".png", 50), names);
        header.setAlignment(Pos.TOP_LEFT);
        header.setPadding(new Insets(10));
        header.setStyle("-fx-background-color: rgba(22, 31, 38.6, 0.95); -fx-background-radius: 4%;");
        Text text = new Text(skill.description());
        text.setStyle("-fx-fill: white; -fx-font-size: 20; -fx-font-weight: bold");
        title.setWrappingWidth(270);
        text.setWrappingWidth(270);
        getChildren().addAll(header, text);
        setAlignment(Pos.CENTER);
        setMaxSize(280, USE_PREF_SIZE);
        setPadding(new Insets(10));
        StackPane.setAlignment(this, Pos.TOP_LEFT);
        StackPane.setMargin(this, new Insets(80, 0, 20, 40));
        setStyle(Images.PANEL);
        setPrefSize(USE_PREF_SIZE, USE_PREF_SIZE);
    }
}
