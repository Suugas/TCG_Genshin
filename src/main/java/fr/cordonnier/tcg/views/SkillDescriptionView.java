package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import fr.cordonnier.tcg.utils.*;

public class SkillDescriptionView extends VBox {
    public SkillDescriptionView(Skill skill) {

        // Cost
        HBox costDisplay = new HBox(1);
        for(Cost c: skill.getCost()){
            costDisplay.getChildren().add(new CostIconView(c));
        }
        costDisplay.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        skill.costView = costDisplay;

        // titre
        Text title = new Text(skill.getName());
        title.setStyle(
                "-fx-fill: lightgray;" +
                        "-fx-font-size: 20;" +
                        "-fx-font-weight: bold");
        // icon
        ImageView icon = new ImageView(ImageCache.getImage("/images/cards/characters/skills/" + skill.getId() + ".png"));
        icon.setFitWidth(50);
        icon.setPreserveRatio(true);
        // cost
        StackPane cost = new StackPane(skill.costView);
        cost.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        cost.setAlignment(Pos.TOP_LEFT);
        // entete
        VBox entete1 = new VBox(title, cost);
        entete1.setAlignment(Pos.TOP_LEFT);
        HBox entete2 = new HBox(2, icon, entete1);
        entete2.setAlignment(Pos.TOP_LEFT);
        entete2.setPadding(new Insets(10));
        entete2.setStyle("-fx-background-color: rgba(22, 31, 38.6, 0.95);" +
                "-fx-background-radius: 4%;");
        // texte
        Text texte = new Text(skill.getDescription());
        texte.setStyle(
                "-fx-fill: white;" +
                        "-fx-font-size: 20;" +
                        "-fx-font-weight: bold");
        title.setWrappingWidth(270);
        texte.setWrappingWidth(270);
        // box
        VBox description = this;
        setSpacing(5);
        getChildren().addAll(entete2, texte);
        description.setAlignment(Pos.CENTER);
        description.setMaxSize(280, Region.USE_PREF_SIZE);
        description.setPadding(new Insets(10, 10, 10, 10));
        StackPane.setAlignment(description, Pos.TOP_LEFT);
        StackPane.setMargin(description, new Insets(80, 0, 20, 40));
        description.setStyle(
                "-fx-background-color: rgba(42, 51, 58.6, 0.95);" +
                        "-fx-background-radius: 5%;" +
                        "-fx-border-color: gray; " +
                        "-fx-border-width: 1px; " +
                        "-fx-border-radius: 5%;");
        description.setPrefSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
    }
}
