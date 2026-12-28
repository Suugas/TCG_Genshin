package fr.cordonnier.tcg.views;

import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/** Scène 3D du lancer de dés et bouton de validation. */
public class DiceRollView extends StackPane {
    public final Group world = new Group();
    public final Button confirm = new Button("Garder ces dés");

    public DiceRollView(double width, double height) {
        PointLight spot = new PointLight(Color.WHITE);
        spot.setTranslateZ(-500);
        spot.setTranslateY(-200);
        world.getChildren().addAll(new AmbientLight(Color.rgb(180, 180, 180)), spot);
        SubScene scene = new SubScene(world, width, height, true, SceneAntialiasing.BALANCED);
        scene.setFill(Color.TRANSPARENT);
        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setTranslateZ(-1400);
        camera.setNearClip(0.1);
        camera.setFarClip(3000.0);
        scene.setCamera(camera);
        confirm.setStyle("-fx-font-size: 20px; -fx-padding: 10 30; -fx-background-color: #4CAF50; -fx-text-fill: white; -fx-border-radius: 5;");
        confirm.setOpacity(0);
        confirm.setDisable(true);
        confirm.setLayoutX(width / 2 - 100);
        confirm.setLayoutY(height - 100);
        Pane ui = new Pane(confirm);
        ui.setPickOnBounds(false);
        setPickOnBounds(false);
        getChildren().addAll(scene, ui);
    }

    public void ready() {
        confirm.setOpacity(1);
        confirm.setDisable(false);
    }
}
