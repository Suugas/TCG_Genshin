package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.modelsBis.*;

import fr.cordonnier.tcg.views.*;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.models.GameEvent;

import com.sun.glass.ui.Screen;
import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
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

public class CoopGameView implements GameDisplay {
    public final GameEngine engine;
    private final Stage primaryStage;
    private Scene gameScene;
    public StackPane gameWindow;
    public CoopBoardView plt;
    public ParticleSystem particleSystem;
    public Region fog = new Region();

    public Rectangle2D rec;

    public CoopGameView(GameEngine engine, Stage primaryStage)
    {
        this.engine = engine;
        engine.attach(this); // avant le plateau, qui interroge déjà le modèle
        this.primaryStage = primaryStage;
        fog.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        fog.setStyle("-fx-background-color: rgba(0,0,0,0.5)");
        fog.setVisible(false);
        this.plt = new CoopBoardView(engine.p1, engine.p2, engine);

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
        primaryStage.setScene(gameScene);
        primaryStage.setFullScreen(true);
        primaryStage.show();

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

            plt.listPlayers[0].piocherCard(5, engine, () -> {});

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
                StackPane vueCarte = new CardView(c.copier(), p, engine);
                vueCarte.setOpacity(0);
                cardsHBox.getChildren().add(vueCarte);

                // Snapshot pour le fantôme
                javafx.scene.Scene dummyScene = new javafx.scene.Scene(new StackPane(new CardView(c.copier(), p, engine)));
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
                waitLayout.setOnFinished(new fr.cordonnier.tcg.controller.JeuCoopFinishedController(carteFinale, layerCartes, fantome, snapNode, params, cartesADefausser, c, title, texte, description, cartesArrivees, cartesAPiocher, uiBox));
                waitLayout.play();
            }

