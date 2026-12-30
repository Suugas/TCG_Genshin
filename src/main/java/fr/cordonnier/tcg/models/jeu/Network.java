package fr.cordonnier.tcg.models.jeu;

import fr.cordonnier.tcg.views.CoopGameView;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.modelsBis.*;
import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.Deck;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.net.Socket;

public class Network {

    private final String        serverIp = "51.77.150.177";
    private final int           serverPort =  2230;
    private String              pseudo;
    private int                 idRoom;

    private Socket              socket;
    private PrintWriter         out;
    private BufferedReader      in;
    public GameEngine                 engine;
    private GameController      controller;
    private final App           app;
    private final boolean       gameMode;
    private Label               txt;
    private Stage               primaryStageRef;

    // ✅ Nouveau constructeur avec IP et port en paramètres
    public Network(App app, Stage primaryStage, Boolean gameMode, String pseudo, int idRoom) {
        this.app             = app;
        this.gameMode        = gameMode;
        this.primaryStageRef = primaryStage;
        this.pseudo          = pseudo;
        this.idRoom          = idRoom;

        txt = new Label("CONNEXION ...");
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

        Thread connectThread = new Thread(() -> {
            try {
                socket = new Socket(serverIp, serverPort);
                out    = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);
                in     = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // 🌟 LIGNE AJOUTÉE : On envoie la demande de connexion à la Room avec le pseudo
                out.println("JOIN:" + this.idRoom + ":" + this.pseudo);

                String welcome = in.readLine();

                // On vérifie si la room n'était pas pleine (Erreur potentielle)
                if (welcome != null && welcome.startsWith("ERROR:")) {
                    final String errorMsg = welcome.split(":")[1];
                    Platform.runLater(() -> {
                        txt.setText(errorMsg);
                        txt.setStyle("-fx-text-fill: red; -fx-font-size: 16px; -fx-font-weight: bold;");
                    });
                    disconnect();
                    return; // On arrête là
                }

                Platform.runLater(() -> {
                    txt.setText("En attente d'un autre joueur...");
                    startListening();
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

    private void handleMessage(String message) {
        System.out.println("[RÉSEAU] Message reçu : " + message);
        Command command = CommandCodec.decode(message);
        if (command instanceof StartGame start) startGame(start);
        else if (command != null && controller != null) controller.submit(command);
    }

    private void startGame(StartGame start) {
        // Si le pseudo désigné est le mien, je commence (index 0), sinon c'est l'autre (index 1).
        int whoStarts = start.starter().equals(this.pseudo) ? 0 : 1;
        txt.setText("Lancement...");
        txt.setStyle(
                "-fx-text-fill: green;" +
                        "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;"
        );
        GameEngine engine = new GameEngine(app, this);
        new CoopGameView(engine, primaryStageRef);
        this.controller = new GameController(engine);
        PauseTransition pause = new PauseTransition(Duration.millis(1000));
        pause.setOnFinished(e -> engine.start(whoStarts));
        pause.play();
    }

    public void send(String message) {
        if (out != null) out.println(message);
    }

    public void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getPlayerID()  { return pseudo; }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }
}