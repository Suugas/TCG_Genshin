package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.utils.ImageCache;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;

public class SkillView extends VBox {
    public SkillView(Skill skill, GameEngine engine, Player p) {

        // Affichage des costs
        HBox costDisplay = new HBox(1);
        List<Cost> coutEffectif = Cost.appliquerReduction(skill.getCost(), p.getFront().costReductions);
        for(Cost c: coutEffectif){
            costDisplay.getChildren().add(new CostIconView(c, c.isReduit()));
        }
        costDisplay.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        skill.costView = costDisplay;

        // Affichage du Skill
        String BorderColor = "#c88c56";
        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/characters/skills/" + skill.getId() + ".png"));
        iv.setFitWidth(70);
        iv.setPreserveRatio(true);
        StackPane skillPane = new StackPane(iv);
        skillPane.setStyle(
                "-fx-border-color: " + BorderColor + ";" +
                        "-fx-border-radius: 50%;" +
                        "-fx-border-width: 5px;"
        );
        skillPane.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        VBox res = this;
        setSpacing(1);
        getChildren().addAll(skillPane, costDisplay);
        res.setAlignment(Pos.BOTTOM_CENTER);

        res.setCursor(Cursor.HAND);
        Player adversaire = engine.board().getOtherPlayer(p);
        res.setOnMouseClicked(new fr.cordonnier.tcg.controller.SkillViewMouseClickedController(p, adversaire, coutEffectif, engine, skill));
        skill.skillView = this;
    }
}
