package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.persistence.DeckRepository;
import fr.cordonnier.tcg.views.MenuView;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Navigation entre les écrans. */
public class AppController {
    final Stage stage;
    final DeckRepository decks = new DeckRepository();
    private final Scene scene = new Scene(new javafx.scene.layout.Pane(), 1280, 900);

    public AppController(Stage stage) {
        this.stage = stage;
        stage.setScene(scene);
    }

    void show(Parent root) { scene.setRoot(root); }

    public void showMenu() {
        MenuView menu = new MenuView();
        menu.play.setOnAction(e -> new ConnectionController(this).open());
        menu.customise.setOnAction(e -> new DeckEditorController(this).open());
        show(menu);
    }
}
