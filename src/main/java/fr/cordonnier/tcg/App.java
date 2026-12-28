package fr.cordonnier.tcg;

import fr.cordonnier.tcg.controller.AppController;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        stage.setTitle("Genius Invokation TCG");
        new AppController(stage).showMenu();
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}
