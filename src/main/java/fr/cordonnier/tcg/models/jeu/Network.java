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

    private final String        serverIp = "51.77.150.177";
    private final int           serverPort =  2230;
    private String              pseudo;
    private int                 idRoom;

    private Socket              socket;
    private PrintWriter         out;
    private BufferedReader      in;
    private Jeu                 jeu;
    private final App           app;
    private final boolean       gameMode;
    private Label               txt;
    private Stage               primaryStageRef;

    // ✅ Nouveau constructeur avec IP et port en paramètres
    public Network(App app, Stage primaryStage, Boolean gameMode, String pseudo, int idRoom)
    {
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
                    txt.setText("En attente d'un autre joueur...\nID de la room : " + this.idRoom);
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

    private void startListening()
    {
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

    private void handleMessage(String message)
    {
        System.out.println("[RÉSEAU] Message reçu : " + message);
        String[] parts = message.split("\\.");

        switch (parts[0]) {
            case "skill" -> {
                if (app.getPlayers()[0].getFront().getSkillById(parts[1]) != null) {
                    Character c = app.getPlayers()[1].getFront();
                    c.getSkillById(parts[1]).lancerSkill(c, app.getPlayers()[0], this.jeu);
                }
            }
            case "card" -> {
                if (jeu.getCardFrom(jeu.getCollectionCards(), Integer.parseInt(parts[1])) != null)
                {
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

                    if (jeu.gameState == 0) {
                        // --- SÉLECTION INITIALE (T0) ---
                        charac.front = true; // Instantané !

                        Platform.runLater(() -> {
                            jeu.plt.updateCharac(jeu, () -> {});
                            jeu.plt.updatePlat(jeu);
                            // On demande à l'arbitre si on peut commencer
                            ((JeuCoop)jeu).checkBothPlayersReady();
                        });

                    } else {
                        // --- CHANGEMENT EN PLEINE PARTIE (Mid-game) ---
                        app.getPlayers()[0].effectuerSwitch(jeu, charac, () ->
                                app.getPlayers()[0].switchFront(charac, jeu)
                        );
                        Platform.runLater(() -> {
                            jeu.plt.updateCharac(jeu, () -> {});
                            jeu.plt.updatePlat(jeu);
                        });
                    }
                }
            }
            case "over" -> app.getPlayers()[0].over = true;
            case "start" -> {
                String starterPseudo = parts[1];
                int whoStarts = starterPseudo.equals(this.pseudo) ? 0 : 1;

                // 1. Initialiser le jeu AVANT d'envoyer le deck
                this.jeu = new JeuCoop(app, primaryStageRef, this);
                ((JeuCoop) jeu).setIdStartPlayer(whoStarts);

                // 2. Envoyer le deck
                this.send("deck." + app.getPlayers()[1].getDeck().toString()); // A VERIFIE
            }
            case "deck" -> {
                // Si jeu est toujours null, on ne peut rien faire
                if (this.jeu == null) return;

                Character[] characs = new Character[3];
                Card[] cards = new Card[30];

                // 1. Utiliser le Catalogue de l'App pour cloner les vrais personnages
                String[] characNames = parts[1].split(":");
                for (int i = 0; i < characs.length; i++) {
                    CharacterList id = CharacterList.getCharacterList(parts[1].split(":")[i]);
                    characs[i] = Character.getCharacter(id);

                    // ✅ Vérification cruciale pour éviter le NullPointerException
                    if (characs[i] == null) {
                        System.err.println("Le personnage " + id + " n'est pas dans le switch de Character.getCharacter !");
                    }
                }

                // 2. Cartes
                String[] cardIds = parts[2].split(":");
                for (int i = 0; i < cards.length; i++) {
                    cards[i] = app.getCardByID(Integer.parseInt(cardIds[i])).copier();
                }

                jeu.p1.setDeck(new Deck(characs, cards));

                // 3. Lancer le jeu
                Platform.runLater(() -> this.jeu.launch());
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

    public String getPlayerID()  { return pseudo; }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }
}