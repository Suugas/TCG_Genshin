package fr.cordonnier.tcg.models.jeu;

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

    private final String        serverIp;   // ✅ plus de static final
    private final int           serverPort;

    private Socket              socket;
    private PrintWriter         out;
    private BufferedReader      in;
    private Jeu                 jeu;
    private volatile int        playerID = 0;
    private final App           app;
    private final boolean       gameMode;
    private Label               txt;
    private Stage               primaryStageRef;

    // ✅ Nouveau constructeur avec IP et port en paramètres
    public Network(App app, Stage primaryStage, Boolean gameMode, String serverIp, int serverPort) {
        this.app             = app;
        this.gameMode        = gameMode;
        this.primaryStageRef = primaryStage;
        this.serverIp        = serverIp;
        this.serverPort      = serverPort;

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
                socket = new Socket(serverIp, serverPort); // ✅ utilise les champs
                out    = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);
                in     = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                String welcome = in.readLine();
                if (welcome != null && welcome.startsWith("PLAYER_ID:")) {
                    playerID = Integer.parseInt(welcome.split(":")[1].trim());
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
        String[] parts = message.split("\\.");

        switch (parts[0]) {
            case "skill" -> {
                if (app.getPlayers()[0].getFront().getData().getSkillById(parts[1]) != null) {
                    Character c = app.getPlayers()[1].getFront();
                    c.getData().getSkillById(parts[1]).lancerSkill(c, app.getPlayers()[0], this.jeu);
                }
            }
            case "card" -> {
                if (jeu.getCardFrom(jeu.getCollectionCards(), Integer.parseInt(parts[1])) != null) {
                    Card paramCard = null;
                    if (!parts[2].split(":")[0].equals("null")) {
                        Player player = app.getPlayers()[Integer.parseInt(parts[2].split(":")[0])];
                        switch (parts[2].split(":")[1]) {
                            case "main" -> paramCard = player.getCardMainById(Integer.parseInt(parts[2].split(":")[2]));
                            case "summ" -> paramCard = player.getCardSummById(Integer.parseInt(parts[2].split(":")[2]));
                            case "supp" -> paramCard = player.getCardSuppById(Integer.parseInt(parts[2].split(":")[2]));
                        }
                    }
                    Character paramCharac = null;
                    if (!parts[3].split(":")[0].equals("null")) {
                        Player player = app.getPlayers()[Integer.parseInt(parts[3].split(":")[0])];
                        if (player.getCharacterById(CharacterList.getCharacterList(parts[3].split(":")[1])) != null)
                            paramCharac = player.getCharacterById(CharacterList.getCharacterList(parts[3].split(":")[1]));
                    }
                    jeu.getCardFrom(jeu.getCollectionCards(), Integer.parseInt(parts[1])).copier()
                            .afterExec(app.getPlayers()[0], this.jeu, paramCard, paramCharac).run();
                }
            }
            case "endRound" -> app.getPlayers()[0].endRound(this.jeu, jeu.plt);
            case "switch" -> {
                Character charac = app.getPlayers()[0].getCharacterById(
                        CharacterList.getCharacterList(parts[1]));
                if (charac != null && charac != app.getPlayers()[0].getFront()) {
                    app.getPlayers()[0].effectuerSwitch(jeu, charac, () ->
                            app.getPlayers()[0].switchFront(charac, jeu)
                    );
                    if (app.getPlayers()[1].getFront() != null && jeu.gameState == 0) {
                        ActionManager actionManager = new ActionManager();
                        actionManager.ajouterAction(fin -> {
                            PauseTransition pauseDemarrage = new PauseTransition(
                                    Duration.seconds(Announcer.getAnnouncer(
                                            Announcer.START_ROUND, jeu, jeu.plt.getPlayingPlayer())));
                            pauseDemarrage.setOnFinished(e -> fin.run());
                            pauseDemarrage.play();
                        });
                        actionManager.jouerProchaineAction(() -> jeu.rollPhase(() -> {}));
                    }
                }
            }
            case "over" -> app.getPlayers()[0].over = true;
            case "start" -> {
                int whoStarts = Integer.parseInt(parts[1]);
                txt.setText("Lancement...");
                txt.setStyle(
                        "-fx-text-fill: green;" +
                                "-fx-font-size: 24px;" +
                                "-fx-font-weight: bold;"
                );
                PauseTransition pause = new PauseTransition(Duration.millis(1000));
                pause.setOnFinished(e -> {
                    this.jeu = new JeuCoop(app, primaryStageRef, this);
                    ((JeuCoop) jeu).setIdStartPlayer(whoStarts);
                    jeu.sendToNet(jeu.p2.getDeck().toString());
                    this.jeu.launch();
                });
                pause.play();
            }
            case "deck" -> {
                Character[] characs = new  Character[3];
                Card[]  cards = new Card[30];
                for (int i = 0; i < characs.length; i++)
                    characs[i] = new Character(jeu.getApp().getCharacByID(CharacterList.getCharacterList(parts[1].split(":")[i])));
                for (int i = 0; i < cards.length; i++)
                    cards[i] = jeu.getApp().getCardByID(Integer.parseInt(parts[2].split(":")[i])).copier();
                jeu.p1.setDeck(new Deck(characs, cards));
            }
        }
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

    public int getPlayerID()  { return playerID; }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }
}