package fr.cordonnier.tcg;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import fr.cordonnier.tcg.loader.LoadCard;
import fr.cordonnier.tcg.loader.LoadCharacter;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.Character;
import fr.cordonnier.tcg.models.cards.*;

import fr.cordonnier.tcg.utils.*;
import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.MeshView;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.ScrollPane;
import javax.swing.event.ListDataEvent;

import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.scene.layout.FlowPane;
import javafx.util.Duration;
import javafx.scene.text.Text;
import org.jetbrains.annotations.NotNull;

public class App extends Application{
    private Stage primaryStage;
    private Scene menuScene, gameScene, deckScene, selectDeck;
    public Plateau plt;
    public StackPane gameWindow;

    public List<Card>[] listCards;
    public List<Character> listCharacs;
    public List<Deck> listDecks;

    // Attribut de Customisation
    private VBox deckVbox = new VBox();
    private HBox caracHbox = new HBox(50);
    private HBox cardHbox = new HBox(10);
    private VBox cardVbox = new VBox(10);
    private Label nomDeck = new Label();

    // Attribut de SelectDeck
    private VBox vBSelectDeck1, vBSelectDeck2;
    private Player p1, p2;

    // Attribut de Game
    public int gameState = 0;
    public boolean atk, skill, ult; // Ces 3 variables servent à savoir si une compétence est en cours d'utilisation
    public Skill skillSelected;
    public Player nextPlayer;
    public ParticleSystem particleSystem;
    public Region fog = new Region();
    public int nbRound = 1;
    public boolean entre2Tour = false;

    // Créer un bouton avec une image intégré
    private Button createImageButton(String texte, String imagePath) {
        Button btn = new Button(texte);

        // Charger l'image de fond du bouton
        Image img = new Image(getClass().getResourceAsStream(imagePath));
        BackgroundImage bImg = new BackgroundImage(img,
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(100, 100, true, true, false, true)); // Mode "Cover"
        btn.setBackground(new Background(bImg));

        // Style du texte
        btn.setStyle("-fx-font-size: 40px; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        return btn;
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;

        LoadCard loader = new LoadCard();
        LoadCharacter loaderCarac = new LoadCharacter();

        List<Card>[] listeDeCarte = loader.createCards();
        List<Character> catalogueCarac = loaderCarac.loadCharac();
        //
        List<Deck> listDeck = loader.loadDecks(catalogueCarac, listeDeCarte);

        this.listCards = listeDeCarte;
        this.listCharacs = catalogueCarac;
        this.listDecks = listDeck;

        showMenu();
    }

    // Montre le menu de lancement
    public void showMenu(){
        GridPane root = new GridPane();
        root.setAlignment(Pos.CENTER);

        // ajout des boutons Jouer est Customisation
        Button playButton = createImageButton("PLAY", "/images/backgrounds/Genshin-Impact-Genius-Invokation-TCG.jpg");
        Button custButton = createImageButton("CUSTOMISATION", "/images/backgrounds/engine_background.jpg");
        Button collButton = createImageButton("COLLECTION", "/images/backgrounds/coll_background.jpg");

        playButton.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        custButton.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        collButton.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50); // 50% de la largeur totale


        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50); // 50% de la largeur totale

        root.getColumnConstraints().addAll(col1, col2);

        // On crée une règle pour la première ligne (index 0)
        RowConstraints row0 = new RowConstraints();
        row0.setPercentHeight(50); // Prendra 100% de la hauteur du GridPane
        RowConstraints row1 = new RowConstraints();
        row1.setPercentHeight(50);

        // On applique ces règles au GridPane
        root.getRowConstraints().addAll(row0, row1);


        // effet de survole de custom
        custButton.setOnMouseEntered(e -> {
            custButton.setStyle("-fx-font-size: 60px; -fx-text-fill: gold; -fx-font-weight: bold;");
            col1.setPercentWidth(52);
            col2.setPercentWidth(48);
            row0.setPercentHeight(52);
            row1.setPercentHeight(48);
        });
        custButton.setOnMouseExited(e -> {
            custButton.setStyle("-fx-font-size: 40px; -fx-text-fill: white; -fx-font-weight: bold;");
            col1.setPercentWidth(50);
            col2.setPercentWidth(50);
            row0.setPercentHeight(50);
            row1.setPercentHeight(50);
        });

        // effet de survole de play
        playButton.setOnMouseEntered(e -> {
            playButton.setStyle("-fx-font-size: 100px; -fx-text-fill: gold; -fx-font-weight: bold;");
            col1.setPercentWidth(48);
            col2.setPercentWidth(52);
        });
        playButton.setOnMouseExited(e -> {
            playButton.setStyle("-fx-font-size: 40px; -fx-text-fill: white; -fx-font-weight: bold;");
            col1.setPercentWidth(50);
            col2.setPercentWidth(50);

        });

        // effet de survole de coll
        collButton.setOnMouseEntered(e -> {
            collButton.setStyle("-fx-font-size: 60px; -fx-text-fill: gold; -fx-font-weight: bold;");
            col1.setPercentWidth(52);
            col2.setPercentWidth(48);
            row0.setPercentHeight(48);
            row1.setPercentHeight(52);
        });
        collButton.setOnMouseExited(e -> {
            collButton.setStyle("-fx-font-size: 40px; -fx-text-fill: white; -fx-font-weight: bold;");
            col1.setPercentWidth(50);
            col2.setPercentWidth(50);
            row0.setPercentHeight(50);
            row1.setPercentHeight(50);
        });


        // ajout des action pour les bouton
        playButton.setOnAction(actionEvent -> showSelectDeck());
        custButton.setOnAction(actionEvent -> showCust());
        collButton.setOnAction(actionEvent -> showColl());

        /*
        // On lie la largeur des boutons à la taille de la case
        custButton.prefWidthProperty().bind(root.widthProperty().divide(2));
        playButton.prefWidthProperty().bind(root.widthProperty().divide(2));
        collButton.prefWidthProperty().bind(root.widthProperty().divide(2));
        */

        root.add(custButton, 0, 0);
        root.add(playButton, 1, 0, 1, 2);
        root.add(collButton, 0, 1);
        Scene menuScene = new Scene(root, 1200, 800);

