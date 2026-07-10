package fr.cordonnier.tcg.models.jeu;

import com.sun.glass.ui.Screen;
import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.plateau.PlateauCoop;
import fr.cordonnier.tcg.models.plateau.PlateauLocal;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import fr.cordonnier.tcg.utils.ImageCache;
import fr.cordonnier.tcg.utils.ParticleSystem;
import javafx.animation.*;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.*;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.MeshView;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class JeuCoop extends Jeu {
    private Network network;
    private int idStartPlayer;
    public Rectangle2D rec;

    public JeuCoop(App app, Stage primaryStage, Network network) {
        super(app, primaryStage);
        this.plt = new PlateauCoop(p1, p2, this);
        this.network = network;

        Pane particleLayer = new Pane();
        // TRÈS IMPORTANT : Rend le calque "fantôme" pour que la souris puisse cliquer au travers !
        particleLayer.setMouseTransparent(true);

        this.rec = javafx.stage.Screen.getPrimary().getBounds();

        javafx.scene.image.Image bgImage = ImageCache.getImage("/images/backgrounds/monstadt_background_tcg.png");
        ImageView bg = new ImageView(bgImage);
        bg.setPreserveRatio(true);

        this.particleSystem = new ParticleSystem(particleLayer, rec.getWidth(), rec.getHeight());
        StackPane root = new StackPane(bg, plt.grid, particleLayer, this.fog);

        // Comportement "cover naturel" : taille 1:1 sauf si l'écran est plus grand que l'image
        root.widthProperty().addListener((obs, oldVal, newVal) -> updateBg(bg, bgImage, root));
        root.heightProperty().addListener((obs, oldVal, newVal) -> updateBg(bg, bgImage, root));

        // Clip pour masquer ce qui dépasse
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.widthProperty().bind(root.widthProperty());
        clip.heightProperty().bind(root.heightProperty());
        root.setClip(clip);
        this.gameWindow = root;
        plt.grid.setGridLinesVisible(true);

        plt.grid.minWidthProperty().bind(root.widthProperty());
        plt.grid.maxWidthProperty().bind(root.widthProperty());
        plt.grid.minHeightProperty().bind(root.heightProperty());
        plt.grid.maxHeightProperty().bind(root.heightProperty());

        // Colonnes 2, 3, 4 : largeur fixée proportionnellement à la hauteur
        ColumnConstraints col1 = plt.grid.getColumnConstraints().get(0);
        ColumnConstraints col2 = plt.grid.getColumnConstraints().get(1);
        ColumnConstraints col3 = plt.grid.getColumnConstraints().get(2);
        ColumnConstraints col4 = plt.grid.getColumnConstraints().get(3);
        ColumnConstraints col5 = plt.grid.getColumnConstraints().get(4);
        col1.setPercentWidth(-1);
        col2.setPercentWidth(-1);
        col3.setPercentWidth(-1);
        col4.setPercentWidth(-1);
        col5.setPercentWidth(-1);
        root.heightProperty().addListener((obs, oldVal, newVal) -> {
            double h = newVal.doubleValue();

            // Col 2
            col1.setPrefWidth(rec.getWidth()*0.15);

            // Col 2
            col2.setPrefWidth(rec.getWidth()*0.2);
            col2.setMaxWidth(h * 0.30);

            // Col 3
            col3.setPrefWidth(rec.getWidth()*0.3);
            col3.setMaxWidth(h * 0.60);

            // Col 4
            col4.setPrefWidth(rec.getWidth()*0.2);
            col4.setMaxWidth(h * 0.30);

            // Col 5
            col5.setPrefWidth(rec.getWidth()*0.15);
        });

        this.gameScene = new Scene(root, rec.getWidth(), rec.getHeight());
    }

    private void updateBg(ImageView bg, Image bgImage, StackPane root) {
        double scaleW = root.getWidth()  / bgImage.getWidth();
        double scaleH = root.getHeight() / bgImage.getHeight();
        // Taille naturelle (1:1) sauf si l'écran est plus grand que l'image
        double scale  = Math.max(Math.max(scaleW, scaleH), 0.8);
        bg.setFitWidth(bgImage.getWidth()  * scale);
        bg.setFitHeight(bgImage.getHeight() * scale);
    }

    // /////////////////////////////////////////
    // Méthodes
    // /////////////////////////////////////////

    @Override
    public void launch()
    {
        getPrimaryStage().setScene(gameScene);
        //getPrimaryStage().setFullScreen(true);
        getPrimaryStage().show();

        ActionManager actionManager = new ActionManager();
        actionManager.ajouterAction(fin -> {
            setPlayerStart(fin);
        });

        actionManager.ajouterAction(fin -> {

            // --- 1. LES 3 CALQUES ---
            GridPane layerUIBackground = new GridPane();
            Pane layerCartes = new Pane();
            GridPane layerDescriptions = new GridPane();

            RowConstraints row1 = new RowConstraints(); row1.setPercentHeight(50);
            RowConstraints row2 = new RowConstraints(); row2.setPercentHeight(50);
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(100); col.setHalignment(HPos.CENTER);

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
            int[] cartesARepiocher = {0, 0};

            // ✅ J1 (REMOTE) — pas d'UI, on poll over
            Timeline pollRemote = new Timeline(
                    new KeyFrame(Duration.millis(200), e -> {
                        if (plt.listPlayers[0].over && !joueursPrets[0]) {
                            joueursPrets[0] = true;
                            // Si J2 a déjà validé, on déclenche la fin
                            if (joueursPrets[1]) {
                                finStartingHand(
                                        layerUIBackground, layerCartes, layerDescriptions,
                                        cartesARepiocher, fin
                                );
                            }
                        }
                    })
            );
            pollRemote.setCycleCount(Animation.INDEFINITE);
            pollRemote.play();

            // ✅ J2 (LOCAL) — UI complète, pIndex = 1
            Player p = plt.listPlayers[1];

            List<Card> mainDeDepart = new ArrayList<>();
            List<Card> cartesADefausser = new ArrayList<>();
            List<ImageView> imagesCartes = new ArrayList<>();

            // Description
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
                            "-fx-border-color: gray;" +
                            "-fx-border-width: 1px;" +
                            "-fx-border-radius: 5%;"
            );
            description.setVisible(false);

            StackPane containerDesc = new StackPane(description);
            containerDesc.setPickOnBounds(false);
            StackPane.setAlignment(description, Pos.TOP_LEFT);
            StackPane.setMargin(description, new Insets(80, 0, 20, 40));
            // ✅ J2 est en bas — pas de rotation
            layerDescriptions.add(containerDesc, 0, 1);

            // Titre et bouton
            Label labelTitre = new Label("Starting Hand");
            labelTitre.setStyle("-fx-font-size: 100;-fx-text-fill: white;");
            Button valid = new Button("Confirmer");

            VBox uiBox = new VBox(250, labelTitre, valid);
            uiBox.setAlignment(Pos.CENTER);
            uiBox.setOpacity(0);

            StackPane containerUI = new StackPane(uiBox);
            containerUI.setPickOnBounds(false);
            // ✅ J2 — pas de rotation
            layerUIBackground.add(containerUI, 0, 1);

            // Animation des cartes
            double w = plt.grid.getWidth();
            double h = plt.grid.getHeight();

            // HBox qui contiendra les cartes finales (position variable)
            HBox cardsHBox = new HBox(17);
            cardsHBox.setAlignment(Pos.CENTER);
            cardsHBox.setPickOnBounds(false);
            cardsHBox.setLayoutY(h * 0.75 - 93); // centré verticalement dans la moitié basse
            layerCartes.getChildren().add(cardsHBox);

            // On force le layout de la HBox pour que localToScene fonctionne
            cardsHBox.minWidthProperty().bind(layerCartes.widthProperty());

            int[] cartesArrivees = {0};

            for (int y = 0; y < cartesAPiocher; y++) {
                if (p.getPioche().isEmpty()) {
                    System.err.println("⚠️ La pioche de " + p.getName() + " est vide !");
                    break;
                }

                int randomId = (int) (Math.random() * p.getPioche().size());
                Card c = p.getPioche().remove(randomId);
                mainDeDepart.add(c);

                // Créer la vraie carte dans la HBox (invisible au départ)
                StackPane vueCarte = c.copier().affichageCardJeu(p, this);
                vueCarte.setOpacity(0);
                cardsHBox.getChildren().add(vueCarte);

                // Snapshot pour le fantôme
                javafx.scene.Scene dummyScene = new javafx.scene.Scene(new StackPane(c.copier().affichageCardJeu(p, this)));
                dummyScene.setFill(Color.TRANSPARENT);
                StackPane snapNode = (StackPane) dummyScene.getRoot();
                snapNode.applyCss();
                snapNode.layout();
                SnapshotParameters params = new SnapshotParameters();
                params.setFill(Color.TRANSPARENT);

                // Fantôme de vol
                ImageView fantome = new ImageView(ImageCache.getImage("/images/cards/verso_card.png"));
                fantome.setFitWidth(133);
                fantome.setPreserveRatio(true);
                fantome.setManaged(false);
                layerCartes.getChildren().add(fantome);
                imagesCartes.add(fantome);

                Node piocheNode = null;
                for (Node n : plt.grid.getChildren()) {
                    if ("PIOCHE_J2".equals(n.getId())) { piocheNode = n; break; }
                }
                if (piocheNode == null) continue;

                double[] startPos = plt.getPos(piocheNode);
                fantome.setLayoutX(startPos[0] - 50);
                fantome.setLayoutY(startPos[1] - 70);

                final int cardIndex = y;
                final StackPane carteFinale = vueCarte;

                // On attend que la HBox soit rendue pour lire la position cible
                PauseTransition waitLayout = new PauseTransition(Duration.millis(cardIndex * 100 + 50));
                waitLayout.setOnFinished(ev -> {
                    // Lire la position de la carte dans la HBox une fois layoutée
                    javafx.geometry.Bounds bounds = carteFinale.localToScene(carteFinale.getBoundsInLocal());
                    javafx.geometry.Bounds layerBounds = layerCartes.localToScene(layerCartes.getBoundsInLocal());
                    double targetX = bounds.getMinX() - layerBounds.getMinX() + bounds.getWidth() / 2 - 66;
                    double targetY = bounds.getMinY() - layerBounds.getMinY();

                    TranslateTransition fly = new TranslateTransition(Duration.millis(300), fantome);
                    fly.setToX(targetX - fantome.getLayoutX());
                    fly.setToY(targetY - fantome.getLayoutY());

                    ScaleTransition flipOut = new ScaleTransition(Duration.millis(150), fantome);
                    flipOut.setToX(0);
                    flipOut.setOnFinished(e2 -> {
                        fantome.setImage(snapNode.snapshot(params, null));
                    });

                    ScaleTransition flipIn = new ScaleTransition(Duration.millis(150), fantome);
                    flipIn.setToX(1);

                    SequentialTransition seq = new SequentialTransition(fly, flipOut, flipIn);
                    seq.setOnFinished(e2 -> {
                        // Carte finale visible, fantôme supprimé
                        carteFinale.setOpacity(1);
                        layerCartes.getChildren().remove(fantome);

                        // Clic sur la carte finale dans la HBox
                        carteFinale.setOnMouseClicked(event -> {
                            if (!cartesADefausser.contains(c)) {
                                if (cartesADefausser.size() < 5) {
                                    carteFinale.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0.8, 0, 0);");
                                    carteFinale.setTranslateY(-20);
                                    cartesADefausser.add(c);
                                }
                            } else {
                                carteFinale.setStyle("");
                                carteFinale.setTranslateY(0);
                                cartesADefausser.remove(c);
                            }
                            title.setText(c.getName());
                            texte.setText(c.description);
                            description.setVisible(true);
                        });

                        cartesArrivees[0]++;
                        if (cartesArrivees[0] == cartesAPiocher) {
                            FadeTransition showUI = new FadeTransition(Duration.millis(500), uiBox);
                            showUI.setToValue(1.0);
                            showUI.play();
                        }
                    });
                    seq.play();
                });
                waitLayout.play();
            }

            // Validation J2
            valid.setOnAction(ev -> {
                this.sendToNet("over");
                valid.setDisable(true);
                valid.setText("En attente de l'adversaire...");
                labelTitre.setOpacity(0.3);
                description.setVisible(false);

                p.getPioche().addAll(cartesADefausser);
                mainDeDepart.removeAll(cartesADefausser);
                p.getMain().addAll(mainDeDepart);

                cartesARepiocher[1] = cartesADefausser.size();

                layerCartes.getChildren().remove(cardsHBox);
                joueursPrets[1] = true;

                if (joueursPrets[0]) {
                    // J1 avait déjà validé — on peut continuer
                    pollRemote.stop();
                    finStartingHand(
                            layerUIBackground, layerCartes, layerDescriptions,
                            cartesARepiocher, fin
                    );
                }
                // sinon on attend le poll
            });
        });

        actionManager.jouerProchaineAction(() -> {
            PauseTransition pauseDemarrage = new PauseTransition(Duration.seconds(
                    Announcer.getAnnouncer(Announcer.SELECT_PHASE, this, null)
            ));
            pauseDemarrage.setOnFinished(e -> {
                plt.updateCharac(this, () -> {});
                gameState = 0;
                for (Player pl : plt.listPlayers) pl.skillState = 0;
            });
            pauseDemarrage.play();
        });
    }

    // ✅ Méthode utilitaire pour éviter la duplication entre le poll et la validation J2
    private void finStartingHand(
            GridPane layerUIBackground, Pane layerCartes,
            GridPane layerDescriptions, int[] cartesARepiocher, Runnable fin)
    {

        // ✅ Reset over du joueur distant
        plt.listPlayers[0].over = false;

        gameWindow.getChildren().removeAll(layerUIBackground, layerCartes, layerDescriptions);
        fog.setVisible(false);
        plt.updateMain(this);

        int[] valideFinPioche = {0};
        Runnable testFinPioche = () -> {
            if (valideFinPioche[0] == 0) valideFinPioche[0]++;
            else fin.run();
        };

        // ✅ Repioche uniquement pour J2 (J1 gère sa propre repioche côté distant)
        if (cartesARepiocher[1] > 0) {
            plt.listPlayers[1].piocherCard(cartesARepiocher[1], this, testFinPioche);
        } else testFinPioche.run();

        // On appelle quand même testFinPioche pour J1 (côté réseau)
        testFinPioche.run();
    }

    public void showGame(Stage primaryStage, Player p1, Player p2)
    {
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

        this.plt = new PlateauCoop(p1, p2, this);

        Pane particleLayer = new Pane();
        // TRÈS IMPORTANT : Rend le calque "fantôme" pour que la souris puisse cliquer au travers !
        particleLayer.setMouseTransparent(true);

        this.particleSystem = new ParticleSystem(particleLayer, rec.getWidth(), rec.getHeight());
        StackPane root = new StackPane(plt.grid, particleLayer, this.fog);
        this.gameWindow = root;
        plt.grid.setGridLinesVisible(true);
        root.setBackground(setBackgroundGame("/images/backgrounds/background.jpg"));

        plt.grid.minWidthProperty().bind(root.widthProperty());
        plt.grid.maxWidthProperty().bind(root.widthProperty());
        plt.grid.minHeightProperty().bind(root.heightProperty());
        plt.grid.maxHeightProperty().bind(root.heightProperty());

        this.gameScene = new Scene(root, rec.getWidth(), rec.getHeight());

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
                        StackPane vueCarte = c.copier().affichageCardJeu(p, this);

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
                            plt.listPlayers[0].piocherCard(cartesARepiocher[0], this, testFinPioche);
                        }else testFinPioche.run();
                        if (cartesARepiocher[1] > 0) {
                            plt.listPlayers[1].piocherCard(cartesARepiocher[1], this, testFinPioche);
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

    @Override
    public void rollPhase(Runnable finAction)
    {
        ActionManager actions = new ActionManager();
        actions.ajouterAction(fin -> {
            PauseTransition pauseDemarrage = new PauseTransition(
                    Duration.seconds(Announcer.getAnnouncer(Announcer.ROLL_PHASE, this, null)));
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

            List<List<Dice>> desParJoueur = new ArrayList<>();
            desParJoueur.add(new ArrayList<>()); // J1 remote — pas utilisé pour le pool
            desParJoueur.add(new ArrayList<>()); // J2 local

            // ✅ JOUEUR 1 (REMOTE)
            Timeline pollRemote = new Timeline();
            pollRemote.getKeyFrames().add(
                    new KeyFrame(Duration.millis(200), e -> {
                        if (plt.listPlayers[0].over && !relanceFaite[0]) {
                            relanceFaite[0] = true;
                            pollRemote.stop(); // ✅ On l'arrête proprement ICI, car J1 a fini !
                            verifierFinPhase(relanceFaite, desParJoueur, vue3D, layerUI, fog, fin);
                        }
                    })
            );
            pollRemote.setCycleCount(Animation.INDEFINITE);
            pollRemote.play();

            // ✅ JOUEUR 2 (LOCAL) — UI complète, pIndex = 1
            Player pLocal = plt.listPlayers[1];
            final List<Dice> desDeceJoueur = desParJoueur.get(1);
            List<Dice> desDuJoueur = new ArrayList<>();
            boolean estJoueur1 = false; // J2 = bas de l'écran

            double w = plt.grid.getWidth();
            double h = plt.grid.getHeight();

            Button btnConfirmer = new Button("Garder ces dés");
            btnConfirmer.setStyle("-fx-font-size: 20px; -fx-padding: 10 30; -fx-background-color: #4CAF50; -fx-text-fill: white; -fx-border-radius: 5;");
            btnConfirmer.setOpacity(0);
            btnConfirmer.setDisable(true);
            btnConfirmer.setLayoutX(w / 2 - 100);
            btnConfirmer.setLayoutY(h - 100);
            layerUI.getChildren().add(btnConfirmer);

            int nbGarantis = pLocal.guaranteedDices.size();
            int nbALancer = nombreDes - nbGarantis;
            int[] desArrivés = {0};

            // Phase 1 : dés garantis
            for (int i = 0; i < nbGarantis; i++) {
                Dice de = new Dice(pLocal.guaranteedDices.get(i).getFace());
                de.preparerVue3D(estJoueur1);
                desDuJoueur.add(de);
                desDeceJoueur.add(de);
                monde3D.getChildren().add(de.getVue3D());

                int colonne = i % 4;
                int ligne = i / 4;
                double baseX = (colonne - 1.5) * 200;
                double baseY = 80 + (ligne * 85);
                de.getVue3D().setTranslateX(baseX);
                de.getVue3D().setTranslateY(baseY);
                de.setRotationToFace();
                ((PhongMaterial) de.getVue3D().getMaterial()).setDiffuseColor(Color.CYAN);
            }
            pLocal.guaranteedDices.clear();

            // Phase 2 : dés aléatoires
            for (int i = nbGarantis; i < nombreDes; i++) {
                Dice de = new Dice(Dice.lancer());
                de.preparerVue3D(estJoueur1);
                desDuJoueur.add(de);
                desDeceJoueur.add(de);
                monde3D.getChildren().add(de.getVue3D());

                double startX = (w / 2) + 400 + (Math.random() - 0.5) * 150;
                double startY = (h / 2) + 400 + (Math.random() - 0.5) * 150;

                int colonne = i % 4;
                int ligne = i / 4;
                double baseX = (colonne - 1.5) * 200;
                double baseY = 80 + (ligne * 85);
                double targetX = baseX + (Math.random() - 0.5) * 60;
                double targetY = baseY + (Math.random() - 0.5) * 60;

                de.lancerDeAnimation(startX, startY, targetX, targetY, () -> {
                    MeshView model = de.getVue3D();
                    PhongMaterial materielDe = (PhongMaterial) model.getMaterial();

                    model.setOnMouseClicked(event -> {
                        if (relanceFaite[1]) return;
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

            // Validation J2
            btnConfirmer.setOnAction(ev -> {
                btnConfirmer.setDisable(true);
                btnConfirmer.setText("Prêt !");

                int desARelancer = 0;
                for (Dice d : desDuJoueur) if (d.isClicked) desARelancer++;

                if (desARelancer > 0) {
                    final int totalRebonds = desARelancer;
                    int[] rebondsFinis = {0};

                    for (Dice d : desDuJoueur) {
                        if (d.isClicked) {
                            ((PhongMaterial) d.getVue3D().getMaterial()).setDiffuseColor(Color.WHITE);
                            d.relancerDeAnimation(() -> {
                                rebondsFinis[0]++;
                                if (rebondsFinis[0] == totalRebonds) {
                                    relanceFaite[1] = true;
                                    // ❌ RETIRE pollRemote.stop(); ICI
                                    verifierFinPhase(relanceFaite, desParJoueur, vue3D, layerUI, fog, fin);
                                }
                            });
                            d.isClicked = false;
                        }
                    }
                } else {
                    relanceFaite[1] = true;
                    // ❌ RETIRE pollRemote.stop(); ICI
                    verifierFinPhase(relanceFaite, desParJoueur, vue3D, layerUI, fog, fin);
                }
            });
        });

        actions.jouerProchaineAction(() -> {
            // ✅ Reset de l'attribut over du joueur distant
            plt.listPlayers[0].over = false;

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
                            joueur.piocherCard(2, this, () -> joueur.defausser(List.of(liben), this));
                            duree[0] += 2000;
                        }
                        SupportCard timmie = joueur.getSupportCard(4008);
                        if (timmie != null && timmie.status >= 3) {
                            joueur.getPool().getPool().add(new Dice(Element.OMNI));
                            plt.updatePool(joueur, this);
                            joueur.removeSupportCard(timmie);
                            plt.updateSupp(this, joueur);
                            joueur.piocherCard(1, this, () -> joueur.defausser(List.of(timmie), this));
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

    @Override
    public void verifierFinPhase(boolean[] relanceFaite, List<List<Dice>> desParJoueur, SubScene vue3D, Pane layerUI, Node fog, Runnable fin)
    {
        if (relanceFaite[0] && relanceFaite[1]) {
            // ✅ J1 : pool déjà set via réseau — on ne l'écrase pas
            // ✅ J2 : on set son pool depuis ses dés locaux
            plt.listPlayers[1].getPool().setPool(desParJoueur.get(1));

            gameWindow.getChildren().removeAll(vue3D, layerUI);
            fog.setVisible(false);
            plt.updatePlat(this);
            fin.run();
        }
    }

    public void checkBothPlayersReady()
    {
        if (this.gameState == 0) {
            // Si les deux joueurs ont bien sélectionné leur personnage actif
            if (this.p1.getFront() != null && this.p2.getFront() != null) {
                lancerPhaseRollAutomatique();
            }
        }
    }

    public void displayDiceSelector(Player p, List<Cost> costs, boolean conso, Runnable action, Node description)
    {
        plt.removeIndicEquipement(p);
        plt.removeIndic3000(p);
        // cache les interfaces
        p.skillState = 0;
        p.selectedDices.clear(); // On vide la sélection
        plt.disablePlat(this);
        DicePool.resetDices(p.getPool().getPool());

        double largeur = 216;                                               // largeur de la fenêtre
        FlowPane dices = p.getPool().displayPoolForSelector(p, largeur, costs);    // l'affichage des dés

        // Description
        StackPane descriptionAction = new StackPane(description);
        StackPane.setAlignment(descriptionAction, Pos.TOP_LEFT);
        descriptionAction.setId("selectDice");
        StackPane.setMargin(descriptionAction, new Insets(0, 0, 0, this.rec.getWidth()/10));
        descriptionAction.setMaxSize(300, 600);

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
                else p.convertirDiceVoulu(p.selectedDices, this);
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
        this.gameWindow.getChildren().addAll(descriptionAction, window);
        fog.setVisible(true);
    }

    public void displayCardSelector(Player p, List<Card> cartes, int nbCads, String titre)
    {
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

    public void displayCharacterSelector(Player p, Runnable finAction)
    {
        Announcer.getAnnouncer(Announcer.CHOOSING_CHARAC_IF_DEAD, this, p);
        p.getFront().front = false;
        System.out.println("Front ? : " + p.getFront() == null);
        plt.updateCharac(this, finAction);
    }

    public void lancerPhaseFin()
    {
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
            p1.finManche(this, () -> {
                p2.finManche(this, () -> {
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
                if (i > 0) pl.piocherCard(i, this, verifFin);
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

    public void setPlayerStart(Runnable fin)
    {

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
            int idPlayer = this.idStartPlayer;

            this.nextPlayer = plt.listPlayers[idPlayer];

            Label titre = new Label(idPlayer == 0 ? "You start first" : "Opponent starts");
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

    public void lancerEcranFin()
    {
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
            getApp().showMenu();
        });
        timeline.play();
    }

    public void lancerPhaseRollAutomatique() {
        // On vérifie qu'on est bien dans la phase de sélection initiale
        if (this.gameState == 0) {
            this.gameState = 1; // Passage à la phase d'action/roll

            ActionManager actionManager = new ActionManager();
            actionManager.ajouterAction(fin -> {
                PauseTransition pause = new PauseTransition(Duration.seconds(
                        Announcer.getAnnouncer(Announcer.START_ROUND, this, this.plt.getPlayingPlayer())));
                pause.setOnFinished(e -> fin.run());
                pause.play();
            });

            actionManager.jouerProchaineAction(() -> {
                this.rollPhase(() -> {
                    // Initialisation après le roll
                });
            });
        }
    }

    public Network getNetwork(){return this.network;}

    public void setIdStartPlayer(int idPlayer){
        this.idStartPlayer = idPlayer;
    }
}
