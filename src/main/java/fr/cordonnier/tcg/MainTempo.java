package fr.cordonnier.tcg;

import fr.cordonnier.tcg.loader.LoadCard;
import fr.cordonnier.tcg.loader.LoadCharacter;
import fr.cordonnier.tcg.models.Deck;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.modelsBis.GameController;
import fr.cordonnier.tcg.views.GameView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.util.List;

public class MainTempo extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        Deck d1 = new Deck("dP1");
        Deck d2 = new Deck("dP2");
        Player p1 = new Player("Player 1", 8, d1);
        Player p2 = new Player("Player 1", 8, d2);
        GameController gc = new GameController(p1, p2);
        Scene scene = new Scene(new GameView(gc));

        primaryStage.setScene(scene);
    }

    public static void main(String[] args) throws Exception
    {
        launch(args);
        LoadCharacter loaderCarac = new LoadCharacter();
        List<Character> listeCarac = loaderCarac.loadCharac();
        LoadCard loaderCard = new LoadCard();
        List<Card>[] listeCartes = loaderCard.createCards();
        System.setProperty("javafx.sg.warn", "false");
        MainTempo main = new MainTempo();
    }
}
