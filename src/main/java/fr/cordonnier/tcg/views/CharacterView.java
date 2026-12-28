package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.*;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class CharacterView extends StackPane {
    public static final double WIDTH = 120;

    private final HealthView health = new HealthView();
    private final EnergyView energy = new EnergyView();
    private final HBox elements = new HBox(2);
    private final VBox equipment = new VBox(2);
    private final FlowPane effects = new FlowPane(2, 2);
    private final Label status = new Label();
    private Button action;

    public CharacterView(CharacterList id, String name) {
        var picture = Images.of("/images/cards/characters/" + id.name().toLowerCase() + "_character_card.png", WIDTH, name);
        getChildren().addAll(picture, health, energy, elements, equipment, effects, status);
        setAlignment(health, Pos.TOP_LEFT);
        setAlignment(energy, Pos.TOP_RIGHT);
        setAlignment(equipment, Pos.CENTER_LEFT);
        elements.setAlignment(Pos.TOP_CENTER);
        effects.setAlignment(Pos.BOTTOM_CENTER);
        effects.setMaxHeight(48);
        setAlignment(effects, Pos.BOTTOM_CENTER);
        for (var node : new javafx.scene.layout.Region[]{elements, equipment}) node.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        status.setStyle(Images.OUTLINED + "-fx-font-size: 22px;");
        setMinSize(WIDTH, 205);
        setMaxSize(WIDTH, 205);
    }

    public void update(Fighter f) {
        health.update(f.pv);
        energy.update(f.energy, f.info.maxEnergy());
        elements.getChildren().setAll(f.applied.stream().map(ElementView::new).toList());
        equipment.getChildren().clear();
        for (CardInfo card : new CardInfo[]{f.weapon, f.artefact, f.talent})
            if (card != null) equipment.getChildren().add(new EquipmentView(card));
        effects.getChildren().setAll(f.effects.stream().map(EffectView::new).toList());
        status.setText(!f.isAlive() ? "K.O." : f.effect(EffectType.FROZEN) != null ? "GELÉ" : "");
        setOpacity(f.isAlive() ? 1 : 0.4);
    }

    public void setFront(boolean front, int direction) { setTranslateY(front ? 24 * direction : 0); }

    public void highlight(boolean on) {
        setStyle("-fx-cursor: hand; -fx-border-width: 3; -fx-border-color: " + (on ? "gold" : "transparent") + ";");
    }

    public void showAction(Button button) {
        hideAction();
        action = button;
        getChildren().add(button);
    }

    public boolean hasAction() { return action != null; }

    public void hideAction() {
        getChildren().remove(action);
        action = null;
    }

    public void animateAttack(int direction, Runnable done) {
        TranslateTransition move = new TranslateTransition(Duration.millis(220), this);
        move.setByY(60 * direction);
        move.setAutoReverse(true);
        move.setCycleCount(2);
        move.setOnFinished(e -> done.run());
        move.play();
    }

    public void animateDamage(int amount, int hpAfter, Runnable done) {
        health.update(hpAfter);
        Label hit = new Label("-" + amount);
        hit.setStyle(Images.OUTLINED + "-fx-font-size: 56px; -fx-text-fill: #ff4444;");
        getChildren().add(hit);
        PauseTransition pause = new PauseTransition(Duration.millis(550));
        pause.setOnFinished(e -> finish(hit, done));
        pause.play();
    }

    private void finish(Label hit, Runnable done) {
        getChildren().remove(hit);
        done.run();
    }
}
