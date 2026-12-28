package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.persistence.DeckRepository;
import fr.cordonnier.tcg.views.MainMenuView;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Navigation entre les écrans, avec les mêmes tailles de fenêtre qu'à l'origine. */
public class AppController {
    final Stage stage;
    final DeckRepository decks = new DeckRepository();

    public AppController(Stage stage) { this.stage = stage; }

    void show(Parent root, double width, double height) {
        stage.setScene(new Scene(root, width, height));
        stage.show();
    }

    public void showMenu() {
        MainMenuView menu = new MainMenuView();
        menu.play.setOnAction(e -> new ConnectionController(this).open());
        menu.customise.setOnAction(e -> new DeckEditorController(this).open());
        show(menu, 1200, 800);
    }
}
