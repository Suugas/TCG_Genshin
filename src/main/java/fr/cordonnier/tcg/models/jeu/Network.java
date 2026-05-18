package fr.cordonnier.tcg.models.jeu;

import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.character.Skill;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;


import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Network {
    private static final String SERVER_IP   = "127.0.0.1";
    private static final int    SERVER_PORT = 5000;

    private Socket          socket;
    private PrintWriter     out;
    private BufferedReader  in;
    private Jeu             jeu;
    private int             playerID = 0;
    private final App       app;
    private final boolean   gameMode;

    public Network(App app, Stage primaryStage, Boolean gameMode) {
        this.app      = app;
        this.gameMode = gameMode;

        Label txt = new Label("CONNEXION ...");
        txt.setStyle(
                "-fx-text-fill: black;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;"
        );
        StackPane.setAlignment(txt, Pos.CENTER);
        StackPane root = new StackPane(txt);
        root.setPrefSize(700, 500);
        root.setStyle("-fx-background-color: white");

        primaryStage.setTitle("Connexion");
        primaryStage.setScene(new Scene(root, 700, 500));
        primaryStage.show();

        // Connexion dans un thread séparé pour ne pas bloquer JavaFX
        Thread connectThread = new Thread(() -> {
            try {
                socket = new Socket(SERVER_IP, SERVER_PORT);
                out    = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);
                in     = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // Lire l'ID envoyé par le serveur (ex: "PLAYER_ID:1")
                String welcome = in.readLine();
                if (welcome != null && welcome.startsWith("PLAYER_ID:")) {
                    playerID = Integer.parseInt(welcome.split(":")[1].trim());
                }

                Platform.runLater(() -> {
                    txt.setText("Vous êtes connecté");
                    startListening();

                    PauseTransition pause = new PauseTransition(Duration.millis(1000));
                    pause.setOnFinished(event -> lauchParty(app, primaryStage, gameMode));
                    pause.play();
                });

            } catch (IOException e) {
                Platform.runLater(() -> {
                    txt.setText("Erreur de connexion :\n" + e.getMessage());
                    txt.setStyle(
                            "-fx-text-fill: red;" +
                                    "-fx-font-size: 16px;" +
                                    "-fx-font-weight: bold;"
                    );
                });
                e.printStackTrace();
            }
        });

        connectThread.setDaemon(true);
        connectThread.start();
    }

    public void lauchParty(App app, Stage primaryStage, Boolean gameMode){
        this.jeu = new JeuCoop(app, primaryStage, this);
        this.jeu.launch();
    }

    public void setUpNetwork(PrintWriter out) {
        this.out = out;
    }

    public void setUpIDPlayer(int playerID) {
        this.playerID = playerID;
    }

    /**
     * Écoute les messages entrants du serveur dans un thread dédié.
     */
    private void startListening() {
        Thread listenThread = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    final String message = line;
                    Platform.runLater(() -> handleMessage(message));
                }
            } catch (IOException e) {
                Platform.runLater(() -> System.err.println("Connexion perdue : " + e.getMessage()));
            }
        });
        listenThread.setDaemon(true);
        listenThread.start();
    }

    /**
     * Traite un message reçu du serveur.
     */
    private void handleMessage(String message) {
        System.out.println("[RÉSEAU] Message reçu : " + message);
        // TODO : parser et appliquer les actions adverses


        switch (message.split(".")[0]) {
            //skill.atk_1
            case "skill" -> {
                if (app.getPlayers()[0].getFront().getData().getSkillById(message.split(".")[1]) != null) {
                    Character c = app.getPlayers()[0].getFront();
                    c.getData().getSkillById(message.split(".")[1]).lancerSkill(c, app.getPlayers()[0], this.jeu);
                }
            }
            // card.4000.0:summ:5001.0:GANYU
            // card.3000.null.null
            case "card" -> {
                if (app.getPlayers()[0].getCardMainById((Integer.parseInt(message.split(".")[1]))) != null) {
                    // Card
                    Card paramCard = null;
                    if (message.split(".")[2].split(":")[0] != "null") {
                        Player player = app.getPlayers()[Integer.parseInt(message.split(".")[2].split(":")[0])];
                        switch (message.split(".")[2].split(":")[1]) {
                            case "main" ->
                                    paramCard = player.getCardMainById(Integer.parseInt(message.split(".")[2].split(":")[2]));
                            case "summ" ->
                                    paramCard = player.getCardSummById(Integer.parseInt(message.split(".")[2].split(":")[2]));
                            case "supp" ->
                                    paramCard = player.getCardSuppById(Integer.parseInt(message.split(".")[2].split(":")[2]));
                        }
                    }
                    // Charac
                    Character paramCharac = null;
                    if (message.split(".")[3].split(":")[0] != "null") {
                        Player player = app.getPlayers()[Integer.parseInt(message.split(".")[3].split(":")[0])];
                        if (player.getCharacterById(CharacterList.getCharacterList(message.split(".")[3].split(":")[1])) != null)
                            paramCharac = player.getCharacterById(CharacterList.getCharacterList(message.split(".")[3].split(":")[1]));
                    }
                    app.getPlayers()[0].getCardMainById(Integer.parseInt(message.split(".")[1])).afterExec(app.getPlayers()[0], this.jeu, paramCard, paramCharac);
                }
                ;
            }
            case "endRound" -> {
                app.getPlayers()[0].endRound(this.jeu, jeu.plt);
            }
            case "switch" -> {
                Character charac = app.getPlayers()[0].getCharacterById(CharacterList.getCharacterList(message.split(".")[1]));
                if (charac != null && charac != app.getPlayers()[0].getFront()) {

                }
            }
        }
    }

    /**
     * Envoie un message au serveur.
     */
    public void send(String message) {
        if (out != null) out.println(message);
    }

    /**
     * Ferme proprement la connexion.
     */
    public void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getPlayerID() {
        return playerID;
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }
}
