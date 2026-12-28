package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.Cost;
import fr.cordonnier.tcg.modelsBis.state.Skill;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.List;

public class SkillView extends VBox {
    public SkillView(Skill skill, List<Cost> cost, Runnable onClick, boolean enabled) {
        super(2);
        Button button = new Button(skill.name());
        button.setGraphic(Images.of("/images/cards/characters/skills/" + skill.id() + ".png", 30, ""));
        button.setOnAction(e -> onClick.run());
        button.setDisable(!enabled);
        button.setTooltip(new Tooltip(skill.description()));
        HBox costs = new HBox(2);
        for (Cost c : cost) costs.getChildren().add(new CostView(c, !skill.cost().contains(c)));
        getChildren().addAll(button, costs);
    }
}