        primaryStage.setScene(menuScene);
        primaryStage.show();
    }

    public void showSelectDeck(){
        Deck deck1 = listDecks.getFirst().clonerPourJoueur();
        Deck deck2 = listDecks.getFirst().clonerPourJoueur();
        this.p1 = new Player("Joueur 1", 8, deck1);
        this.p2 = new Player("Joueur 2", 8, deck2);

        GridPane grid = new GridPane();
        Region left = new Region();
        left.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        left.setStyle("-fx-background-color: blue;");
        Region right = new Region();
        right.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        right.setStyle("-fx-background-color: red;");

        grid.add(left, 0, 0, 1, 3);
        grid.add(right, 1, 0, 1, 3);

        ColumnConstraints col1 = new ColumnConstraints();
        ColumnConstraints col2 = new ColumnConstraints();
        col1.setPercentWidth(50);
        col2.setPercentWidth(50);

        RowConstraints row1 = new RowConstraints();
        RowConstraints row2 = new RowConstraints();
        RowConstraints row3 = new RowConstraints();
        row1.setPercentHeight(10);
        row2.setPercentHeight(70);
        row3.setPercentHeight(20);

        grid.getColumnConstraints().addAll(col1, col2);
        grid.getRowConstraints().addAll(row1, row2, row3);

        Label titre = new Label("Sélection des Decks");
        Label p1Name = new Label(p1.getName());
        Label p2Name = new Label(p2.getName());
        titre.setStyle("-fx-font-size: 100px; -fx-text-fill: White;");
        p1Name.setStyle("-fx-font-size: 75px; -fx-text-fill: White;");
        p2Name.setStyle("-fx-font-size: 75px; -fx-text-fill: White;");

        Button b1 = new Button("Selectionnez un deck");
        Button b2 = new Button("Selectionnez un deck");
        Button play = new Button("LANCER");

        vBSelectDeck1 = new VBox(20);
        vBSelectDeck2 = new VBox(20);

        b1.setOnAction(e -> {
            setSelectDeck(p1, b1);
        });
        b2.setOnAction(e -> {
            setSelectDeck(p2, b2);
        });
        play.setOnAction(e -> {
            showGame(p1, p2);
        });

        this.vBSelectDeck1.getChildren().addAll(p1Name, p1.getDeck().affichageDeck(), b1);
        this.vBSelectDeck2.getChildren().addAll(p2Name, p2.getDeck().affichageDeck(), b2);
        System.out.println(p1.getDeck());
        System.out.println(p2.getDeck());
        grid.add(titre, 0, 0, 2, 1);
        grid.add(this.vBSelectDeck1, 0, 1);
        grid.add(this.vBSelectDeck2, 1, 1);
        grid.add(play, 0, 2, 2, 1);

        this.selectDeck = new Scene(grid, 1200, 800);
        primaryStage.setScene(selectDeck);
    }

    public void setSelectDeck(Player p, Button b){
        Stage popup = new Stage();
        popup.initOwner(primaryStage);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Sélection du deck pour " + p.getName());

        FlowPane catalogue = new FlowPane(200, 15);
        catalogue.setPadding(new Insets(20));
        catalogue.setPrefWrapLength(800);
        catalogue.setAlignment(Pos.CENTER);

        for (Deck d : this.listDecks) {
            VBox item = new VBox(5);
            item.setAlignment(Pos.CENTER);
            item.setCursor(Cursor.HAND);

            Node view = d.affichageDeck();
            Label lab1 = new Label(p1.getName());
            Label lab2 = new Label(p2.getName());
            lab1.setStyle("-fx-font-size: 75px; -fx-text-fill: White;");
            lab2.setStyle("-fx-font-size: 75px; -fx-text-fill: White;");

            item.setOnMouseClicked(e -> {
                Deck deckCopie = d.clonerPourJoueur();
                p.setDeck(deckCopie);
                p.creerPioche();
                if(p == p1) {
                    System.out.println(d + "\n" + p1.getDeck() + "\n###########################################");
                    this.vBSelectDeck1.getChildren().clear();
                    this.vBSelectDeck1.getChildren().addAll(lab1, p.getDeck().affichageDeck(), b);
                    popup.close();
                }else {
                    this.vBSelectDeck2.getChildren().clear();
                    this.vBSelectDeck2.getChildren().addAll(lab2, p.getDeck().affichageDeck(), b);
                    popup.close();
                }
            });

            item.getChildren().addAll(view, new Label(d.getName()));
            catalogue.getChildren().add(item);
        }

        ScrollPane scroll = new ScrollPane(catalogue);
        popup.setScene(new Scene(scroll, 850, 600));
        popup.show();
    }

    public void showGame(Player p1, Player p2){
        atk = false;
        skill = false;
        ult = false;
        nextPlayer = null;
        boolean condiNonFinJeu;
        fog.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        fog.setStyle("-fx-background-color: rgba(0,0,0,0.5)");
        fog.setVisible(false);

        p1.creerPioche();
        p2.creerPioche();

        this.plt = new Plateau(p1, p2, this);

        Pane particleLayer = new Pane();
        // TRÈS IMPORTANT : Rend le calque "fantôme" pour que la souris puisse cliquer au travers !
        particleLayer.setMouseTransparent(true);

        int[] resolution = {1080, 607};
        this.particleSystem = new ParticleSystem(particleLayer, resolution[0], resolution[1]);
        StackPane root = new StackPane(plt.grid, particleLayer, this.fog);
        this.gameWindow = root;
        plt.grid.setGridLinesVisible(true);
        root.setBackground(setBackgroundGame("/images/backgrounds/background.jpg"));

        plt.grid.minWidthProperty().bind(root.widthProperty());
        plt.grid.maxWidthProperty().bind(root.widthProperty());
        plt.grid.minHeightProperty().bind(root.heightProperty());
        plt.grid.maxHeightProperty().bind(root.heightProperty());

        this.gameScene = new Scene(root, resolution[0], resolution[1]);

        // #####################################
        primaryStage.setScene(gameScene);
        primaryStage.setFullScreen(true);
        primaryStage.show();

        ActionManager actionManager = new ActionManager();
        actionManager.ajouterAction(fin -> {
            setPlayerStart(fin);
        });

        actionManager.ajouterAction(fin -> {

            // --- 1. LES 3 CALQUES (Layers) ---
            GridPane layerUIBackground = new GridPane();
            Pane layerCartes = new Pane();
            GridPane layerDescriptions = new GridPane();

            RowConstraints row1 = new RowConstraints(); row1.setPercentHeight(50);
            RowConstraints row2 = new RowConstraints(); row2.setPercentHeight(50);
            ColumnConstraints col = new ColumnConstraints(); col.setPercentWidth(100); col.setHalignment(HPos.CENTER);

            for (GridPane gp : new GridPane[]{layerUIBackground, layerDescriptions}) {
                gp.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                gp.getRowConstraints().addAll(row1, row2);
                gp.getColumnConstraints().add(col);
                gp.setPickOnBounds(false);
            }
            layerCartes.setPickOnBounds(false);

            gameWindow.getChildren().addAll(layerUIBackground, layerCartes, layerDescriptions);

            int cartesAPiocher = 5;
            boolean[] joueursPrets = {false, false};
            int[] cartesARepiocher = {0, 0}; // Mémorise le nombre de cartes à repiocher par joueur

            for (int pIndex = 0; pIndex < plt.listPlayers.length; pIndex++) {
                Player p = plt.listPlayers[pIndex];
                final int indexJoueur = pIndex;

                List<Card> mainDeDepart = new ArrayList<>();
                List<Card> cartesADefausser = new ArrayList<>();
                List<ImageView> imagesCartes = new ArrayList<>();

                // --- INTERFACE DE DESCRIPTION (TON STYLE EXACT) ---
                Text title = new Text();
                Text texte = new Text();
                title.setStyle("-fx-fill: lightgray;-fx-font-size: 30;");
                texte.setStyle("-fx-fill: white;-fx-font-size: 20;");
                title.setWrappingWidth(270);
                texte.setWrappingWidth(270);

                VBox description = new VBox(5, title, texte);
                description.setAlignment(Pos.CENTER);
                description.setMaxSize(280, Region.USE_PREF_SIZE);
                description.setPadding(new Insets(10, 10, 10, 10));
                description.setStyle(
                        "-fx-background-color: rgba(42, 51, 58.6, 0.95);" +
                                "-fx-background-radius: 5%;" +
                                "-fx-border-color: gray; " +
                                "-fx-border-width: 1px; " +
                                "-fx-border-radius: 5%;"
                );
                description.setVisible(false);

                StackPane containerDesc = new StackPane(description);
                containerDesc.setPickOnBounds(false); // Laisse passer les clics autour de la bulle
                StackPane.setAlignment(description, Pos.TOP_LEFT);
                StackPane.setMargin(description, new Insets(80, 0, 20, 40));

                if (p == plt.listPlayers[0]) containerDesc.setRotate(180);
                layerDescriptions.add(containerDesc, 0, pIndex);

                // --- TITRE ET BOUTON ---
                Label labelTitre = new Label("Starting Hand");
                labelTitre.setStyle("-fx-font-size: 100;-fx-text-fill: white;");
                Button valid = new Button("Confirmer");

                VBox uiBox = new VBox(250, labelTitre, valid);
                uiBox.setAlignment(Pos.CENTER);
                uiBox.setOpacity(0);

                StackPane containerUI = new StackPane(uiBox);
                containerUI.setPickOnBounds(false);
                if (p == plt.listPlayers[0]) containerUI.setRotate(180);
                layerUIBackground.add(containerUI, 0, pIndex);

                // --- ANIMATION ET PLACEMENT DES CARTES ---
                for (int y = 0; y < cartesAPiocher; y++) {

                    // 🌟 LA SÉCURITÉ ANTI-CRASH EST ICI 🌟
                    if (p.getPioche().isEmpty()) {
                        System.err.println("⚠️ ALERTE : La pioche de " + p.getName() + " est vide ! Impossible de piocher.");
                        break; // On sort de la boucle immédiatement
                    }

                    int randomId = (int) (Math.random() * p.getPioche().size());
                    Card c = p.getPioche().remove(randomId);
                    mainDeDepart.add(c);

                    Node piocheNode = null;
                    String id = (p == plt.listPlayers[0]) ? "PIOCHE_J1" : "PIOCHE_J2";
                    for (Node n : plt.grid.getChildren()) { if (id.equals(n.getId())) { piocheNode = n; break; } }
                    if (piocheNode == null) continue;

                    double[] start = plt.getPos(piocheNode);
                    ImageView fausseCarte = new ImageView(ImageCache.getImage("/images/cards/verso_card.png"));
                    fausseCarte.setFitWidth(133);
                    fausseCarte.setPreserveRatio(true);
                    fausseCarte.setManaged(false);

                    // Origine de départ de la carte
                    double startX = start[0] - 50;
                    double startY = start[1] - 70;
                    fausseCarte.setLayoutX(startX);
                    fausseCarte.setLayoutY(startY);

                    layerCartes.getChildren().add(fausseCarte);
                    imagesCartes.add(fausseCarte);

                    // 🌟 CALCUL DU CENTRAGE MATHÉMATIQUE PARFAIT 🌟
                    double w = plt.grid.getWidth();
                    double h = plt.grid.getHeight();
                    double spacing = 150;
                    double cardWidth = 133;
                    double cardHeight = 186; // Hauteur approximative de la carte en jeu

                    // X : (Milieu écran) - (Moitié du bloc des 5 cartes) - (Moitié d'une carte pour centrer son image)
                    double firstCardX = (w / 2) - (((cartesAPiocher - 1) * spacing) / 2.0) - (cardWidth / 2.0);
                    double targetX = firstCardX + (y * spacing);

                    // Y : (Milieu du camp: 25% ou 75%) - (Moitié de la carte)
                    double targetY = (p == plt.listPlayers[0]) ? (h * 0.25) - (cardHeight / 2.0) - 70 : (h * 0.75) - (cardHeight / 2.0) + 25;

                    TranslateTransition fly = new TranslateTransition(Duration.millis(300), fausseCarte);
                    fly.setDelay(Duration.millis(y * 100));
                    fly.setToX(targetX - startX);
                    fly.setToY(targetY - startY);

                    ScaleTransition flipOut = new ScaleTransition(Duration.millis(150), fausseCarte);
                    flipOut.setToX(0);
                    flipOut.setOnFinished(ev -> {
                        StackPane vueCarte = c.copier().affichageCardJeu(p, plt, this);

                        // 🌟 SCÈNE FANTÔME TRANSPARENTE 🌟
                        javafx.scene.Scene dummyScene = new javafx.scene.Scene(vueCarte);
                        dummyScene.setFill(Color.TRANSPARENT);

                        vueCarte.applyCss();
                        vueCarte.layout();

                        SnapshotParameters params = new SnapshotParameters();
                        params.setFill(Color.TRANSPARENT);
                        fausseCarte.setImage(vueCarte.snapshot(params, null));

                        if (p == plt.listPlayers[0]) fausseCarte.setRotate(180);

                        // --- 🌟 INTERACTION AU CLIC (Défausse + Description) ---
                        fausseCarte.setOnMouseClicked(event -> {
                            if (!cartesADefausser.contains(c)) {
                                if (cartesADefausser.size() < 5) {
                                    fausseCarte.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0.8, 0, 0);");
                                    fausseCarte.setTranslateY(fausseCarte.getTranslateY() - 20);
                                    cartesADefausser.add(c);
                                }
                            } else {
                                fausseCarte.setStyle("");
                                fausseCarte.setTranslateY(fausseCarte.getTranslateY() + 20);
                                cartesADefausser.remove(c);
                            }

                            // Affiche la description de LA carte cliquée, uniquement pour CE joueur
                            title.setText(c.getName());
                            texte.setText(c.description);
                            description.setVisible(true);
                        });
                    });

                    ScaleTransition flipIn = new ScaleTransition(Duration.millis(150), fausseCarte);
                    flipIn.setToX(1);

                    new SequentialTransition(fly, flipOut, flipIn).play();

                    if (y == cartesAPiocher - 1) {
                        fly.setOnFinished(done -> {
                            FadeTransition showUI = new FadeTransition(Duration.millis(500), uiBox);
                            showUI.setToValue(1.0); showUI.play();
                        });
                    }
                }

                // --- VALIDATION SYNCHRONISÉE ---
                valid.setOnAction(ev -> {
                    valid.setDisable(true);
                    valid.setText("En attente de l'adversaire...");
                    labelTitre.setOpacity(0.3);
                    description.setVisible(false); // On cache la bulle quand on a validé

                    // 1. Remettre les cartes défaussées dans la pioche
                    p.getPioche().addAll(cartesADefausser);

                    // 2. Ne garder que les cartes non défaussées
                    mainDeDepart.removeAll(cartesADefausser);
                    p.getMain().addAll(mainDeDepart);

                    // 3. Mémoriser combien de cartes ce joueur devra repiocher
                    cartesARepiocher[indexJoueur] = cartesADefausser.size();

                    // 4. Nettoyer l'affichage
                    for(ImageView img : imagesCartes) layerCartes.getChildren().remove(img);
                    joueursPrets[indexJoueur] = true;

                    // --- QUAND LES DEUX JOUEURS ONT VALIDÉ ---
                    if (joueursPrets[0] && joueursPrets[1]) {
                        gameWindow.getChildren().removeAll(layerUIBackground, layerCartes, layerDescriptions);
                        fog.setVisible(false);

                        // On met à jour sans provoquer le crash de DicePool
                        plt.updateMain(this);

                        int[] valideFinPioche = {0};
                        Runnable testFinPioche = () -> {
                            if (valideFinPioche[0] == 0) valideFinPioche[0]++;
                            else fin.run();
                        };

                        // 🌟 REPIOCHE DYNAMIQUE AVEC ANIMATION 🌟
                        if (cartesARepiocher[0] > 0) {
                            plt.listPlayers[0].piocherCard(cartesARepiocher[0], plt, this, testFinPioche);
                        }else testFinPioche.run();
                        if (cartesARepiocher[1] > 0) {
                            plt.listPlayers[1].piocherCard(cartesARepiocher[1], plt, this, testFinPioche);
                        }else testFinPioche.run();
                    }
                });
            }
        });

        actionManager.jouerProchaineAction(() -> {
            PauseTransition pauseDemarrage = new PauseTransition(Duration.seconds(
                    Announcer.getAnnouncer(Announcer.SELECT_PHASE, this, null)
            ));
            pauseDemarrage.setOnFinished(e -> {
                plt.updateCharac(this, () -> {});
                gameState = 0;
                for (Player p : plt.listPlayers) p.skillState = 0;
            });
            pauseDemarrage.play();
        });
    }

    public void setPlayerStart(Runnable fin){

        ImageView bordpiece = new ImageView(ImageCache.getImage("/images/coin/bord.png"));
        bordpiece.setId("Coin");
        gameWindow.getChildren().add(bordpiece);
        StackPane.setAlignment(bordpiece, Pos.CENTER);

        plt.disableCharac(this);
        this.fog.setVisible(true);

        RotateTransition rotate1 = new RotateTransition(Duration.millis(300), bordpiece);
        rotate1.setByAngle(180);

        ActionManager pieceRotation = new ActionManager();
        Random rd = new Random();
        int nbDeTour = 2 + rd.nextInt(6);

        for (int i=0; i< nbDeTour; i++){
            pieceRotation.ajouterAction(event -> {
                rotate1.play();
                System.out.println("nbDeTour: " + nbDeTour);
                PauseTransition pauseDemarrage = new PauseTransition(Duration.millis(300));
                pauseDemarrage.setOnFinished(e -> {
                    event.run();
                });
                pauseDemarrage.play();
            });
        }

        pieceRotation.jouerProchaineAction(() -> {
            int idPlayer = rd.nextInt(2);
            this.nextPlayer = plt.listPlayers[idPlayer];

            Label titre = new Label("You start first");
            titre.setStyle(
                    "-fx-text-fill: white;" +
                            "-fx-font-size: 50;" +
                            "-fx-font-weight: bold;"
            );

            gameWindow.getChildren().add(titre);
            if (plt.isPlayer1(nextPlayer)) {
                titre.setRotate(180);
                StackPane.setAlignment(titre, Pos.BOTTOM_CENTER);
                StackPane.setMargin(titre, new Insets(0, 0, 150, 0));
            }else {
                StackPane.setAlignment(titre, Pos.TOP_CENTER);
                StackPane.setMargin(titre, new Insets(150, 0, 0, 0));
            }
            bordpiece.setImage(ImageCache.getImage("/images/coin/coin_" + idPlayer + ".png"));
            PauseTransition pauseDemarrage = new PauseTransition(Duration.millis(300*nbDeTour));
            pauseDemarrage.setOnFinished(e -> {
                gameWindow.getChildren().remove(bordpiece);
                gameWindow.getChildren().remove(titre);
                fin.run();
            });
            pauseDemarrage.play();
        });
    }

    public void rollPhase(Runnable finAction){
        ActionManager actions = new ActionManager();
        actions.ajouterAction(fin -> {
            PauseTransition pauseDemarrage = new PauseTransition(Duration.seconds(Announcer.getAnnouncer(Announcer.ROLL_PHASE, this, null)));
            pauseDemarrage.setOnFinished(e -> fin.run());
            pauseDemarrage.play();
        });
        actions.ajouterAction(fin -> {

            Group monde3D = new Group();
            AmbientLight lumiereAmbiante = new AmbientLight(Color.rgb(180, 180, 180));
            PointLight spot = new PointLight(Color.WHITE);
            spot.setTranslateZ(-500);
            spot.setTranslateY(-200);
            monde3D.getChildren().addAll(lumiereAmbiante, spot);

            SubScene vue3D = new SubScene(monde3D, plt.grid.getWidth(), plt.grid.getHeight(), true, SceneAntialiasing.BALANCED);
            vue3D.setFill(Color.TRANSPARENT);

            PerspectiveCamera camera = new PerspectiveCamera(true);
            camera.setTranslateZ(-1400);
            camera.setNearClip(0.1);
            camera.setFarClip(3000.0);
            vue3D.setCamera(camera);

            Pane layerUI = new Pane();
            layerUI.setPickOnBounds(false);

            gameWindow.getChildren().addAll(vue3D, layerUI);
            fog.setVisible(true);

            int nombreDes = 8;
            boolean[] relanceFaite = {false, false};

            // ✅ Une liste par joueur pour éviter les décalages d'index
            List<List<Dice>> desParJoueur = new ArrayList<>();
            desParJoueur.add(new ArrayList<>());
            desParJoueur.add(new ArrayList<>());

            DropShadow effetSelection = new DropShadow(BlurType.THREE_PASS_BOX, Color.GOLD, 30, 0.6, 0, 0);

            for (int pIndex = 0; pIndex < plt.listPlayers.length; pIndex++) {
                Player p = plt.listPlayers[pIndex];
                final int indexJoueur = pIndex;
                boolean estJoueur1 = (pIndex == 0);
                final List<Dice> desDeceJoueur = desParJoueur.get(pIndex); // ✅ liste propre à ce joueur

                List<Dice> desDuJoueur = new ArrayList<>();

                double w = plt.grid.getWidth();
                double h = plt.grid.getHeight();

                Button btnConfirmer = new Button("Garder ces dés");
                btnConfirmer.setStyle("-fx-font-size: 20px; -fx-padding: 10 30; -fx-background-color: #4CAF50; -fx-text-fill: white; -fx-border-radius: 5;");
                btnConfirmer.setOpacity(0);
                btnConfirmer.setDisable(true);
                btnConfirmer.setLayoutX(w / 2 - 100);
                btnConfirmer.setLayoutY(estJoueur1 ? 50 : h - 100);
                if (estJoueur1) btnConfirmer.setRotate(180);
                layerUI.getChildren().add(btnConfirmer);

                int nbGarantis = p.guaranteedDices.size();
                int nbALancer = nombreDes - nbGarantis;
                int[] desArrivés = {0};

                // --- PHASE 1 : Dés garantis ---
                for (int i = 0; i < nbGarantis; i++) {
                    Dice de = new Dice(p.guaranteedDices.get(i).getFace());
                    de.preparerVue3D(estJoueur1);
                    desDuJoueur.add(de);
                    desDeceJoueur.add(de);
                    monde3D.getChildren().add(de.getVue3D());

                    int colonne = i % 4;
                    int ligne = i / 4;
                    double baseX = (colonne - 1.5) * 200;
                    double baseY = estJoueur1 ? -160 + (ligne * 85) : 80 + (ligne * 85);
                    de.getVue3D().setTranslateX(baseX);
                    de.getVue3D().setTranslateY(baseY);
                    de.setRotationToFace(); // ✅ affiche la bonne face sans animation
                    ((PhongMaterial) de.getVue3D().getMaterial()).setDiffuseColor(Color.CYAN);
                    System.out.println("Dé garanti → face: " + de.getFace());
                }
                p.guaranteedDices.clear();

                // --- PHASE 2 : Dés aléatoires ---
                for (int i = nbGarantis; i < nombreDes; i++) {
                    Dice de = new Dice(Dice.lancer());
                    de.preparerVue3D(estJoueur1);
                    desDuJoueur.add(de);
                    desDeceJoueur.add(de); // ✅
                    monde3D.getChildren().add(de.getVue3D());

                    double startX = estJoueur1 ? -(w / 2) - 400 : (w / 2) + 400;
                    double startY = estJoueur1 ? -(h / 2) - 400 : (h / 2) + 400;
                    startX += (Math.random() - 0.5) * 150;
                    startY += (Math.random() - 0.5) * 150;

                    int colonne = i % 4;
                    int ligne = i / 4;
                    double baseX = (colonne - 1.5) * 200;
                    double baseY = estJoueur1 ? -160 + (ligne * 85) : 80 + (ligne * 85);
                    double targetX = baseX + (Math.random() - 0.5) * 60;
                    double targetY = baseY + (Math.random() - 0.5) * 60;

                    de.lancerDeAnimation(startX, startY, targetX, targetY, () -> {
                        MeshView model = de.getVue3D();
                        PhongMaterial materielDe = (PhongMaterial) model.getMaterial();

                        model.setOnMouseClicked(event -> {
                            if (relanceFaite[indexJoueur]) return;
                            de.isClicked = !de.isClicked;
                            if (de.isClicked) materielDe.setDiffuseColor(Color.rgb(200, 100, 100));
                            else materielDe.setDiffuseColor(Color.WHITE);
                        });

                        desArrivés[0]++;
                        if (desArrivés[0] == nbALancer) {
                            btnConfirmer.setOpacity(1);
                            btnConfirmer.setDisable(false);
                        }
                    });
                }

                if (nbALancer == 0) {
                    btnConfirmer.setOpacity(1);
                    btnConfirmer.setDisable(false);
                }

                // --- LOGIQUE DE RELANCE ET VALIDATION ---
                btnConfirmer.setOnAction(ev -> {
                    btnConfirmer.setDisable(true);
                    btnConfirmer.setText("Prêt !");

                    int desARelancer = 0;
                    for (Dice d : desDuJoueur) {
                        if (d.isClicked) desARelancer++;
                    }

                    if (desARelancer > 0) {
                        final int totalRebonds = desARelancer;
                        int[] rebondsFinis = {0};

                        for (Dice d : desDuJoueur) {
                            if (d.isClicked) {
                                ((PhongMaterial) d.getVue3D().getMaterial()).setDiffuseColor(Color.WHITE);
                                d.relancerDeAnimation(() -> {
                                    rebondsFinis[0]++;
                                    if (rebondsFinis[0] == totalRebonds) {
                                        // ✅ relanceFaite mis à true APRÈS la fin de l'animation
                                        relanceFaite[indexJoueur] = true;
                                        verifierFinPhase(relanceFaite, desParJoueur, plt, vue3D, layerUI, fog, fin);
                                    }
                                });
                                d.isClicked = false;
                            }
                        }
                    } else {
                        relanceFaite[indexJoueur] = true;
                        verifierFinPhase(relanceFaite, desParJoueur, plt, vue3D, layerUI, fog, fin);
                    }
                });
            }
        });

        actions.jouerProchaineAction(() -> {
            PauseTransition pause = new PauseTransition();
            pause.setDuration(Duration.seconds(Announcer.getAnnouncer(Announcer.ACTION_PHASE, this, null)));
            pause.setOnFinished(ev -> {
                ActionManager actionSupport = new ActionManager();

                for (Player p : plt.listPlayers) {
                    final Player joueur = p;

                    actionSupport.ajouterAction(fin -> {
                        int[] duree = {0};

                        SupportCard paimon = joueur.getSupportCard(4005);
                        if (paimon != null) {
                            paimon.nouveauTour(joueur, this, () -> {});
                            plt.updatePool(joueur, this);
                            plt.updateSupp(this, joueur);
                            duree[0] += 500;
                        }
                        SupportCard liuSu = joueur.getSupportCard(4006);
                        if (liuSu != null) {
                            liuSu.nouveauTour(joueur, this, () -> {});
                            plt.updatePool(joueur, this);
                            plt.updateSupp(this, joueur);
                            duree[0] += 500;
                        }
                        SupportCard liben = joueur.getSupportCard(4007);
                        if (liben != null && liben.status >= 3) {
                            joueur.getPool().getPool().add(new Dice(Element.OMNI));
                            joueur.getPool().getPool().add(new Dice(Element.OMNI));
                            plt.updatePool(joueur, this);
                            joueur.removeSupportCard(liben);
                            plt.updateSupp(this, joueur);
                            joueur.piocherCard(2, plt, this, () -> joueur.defausser(List.of(liben), this));
                            duree[0] += 2000;
                        }
                        SupportCard timmie = joueur.getSupportCard(4008);
                        if (timmie != null && timmie.status >= 3) {
                            joueur.getPool().getPool().add(new Dice(Element.OMNI));
                            plt.updatePool(joueur, this);
                            joueur.removeSupportCard(timmie);
                            plt.updateSupp(this, joueur);
                            joueur.piocherCard(1, plt, this, () -> joueur.defausser(List.of(timmie), this));
                            duree[0] += 2000;
                        }

                        PauseTransition pauseSupport = new PauseTransition(Duration.millis(duree[0]));
                        pauseSupport.setOnFinished(event -> fin.run());
                        pauseSupport.play();
                    });
                }

                actionSupport.jouerProchaineAction(() -> {
                    if (nextPlayer == null) return;

                    Announcer.getAnnouncer(Announcer.TURN, this, nextPlayer);
                    gameState = 1;
                    nextPlayer.playing = true;
                    nextPlayer.skillState = 1;
                    nextPlayer = null;

                    plt.updateSablier(this);
                    plt.updatePlat(this);
                    plt.updateMain(this);
                    if (finAction != null) finAction.run();
                });
            });
            pause.play();
        });
    }

    private void verifierFinPhase(boolean[] relanceFaite, List<List<Dice>> desParJoueur, Plateau plt, SubScene vue3D, Pane layerUI, Node fog, Runnable fin) {
        if (relanceFaite[0] && relanceFaite[1]) {
            plt.listPlayers[0].getPool().setPool(desParJoueur.get(0));
            plt.listPlayers[1].getPool().setPool(desParJoueur.get(1));

            // ✅ Debug — à supprimer une fois vérifié
            System.out.println("Pool P1: " + plt.listPlayers[0].getPool().toString());
            System.out.println("Pool P2: " + plt.listPlayers[1].getPool().toString());

            gameWindow.getChildren().removeAll(vue3D, layerUI);
            fog.setVisible(false);
            plt.updatePlat(this);
            fin.run();
        }
    }

    public boolean isAddable(Card c, Deck deck) {
        return getAddableMessage(c, deck) == null;
    }

    public String getAddableMessage(Card c, Deck deck) {
        switch (c.getId()) {
            case 3034 -> {
                int nbCryo = 0;
                for (Character charac : deck.getCarac()) {
                    if (charac != null && charac.getElement() == Element.CRYO) nbCryo++;
                }
                if (nbCryo < 2) return "You need at least 2 Cryo characters in your deck.";
                return null;
            }
            // ✅ Prophecy of Submersion — nécessite Mona
            case 2008 -> {
                for (Character charac : deck.getCarac()) {
                    if (charac != null && charac.getId() == CharacterList.MONA) return null;
                }
                return "You need Mona in your deck.";
            }
            default -> { return null; }
        }
    }

    public void animerLancerDes(Player p) {
        Stage popup = new Stage();
        popup.initOwner(primaryStage);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Lancer de dés - " + p.getName());

        FlowPane dicePane = new FlowPane(20, 20);
        dicePane.setAlignment(Pos.CENTER);
        dicePane.setPadding(new Insets(30));
        dicePane.setStyle("-fx-background-color: #1a1a1a;"); // Fond sombre

        // On récupère le nombre de dés (par exemple 8)
        int nbDes = 8;
        ImageView[] views = new ImageView[nbDes];

        // Initialisation des ImageView avec une face par défaut
        for (int i = 0; i < nbDes; i++) {
            views[i] = new ImageView();
            views[i].setFitWidth(80);
            views[i].setPreserveRatio(true);
            views[i].setCursor(Cursor.HAND);
            dicePane.getChildren().add(views[i]);
        }
        DicePool dP = new DicePool(nbDes);

        // --- LA LOGIQUE DE L'ANIMATION ---
        int nombreDeChangements = 5; // Combien de fois le dé change de face

        Timeline timeline = new Timeline();

        for (int i = 0; i < nombreDeChangements; i++) {
            // On crée une image (KeyFrame) toutes les 0.5 secondes
            KeyFrame frame = new KeyFrame(Duration.seconds(i * 0.5), event -> {
                dP.lancerDices();
                for(int j=0; j<views.length; j++){
                    // On choisit une face aléatoire (1 à 8 pour tes dés)
                    views[j].setImage(dP.getPool().get(j).affichageDice().getImage());
                }
            });
            timeline.getKeyFrames().add(frame);
        }

        // Action à la fin de l'animation
        timeline.setOnFinished(e -> {
            // Ici, on pourrait appeler la vraie méthode de ton modèle
            // p.lancerPool();

            Button btnOk = new Button("Accepter");
            btnOk.setOnAction(a -> {
                popup.close();
                if (p == this.p1){
                    p1.setPool(dP.getPool());
                    // 🌟 ON LAISSE LE PLATEAU FAIRE SON TRAVAIL !
                    plt.updatePool(p1, App.this);
                    animerLancerDes(this.p2);
                }else{
                    p2.setPool(dP.getPool());
                    // 🌟 PAREIL ICI
                    plt.updatePool(p2, App.this);
                }
            });
            dicePane.getChildren().add(btnOk);
        });
        if (p == plt.listPlayers[0]) dicePane.setRotate(180);
        Scene scene = new Scene(dicePane, 500, 400);
        popup.setScene(scene);
        popup.show();

        timeline.play(); // On lance l'animation
    }

    public void displayDiceSelector(Player p, List<Cost> costs, boolean conso, Runnable action){
        plt.removeIndicEquipement(p);
        plt.removeIndic3000(p);
        // cache les interfaces
        p.skillState = 0;
        p.selectedDices.clear(); // On vide la sélection
        plt.disablePlat(this);
        DicePool.resetDices(p.getPool().getPool());

        double largeur = 216;                                               // largeur de la fenêtre
        FlowPane dices = p.getPool().displayPoolForSelector(p, largeur, costs);    // l'affichage des dés

        // Bouton de fermeture
        Label outButtom = new Label(">");
        outButtom.setStyle("-fx-background-color: yellow; -fx-border-color: black; -fx-font-size: 15px");
        outButtom.setCursor(Cursor.HAND);
        StackPane.setAlignment(outButtom, Pos.CENTER_LEFT);
        outButtom.setOnMouseClicked(event -> {
            p.skillState = 1;
            this.gameWindow.getChildren().removeIf(node -> "selectDice".equals(node.getId()));
            fog.setVisible(false);
            plt.updatePlat(this); // Pour réafficher les skills si besoin
        });

        // Bouton Valider
        Button validerBtn = new Button("Valider ma sélection");
        StackPane.setAlignment(validerBtn, Pos.BOTTOM_CENTER);
        validerBtn.setOnAction(e -> {
            // 1. Ici, tu pourras appeler ta méthode pour vérifier si p.selectedDices correspond à coutAttendu
            // Pour l'exemple, on va dire que c'est toujours valide si le joueur a sélectionné le bon nombre de dés

            if (DicePool.rechercherDices(costs, p.selectedDices, p) != null) { // Remplace par ta vraie fonction de vérification

                // 2. C'est valide ! On retire les dés sélectionnés de la vraie Pool du joueur
                if (conso) p.getPool().getPool().removeAll(p.selectedDices);
                else p.convertirDiceVoulu(plt, p.selectedDices, this);
                p.selectedDices.clear();

                // 3. On ferme la fenêtre
                p.skillState = 1;
                this.gameWindow.getChildren().removeIf(node -> "selectDice".equals(node.getId()));
                fog.setVisible(false);
                plt.updatePlat(this);
                // 4. LA MAGIE EST ICI : On lance l'action qui était en attente !
                action.run();

            } else {
                System.out.println("Sélection invalide !"); // Tu pourras faire trembler la fenêtre en rouge ici
            }
        });

        // définition du PlaceHolder
        Region placeholder = new Region();
        placeholder.setMaxSize(largeur, Double.MAX_VALUE);
        placeholder.setPrefSize(largeur, Double.MAX_VALUE);
        placeholder.setStyle("-fx-background-color: rgba(200, 140, 86, 0.75);");

        StackPane window = new StackPane(placeholder, dices, outButtom, validerBtn);
        dices.setAlignment(Pos.CENTER);
        window.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        window.setMaxWidth(largeur);
        window.setId("selectDice");
        StackPane.setMargin(window, new Insets(plt.grid.getMaxHeight()/5, 0, plt.grid.getMinHeight()/5, 0));
        StackPane.setAlignment(window, Pos.CENTER_RIGHT);
        this.gameWindow.getChildren().add( window);
        fog.setVisible(true);
    }

    public void displayCardSelector(Player p, List<Card> cartes, int nbCads, String titre){
        plt.disablePlat(this);
        plt.disableCharac(this);

        List<Card> cardclicked = new ArrayList<>();
        StackPane res = new StackPane();

        // 1.DESCRIPTION
        // texte
        Text title = new Text();
        Text texte = new Text();
        title.setStyle(
                "-fx-fill: lightgray;" +
                "-fx-font-size: 30;");
        texte.setStyle(
                "-fx-fill: white;" +
                "-fx-font-size: 20;");
        title.setWrappingWidth(270);
        texte.setWrappingWidth(270);
        // box
        VBox description = new VBox(5, title, texte);
        description.setAlignment(Pos.CENTER);
        description.setMaxSize(280, Region.USE_PREF_SIZE);
        description.setPadding(new Insets(10, 10, 10, 10));
        StackPane.setAlignment(description, Pos.TOP_LEFT);
        StackPane.setMargin(description, new Insets(80, 0, 20, 40));
        description.setStyle(
                "-fx-background-color: rgba(42, 51, 58.6, 0.95);" +
                        "-fx-background-radius: 5%;" +
                        "-fx-border-color: gray; " +
                        "-fx-border-width: 1px; " +
                        "-fx-border-radius: 5%;");
        description.setVisible(false);

        // 2.TETE
        Label text = new Label(titre);
        text.setStyle(
                "-fx-font-size: 100;" +
                "-fx-text-fill: white;");

        // 3.BOUTON DE CONFIRMATION
        Button valid = new Button("Confirmer");
        valid.setOnAction(e -> {
            p.getMain().addAll(cardclicked);
            gameWindow.getChildren().remove(res);
            fog.setVisible(false);

            if (p.getSupportCard(4003) != null) {
                p.getSupportCard(4003).nouveauTour(p, this, ()->{});
            }

            plt.updatePlat(this);
            plt.updateCharac(this, () -> {});
        });

        // 4.CARTES
        HBox cartesBox = new HBox((plt.grid.getWidth() - cartes.size()*cartes.getFirst().affichageInGame.getWidth() - plt.grid.getWidth()*2/5)/(cartes.size()+2));
        VBox boxPrincipal = new VBox(80, text, cartesBox, valid);
        boxPrincipal.setAlignment(Pos.CENTER);
        cartesBox.setAlignment(Pos.CENTER);
        StackPane.setAlignment(boxPrincipal, Pos.CENTER);
        for(Card c : cartes){
            StackPane card = new StackPane(c.copier().affichageCard());
            card.setOnMouseClicked(event -> {
                if (!cardclicked.contains(c) && cardclicked.size()<nbCads) {
                    card.setStyle("-fx-effect: dropshadow(three-pass-box, gold, 3, 1.0, 0, 0);");
                    cardclicked.add(c);
                }else {
                    card.setStyle("");
                    cardclicked.remove(c);
                }
                // Description de la carte
                title.setText(c.getName());
                texte.setText(c.description);
                description.setVisible(true);
            });
            cartesBox.getChildren().add(card);
        }

        res.getChildren().addAll(boxPrincipal, description);
        res.setAlignment(Pos.CENTER);
        res.prefWidthProperty().bind(gameWindow.widthProperty());
        res.prefHeightProperty().bind(gameWindow.heightProperty());
        res.setId("cardSelector");
        if (p == p1) res.setRotate(180);

        gameWindow.getChildren().add(res);
        fog.setVisible(true);
    }

    public void displayCharacterSelector(Player p, Runnable finAction){
        Announcer.getAnnouncer(Announcer.CHOOSING_CHARAC_IF_DEAD, this, p);
        p.getFront().setFront(false);
        System.out.println("Front ? : " + p.getFront() == null);
        plt.updateCharac(this, finAction);
    }

    public void lancerPhaseFin() {
        System.out.println("--- FIN DE MANCHE ---");
        if (testFin()) return;

        // ✅ Liben — on stocke les dés restants avant de vider les pools
        for (Player p : plt.listPlayers) {
            SupportCard liben = p.getSupportCard(4007);
            if (liben != null) {
                liben.collecterDes(p);
            }
        }
        p1.setPool(new DicePool(0).getPool());
        p2.setPool(new DicePool(0).getPool());

        ActionManager manager = new ActionManager();

        manager.ajouterAction(fin -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(
                    Announcer.getAnnouncer(Announcer.END_PHASE, this, null)));
            pause.setOnFinished(end -> {
                gameState = 2;
                fin.run();
            });
            pause.play();
        });

        manager.ajouterAction(fin -> {
            p1.finManche(plt, this, () -> {
                p2.finManche(plt, this, () -> {
                    plt.updateSumm(this, p1);
                    plt.updateSupp(this, p1);
                    plt.updateSumm(this, p2);
                    plt.updateSupp(this, p2);

                    if (p1 == nextPlayer) {
                        p1.playing = true; p1.skillState = 1;
                        p2.playing = false; p2.skillState = 0;
                    } else {
                        p1.playing = false; p1.skillState = 0;
                        p2.playing = true; p2.skillState = 1;
                    }

                    gameState = 1;
                    p1.setPool(new DicePool(0).getPool());
                    p2.setPool(new DicePool(0).getPool());
                    plt.updatePool(p1, this);
                    plt.updatePool(p2, this);
                    plt.updateCharac(this, () -> {});
                    nbRound++;
                    fin.run();
                });
            });
        });

        manager.ajouterAction(fin -> {
            int[] nbPlayerFinit = {0};
            Runnable verifFin = () -> {
                if (nbPlayerFinit[0] == 0) nbPlayerFinit[0]++;
                else fin.run();
            };
            for (Player pl : plt.listPlayers) {
                int i = Math.min(2, 10 - pl.getMain().size());
                if (i > 0) pl.piocherCard(i, plt, this, verifFin);
                else verifFin.run();
            }
        });

        manager.ajouterAction(fin -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(
                    Announcer.getAnnouncer(Announcer.START_ROUND, this, plt.getPlayingPlayer())));
            pause.setOnFinished(end -> fin.run());
            pause.play();
        });

        // ✅ rollPhase en dernier avec setFinTour dans son callback
        manager.jouerProchaineAction(() -> {
            rollPhase(() -> {
                p1.setFinTour(false);
                p2.setFinTour(false);
            });
        });
    }

    public boolean testFin(){
        if (!p1.teamIsAlive()) {
            lancerEcranFin(plt);
            return true;
        }else if (!p2.teamIsAlive()){
            lancerEcranFin(plt);
            return true;
        }
        return false;
    }

    public void lancerEcranFin(Plateau plt){
        Label fin = new Label("FIN");
        fin.setAlignment(Pos.CENTER);
        fin.setStyle("-fx-text-fill: Red;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 500px;");

        plt.grid.add(fin,0,0, 5, 4);
        Timeline timeline = new Timeline();
        KeyFrame frame = new KeyFrame(Duration.seconds(2), event -> {
        });
        timeline.getKeyFrames().add(frame);
        timeline.setOnFinished(e -> {
            showMenu();
        });
        timeline.play();
    }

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

    //############################ Customisation ##############################
    public void showCust() {
        GridPane grid = new GridPane();
        grid.setBackground(setBackgroundGame("/images/backgrounds/Fungus_Mechanicus_Board.png"));

        // 1. On définit les colonnes (25% / 75%)
        ColumnConstraints col0 = new ColumnConstraints();
        col0.setPercentWidth(25);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(75);
        grid.getColumnConstraints().addAll(col0, col1);

        // 2. Préparation du ScrollPane (Centre droit)
        // On met cardVbox dedans UNE SEULE FOIS
        ScrollPane scroll = new ScrollPane(this.cardVbox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        // 3. Bouton Retour (Haut gauche)
        Button back = new Button("Retour");
        back.setOnAction(e -> {
            for(Deck d: this.listDecks) d.saveDeck();
            this.cardVbox.getChildren().clear();
            this.caracHbox.getChildren().clear();
            this.nomDeck = new Label();

            showMenu();
        });
        back.setStyle("-fx-font-size: 15px; -fx-text-fill: black");
        back.setOnMouseEntered(mouseEvent -> back.setStyle("-fx-font-size: 20px; -fx-text-fill: gold"));
        back.setOnMouseExited(mouseEvent -> back.setStyle("-fx-font-size: 15px; -fx-text-fill: black"));

        // 4. Titre (Haut droit)
        Label titre = new Label("DECKS");
        titre.setStyle("-fx-font-size: 30px; -fx-text-fill: black;");

        // 5. Mise à jour de la liste des decks à gauche
        updateDeckList(this.deckVbox);

        // 6. ON AJOUTE TOUT AU GRID (Une seule fois par élément !)
        grid.add(back, 0, 0);           // Col 0, Row 0
        grid.add(this.deckVbox, 0, 1);  // Col 0, Row 1

        grid.add(titre, 1, 0);          // Col 1, Row 0
        grid.add(this.nomDeck, 1, 1);
        grid.add(this.caracHbox, 1, 2); // Col 1, Row 1 (Tes 3 persos)
        grid.add(scroll, 1, 3);         // Col 1, Row 2 (Le reste des cartes via Scroll)

        Scene deckScene = new Scene(grid, 1200, 800);
        primaryStage.setScene(deckScene);
        primaryStage.show();
    }

    /**
     * Création du menu de sélection des decks
     * @param container
     */
    public void updateDeckList(VBox container) {
        container.getChildren().clear(); // On vide la liste actuelle

        for (Deck d : this.listDecks) {
            // Création du bouton avec le nom du deck
            Button deckBtn = new Button(d.getName());
            deckBtn.setMaxWidth(Double.MAX_VALUE);

            // --- L'ACTION DU BOUTON ---
            deckBtn.setOnAction(e -> {
                rafraichirInterfaceDeck(d); // Méthode qui affiche les cartes du deck cliqué
            });

            container.getChildren().add(deckBtn);
        }
    }

    private Node creerVuePersonnage(Character p, int index, Deck deckActu) {
        VBox container = new VBox(5);
        container.setAlignment(Pos.CENTER);
        container.setCursor(Cursor.HAND); // On indique que c'est cliquable

        String path = "/images/cards/characters/" + p.getId() + "_character_card.png";
        var stream = getClass().getResourceAsStream(path);

        if (stream == null) {
            Region placeholder = new Region();
            placeholder.setPrefSize(150, 200);
            placeholder.setStyle("-fx-background-color: gray; -fx-border-color: red;");
            container.getChildren().add(placeholder);
        } else {
            ImageView iv = new ImageView(new Image(stream));
            iv.setFitWidth(150);
            iv.setPreserveRatio(true);
            container.getChildren().add(iv);
        }

        Label labelNom = new Label(p.getName());
        labelNom.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        container.getChildren().add(labelNom);

        // ACTION : Au clic, on ouvre les détails du personnage
        container.setOnMouseClicked(e -> {
            afficherDetailsPersonnage(p, index, deckActu);
        });

        return container;
    }

    // On ajoute 'int index' et 'Deck deckActu' en paramètres
    private Node creerVueCarte(Card c, int index, Deck deckActu) {
        String path = "/images/cards/cards/" + c.getId() + "_Card.jpg";
        var stream = getClass().getResourceAsStream(path);

        if (stream == null) {
            System.err.println("Fichier manquant : " + path);
            return new Label("[Image " + c.getId() + "]");
        }

        Image img = new Image(stream); // On définit l'image ici
        ImageView iv = new ImageView(img);
        iv.setFitWidth(100);
        iv.setPreserveRatio(true);
        iv.setCursor(Cursor.HAND);

        iv.setOnMouseClicked(e -> {
            // Ces variables sont maintenant accessibles
            afficherDetailsCarte(c, index, deckActu);
        });

        return iv;
    }

    private void afficherDetailsPersonnage(Character p, int index, Deck deckActu) {
        Stage popup = new Stage();
        popup.initOwner(primaryStage);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Détails : " + p.getName());

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #2c3e50;"); // Un fond sombre pour faire ressortir l'image

        // 1. L'IMAGE EN GROS
        String path = "/images/cards/characters/" + p.getId() + "_character_card.png";
        Image img = new Image(getClass().getResourceAsStream(path));
        ImageView bigView = new ImageView(img);
        bigView.setFitWidth(350); // Taille augmentée
        bigView.setPreserveRatio(true);

        // 2. LES INFOS
        Label info = new Label(p.getName() + " - " + p.getElement());
        info.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        Label stats = new Label("PV Max : " + p.getMaxHp() + " | Arme : " + p.getArme());
        stats.setStyle("-fx-text-fill: #ecf0f1; -fx-font-size: 16px;");

        // 3. LE BOUTON CHANGER
        Button btnChanger = new Button("Changer ce personnage");
        btnChanger.setPrefWidth(200);
        btnChanger.setOnAction(e -> {
            popup.close();
            ouvrirSelectionNouveauPerso(index, deckActu);
        });

        layout.getChildren().addAll(p.affichageCard(), info, stats, btnChanger);

        Scene scene = new Scene(layout);
        popup.setScene(scene);
        popup.show();
    }

    private void afficherDetailsCarte(Card c, int index, Deck deckActu) {
        Stage popup = new Stage();
        popup.initOwner(primaryStage);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Détails : " + c.getName());

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #2c3e50;");

        // L'IMAGE EN GROS
        String path = "/images/cards/cards/" + c.getId() + "_Card.jpg";
        Image img = new Image(getClass().getResourceAsStream(path));
        ImageView bigView = new ImageView(img);
        bigView.setFitWidth(300);
        bigView.setPreserveRatio(true);

        Label nameLabel = new Label(c.getName());
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");

        Button btnChanger = new Button("Remplacer la carte");
        btnChanger.setOnAction(e -> {
            popup.close();
            ouvrirSelectionNouvelleCarte(index, deckActu);
        });

        layout.getChildren().addAll(bigView, nameLabel, btnChanger);
        popup.setScene(new Scene(layout));
        popup.show();
    }

    private void ouvrirSelectionNouvelleCarte(int indexDansDeck, Deck deckActu) {
        Stage selectionStage = new Stage();
        selectionStage.initModality(Modality.APPLICATION_MODAL);

        ScrollPane scroll = new ScrollPane();
        FlowPane catalogue = new FlowPane(10, 10);
        catalogue.setPadding(new Insets(15));
        catalogue.setPrefWrapLength(600);

        // On parcourt toutes les cartes chargées au démarrage (listCards)
        for (List<Card> categorie : listCards) {
            for (Card nouvelleCarte : categorie) {
                if (nouvelleCarte.drawable) {
                    var stream = getClass().getResourceAsStream("/images/cards/cards/" + nouvelleCarte.getId() + "_Card.jpg");

                    if (stream != null) {
                        ImageView view = new ImageView(new Image(stream));
                        view.setFitWidth(100);
                        view.setPreserveRatio(true);
                        view.setCursor(Cursor.HAND);

                        view.setOnMouseClicked(e -> {
                            if (deckContientCarte(deckActu, nouvelleCarte.getId()) && nouvelleCarte.getId() != 0) {
                                System.out.println("Carte déjà présente dans le deck !");
                            } else {
                                String message = getAddableMessage(nouvelleCarte, deckActu);
                                if (message != null) {
                                    // ✅ Affichage du message d'erreur
                                    Label msgLabel = new Label(message);
                                    msgLabel.setStyle(
                                            "-fx-background-color: rgba(0,0,0,0.8);" +
                                                    "-fx-text-fill: red;" +
                                                    "-fx-font-size: 16px;" +
                                                    "-fx-font-weight: bold;" +
                                                    "-fx-padding: 10 20;" +
                                                    "-fx-background-radius: 5;"
                                    );
                                    StackPane overlay = (StackPane) selectionStage.getScene().getRoot();
                                    overlay.getChildren().add(msgLabel);

                                    PauseTransition pause = new PauseTransition(Duration.seconds(2));
                                    pause.setOnFinished(ev -> overlay.getChildren().remove(msgLabel));
                                    pause.play();
                                } else {
                                    deckActu.ajouterCard(nouvelleCarte.getId(), indexDansDeck, listCards);
                                    selectionStage.close();
                                    rafraichirInterfaceDeck(deckActu);
                                }
                            }
                        });
                        catalogue.getChildren().add(view);
                    }
                }
            }
        }

        Button btnRetour = new Button("Retour");
        btnRetour.setOnAction(e -> selectionStage.close());

        VBox mainLayout = new VBox(10, catalogue, btnRetour);
        scroll.setContent(mainLayout);

        StackPane root = new StackPane(scroll);

        selectionStage.setScene(new Scene(root, 650, 500));
        selectionStage.show();
    }

    private void ouvrirSelectionNouveauPerso(int indexDansDeck, Deck deckActu) {
        Stage selectionStage = new Stage();
        selectionStage.initModality(Modality.APPLICATION_MODAL);

        FlowPane catalogue = new FlowPane(15, 15);
        catalogue.setPadding(new Insets(20));
        catalogue.setPrefWrapLength(800);

        for (Character nouveauPerso : this.listCharacs) {
                VBox item = new VBox(5);
                item.setAlignment(Pos.CENTER);
                item.setCursor(Cursor.HAND);

                ImageView view = new ImageView(new Image(getClass().getResourceAsStream("/images/cards/characters/" + nouveauPerso.getId() + "_character_card.png")));
                view.setFitWidth(120);
                view.setPreserveRatio(true);

                item.setOnMouseClicked(e -> {
                    // VERIFICATION : Le perso est-il déjà dans le deck ?
                    if (deckContientPerso(deckActu, nouveauPerso.getId()) && !(nouveauPerso.getId() == CharacterList.EXEMPLE)) {
                        System.out.println("Personnage déjà présent !");
                    } else {
                        // REMPLACEMENT (Ta méthode ajouterCharacter de Deck.java)
                        deckActu.ajouterCharacter(nouveauPerso.getId(), indexDansDeck, this.listCharacs);
                        deckActu.saveDeck(); // Sauvegarde automatique
                        selectionStage.close();
                        rafraichirInterfaceDeck(deckActu);
                    }
                });

                item.getChildren().addAll(view, new Label(nouveauPerso.getName()));
                catalogue.getChildren().add(item);
        }

        ScrollPane scroll = new ScrollPane(catalogue);
        selectionStage.setScene(new Scene(scroll, 850, 600));
        selectionStage.show();
    }

    // Vérifier si le perso est déjà là
    private boolean deckContientPerso(Deck deck, CharacterList id) {
        for (Character c : deck.getCarac()) {
            if (c != null && c.getId() == id) return true;
        }
        return false;
    }

    // Méthode utilitaire pour vérifier l'unicité
    private boolean deckContientCarte(Deck deck, int cardId) {
        for (Card c : deck.getCards()) {
            if (c != null && c.getId() == cardId && !(c instanceof EventCard) && !(c instanceof SupportCard) && !(c instanceof EquipementCard)) return true;
        }
        return false;
    }

    /**
     * Affichage des cartes du deck
     * @param deckActu
     */
    private void rafraichirInterfaceDeck(Deck deckActu) {
        if (deckActu == null) return;

        // 1. Nettoyage des zones
        caracHbox.getChildren().clear();
        cardVbox.getChildren().clear();

        // 2. Remplissage des Personnages (caracHbox)
        // On utilise une boucle for classique pour avoir l'index 'i'
        Character[] persosDuDeck = deckActu.getCarac();
        for (int i = 0; i < persosDuDeck.length; i++) {
            if (persosDuDeck[i] != null) {
                // On passe i et deckActu à creerVuePersonnage
                Node vuePerso = creerVuePersonnage(persosDuDeck[i], i, deckActu);
                caracHbox.getChildren().add(vuePerso);
            }
        }

        // 3. Remplissage des Cartes d'action
        HBox ligneActuelle = new HBox(10);
        cardVbox.getChildren().add(ligneActuelle);

        Card[] cartes = deckActu.getCards();
        for (int i = 0; i < cartes.length; i++) {
            if (cartes[i] != null) {
                if (i > 0 && i % 5 == 0) {
                    ligneActuelle = new HBox(10);
                    cardVbox.getChildren().add(ligneActuelle);
                }
                // On passe aussi i et deckActu ici pour les cartes
                Node vueCarte = creerVueCarte(cartes[i], i, deckActu);
                ligneActuelle.getChildren().add(vueCarte);
            }
        }
        this.nomDeck = new Label(deckActu.getName());
    }
    //#########################################################################

    public void showColl(){

    }

    public int trouverPlayerJouant(Player[] p){
        for(int i=0; i<p.length; i++){
            if (p[i].isPlaying()) return i;
        }
        return -1;
    }

    public Card getCardByID(int id){
        for(List<Card> lC: listCards){
            for (Card c: lC){
                if(c.getId() == id) return c;
            }
        }
        return null;
    }

    public static void main(String[] args) throws Exception {

        launch(args);

        // Character
        LoadCharacter loaderCarac = new LoadCharacter();
        List<Character> listeCarac = loaderCarac.loadCharac();

        // Cartes
        LoadCard loaderCard = new LoadCard();
        List<Card>[] listeCartes = loaderCard.createCards();

        System.setProperty("javafx.sg.warn", "false");
        App part = new App();
    }
}




