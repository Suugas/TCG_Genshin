package fr.cordonnier.tcg.models.jeu;

import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Dice;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.plateau.Plateau;
import fr.cordonnier.tcg.utils.ImageCache;
import fr.cordonnier.tcg.utils.ParticleSystem;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SubScene;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

public abstract class Jeu {
    private Stage primaryStage;
    private App app;
    Scene gameScene;
    public StackPane gameWindow;

    public Plateau plt;

    // Attribut de SelectDeck
    public Player p1, p2;

    public int gameState = 0;
    public boolean atk, skill, ult; // Ces 3 variables servent à savoir si une compétence est en cours d'utilisation
    public Skill skillSelected;
    public Player nextPlayer;
    public ParticleSystem particleSystem;
    public Region fog = new Region();
    public int nbRound = 1;
    public boolean entre2Tour = false;

    public Jeu(App app, Stage primaryStage) {
        this.app = app;

        this.atk = false;
        this.skill = false;
        this.ult = false;
        nextPlayer = null;
        fog.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        fog.setStyle("-fx-background-color: rgba(0,0,0,0.5)");
        fog.setVisible(false);

        this.p1 = app.getPlayers()[0];
        this.p2 = app.getPlayers()[1];

        p1.creerPioche();
        p2.creerPioche();

        this.primaryStage = primaryStage;
    }

    public abstract void launch();

    public abstract void showGame(Stage primaryStage, Player p1, Player p2);

    public abstract void rollPhase(Runnable finAction);

    public abstract void verifierFinPhase(boolean[] relanceFaite, List<List<Dice>> desParJoueur, SubScene vue3D, Pane layerUI, Node fog, Runnable fin);

    public abstract void displayDiceSelector(Player p, List<Cost> costs, boolean conso, Runnable action, Node description);

    public abstract void displayCardSelector(Player p, List<Card> cartes, int nbCads, String titre);

    public abstract void displayCharacterSelector(Player p, Runnable finAction);

    public abstract void lancerPhaseFin();

    public boolean testFin(){
        if (!p1.teamIsAlive()) {
            lancerEcranFin();
            return true;
        }else if (!p2.teamIsAlive()){
            lancerEcranFin();
            return true;
        }
        return false;
    }

    public abstract void setPlayerStart(Runnable fin);

    public abstract void lancerEcranFin();

    public Background setBackgroundGame(String path){
        // Dans ta méthode showGame ou showCust
        Image bgImage = ImageCache.getImage(path);

        BackgroundImage bImg = new BackgroundImage(
                bgImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(100, 100, true, true, true, true) // Mode "Cover" (remplit tout)
        );
        return(new Background(bImg));
    }

    // GETTER

    public App getApp() {return app;}

    public Stage getPrimaryStage() {return primaryStage;}
}