            // Validation J2
            valid.setOnAction(new fr.cordonnier.tcg.controller.JeuCoopActionController(valid, labelTitre, description, p, cartesADefausser, mainDeDepart, cartesARepiocher, layerCartes, cardsHBox, joueursPrets, pollRemote, layerUIBackground, layerDescriptions, fin, this));
        });

        actionManager.jouerProchaineAction(() -> {
            PauseTransition pauseDemarrage = new PauseTransition(Duration.seconds(
                    Announcer.getAnnouncer(Announcer.SELECT_PHASE, engine, null)
            ));
            pauseDemarrage.setOnFinished(new fr.cordonnier.tcg.controller.JeuCoopFinished2Controller(this));
            pauseDemarrage.play();
        });
    }

    // ✅ Méthode utilitaire pour éviter la duplication entre le poll et la validation J2
    public void finStartingHand(
            GridPane layerUIBackground, Pane layerCartes,
            GridPane layerDescriptions, int[] cartesARepiocher, Runnable fin)
    {

        // ✅ Reset over du joueur distant
        plt.listPlayers[0].over = false;

        gameWindow.getChildren().removeAll(layerUIBackground, layerCartes, layerDescriptions);
        fog.setVisible(false);
        plt.updateMain(engine);

        int[] valideFinPioche = {0};
        Runnable testFinPioche = () -> {
            if (valideFinPioche[0] == 0) valideFinPioche[0]++;
            else fin.run();
        };

        // ✅ Repioche uniquement pour J2 (J1 gère sa propre repioche côté distant)
        if (cartesARepiocher[1] > 0) {
            plt.listPlayers[1].piocherCard(cartesARepiocher[1], engine, testFinPioche);
        } else testFinPioche.run();

        // On appelle quand même testFinPioche pour J1 (côté réseau)
        testFinPioche.run();
    }



    @Override
    public void rollPhase(Runnable finAction)
    {
        ActionManager actions = new ActionManager();
        actions.ajouterAction(fin -> {
            PauseTransition pauseDemarrage = new PauseTransition(
                    Duration.seconds(Announcer.getAnnouncer(Announcer.ROLL_PHASE, engine, null)));
            pauseDemarrage.setOnFinished(e -> fin.run());
            pauseDemarrage.play();
        });

        actions.ajouterAction(fin ->
                {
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

                            model.setOnMouseClicked(new fr.cordonnier.tcg.controller.JeuCoopMouseClickedController(relanceFaite, de, materielDe));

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
                    btnConfirmer.setOnAction(new fr.cordonnier.tcg.controller.JeuCoopAction3Controller(btnConfirmer, desDuJoueur, relanceFaite, desParJoueur, vue3D, layerUI, fin, this));
                }
        );

        actions.jouerProchaineAction(() ->
                {
                    // ✅ Reset de l'attribut over du joueur distant
                    plt.listPlayers[0].over = false;

                    PauseTransition pause = new PauseTransition();
                    pause.setDuration(Duration.seconds(Announcer.getAnnouncer(Announcer.ACTION_PHASE, engine, null)));
                    pause.setOnFinished(ev -> engine.beginActionPhase(finAction));
                    pause.play();
                }
        );
    }

    public void verifierFinPhase(boolean[] relanceFaite, List<List<Dice>> desParJoueur, SubScene vue3D, Pane layerUI, Node fog, Runnable fin)
    {
        if (relanceFaite[0] && relanceFaite[1]) {
            // ✅ J1 : pool déjà set via réseau — on ne l'écrase pas
            // ✅ J2 : on set son pool depuis ses dés locaux
            engine.setRolledDice(desParJoueur.get(1));

            gameWindow.getChildren().removeAll(vue3D, layerUI);
            fog.setVisible(false);
            plt.updatePlat(engine);
            fin.run();
        }
    }

    public void displayDiceSelector(Player p, List<Cost> costs, boolean conso, Runnable action, Node description)
    {
        plt.removeIndicEquipement(p);
        plt.removeIndic3000(p);
        // cache les interfaces
        p.skillState = 0;
        p.selectedDices.clear(); // On vide la sélection
        plt.disablePlat(engine);
        DicePool.resetDices(p.getPool().getPool());

        double largeur = 216;                                               // largeur de la fenêtre
        FlowPane dices = new DiceSelectorView(p.getPool(), p, largeur, costs);    // l'affichage des dés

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
        outButtom.setOnMouseClicked(new fr.cordonnier.tcg.controller.JeuCoopMouseClicked2Controller(p, this));

        // Bouton Valider
        Button validerBtn = new Button("Valider ma sélection");
        StackPane.setAlignment(validerBtn, Pos.BOTTOM_CENTER);
        validerBtn.setOnAction(new fr.cordonnier.tcg.controller.JeuCoopAction4Controller(costs, p, conso, action, this));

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
        plt.disablePlat(engine);
        plt.disableCharac(engine);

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
        valid.setOnAction(new fr.cordonnier.tcg.controller.JeuCoopAction5Controller(p, cardclicked, res, this));

        // 4.CARTES
        HBox cartesBox = new HBox((plt.grid.getWidth() - cartes.size()*cartes.getFirst().affichageInGame.getWidth() - plt.grid.getWidth()*2/5)/(cartes.size()+2));
        VBox boxPrincipal = new VBox(80, text, cartesBox, valid);
        boxPrincipal.setAlignment(Pos.CENTER);
        cartesBox.setAlignment(Pos.CENTER);
        StackPane.setAlignment(boxPrincipal, Pos.CENTER);
        for(Card c : cartes){
            StackPane card = new StackPane(new CardPreviewView(c.copier()));
            card.setOnMouseClicked(new fr.cordonnier.tcg.controller.JeuCoopMouseClicked3Controller(cardclicked, c, nbCads, card, title, texte, description));
            cartesBox.getChildren().add(card);
        }

        res.getChildren().addAll(boxPrincipal, description);
        res.setAlignment(Pos.CENTER);
        res.prefWidthProperty().bind(gameWindow.widthProperty());
        res.prefHeightProperty().bind(gameWindow.heightProperty());
        res.setId("cardSelector");
        if (p == engine.p1) res.setRotate(180);

        gameWindow.getChildren().add(res);
        fog.setVisible(true);
    }





    public void setPlayerStart(Runnable fin){

        ImageView bordpiece = new ImageView(ImageCache.getImage("/images/coin/bord.png"));
        bordpiece.setId("Coin");
        gameWindow.getChildren().add(bordpiece);
        StackPane.setAlignment(bordpiece, Pos.CENTER);

        plt.disableCharac(engine);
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
                pauseDemarrage.setOnFinished(new fr.cordonnier.tcg.controller.JeuCoopFinished8Controller(event));
                pauseDemarrage.play();
            });
        }

        pieceRotation.jouerProchaineAction(() -> {
            int idPlayer = engine.getStartPlayer();

            engine.nextPlayer = plt.listPlayers[idPlayer];

            Label titre = new Label(idPlayer == 0 ? "You start first" : "Opponent starts");
            titre.setStyle(
                    "-fx-text-fill: white;" +
                            "-fx-font-size: 50;" +
                            "-fx-font-weight: bold;"
            );
            gameWindow.getChildren().add(titre);
            if (plt.isPlayer1(engine.nextPlayer)) {
                titre.setRotate(180);
                StackPane.setAlignment(titre, Pos.BOTTOM_CENTER);
                StackPane.setMargin(titre, new Insets(0, 0, 150, 0));
            }else {
                StackPane.setAlignment(titre, Pos.TOP_CENTER);
                StackPane.setMargin(titre, new Insets(150, 0, 0, 0));
            }
            bordpiece.setImage(ImageCache.getImage("/images/coin/coin_" + idPlayer + ".png"));
            PauseTransition pauseDemarrage = new PauseTransition(Duration.millis(300*nbDeTour));
            pauseDemarrage.setOnFinished(new fr.cordonnier.tcg.controller.JeuCoopFinished9Controller(bordpiece, titre, fin, this));
            pauseDemarrage.play();
        });
    }

    public void lancerEcranFin(){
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
        timeline.setOnFinished(new fr.cordonnier.tcg.controller.JeuCoopFinished10Controller(this));
        timeline.play();
    }





    @Override public CoopBoardView board() { return plt; }
    @Override public StackPane window() { return gameWindow; }
    @Override public Region fog() { return fog; }
    @Override public ParticleSystem particles() { return particleSystem; }
}
