package fr.cordonnier.tcg;

import java.awt.*;
import java.util.List;

import fr.cordonnier.tcg.loader.LoadCard;
import fr.cordonnier.tcg.loader.LoadCharacter;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.cards.*;

import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.jeu.JeuCoop;
import fr.cordonnier.tcg.models.jeu.JeuLocal;
import fr.cordonnier.tcg.models.jeu.Network;
import fr.cordonnier.tcg.models.plateau.Plateau;
import fr.cordonnier.tcg.utils.*;
import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.geometry.Insets;
import javafx.scene.*;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.control.TextField; // ✅ import ajouté
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.ScrollPane;

import javafx.stage.Modality;
import javafx.scene.layout.FlowPane;
import javafx.util.Duration;

public class App extends Application{
    private Stage primaryStage;
    private Scene menuScene, gameScene, deckScene, selectDeck;
    public Plateau plt;
    public StackPane gameWindow;
    public Rectangle2D rec = javafx.stage.Screen.getPrimary().getBounds();

    public List<Card>[] listCards;
    public List<Character> listCharacs;
    public List<Deck> listDecks;

    private VBox deckVbox = new VBox();
    private HBox caracHbox = new HBox(50);
    private HBox cardHbox = new HBox(10);
    private VBox cardVbox = new VBox(10);
    private Label nomDeck = new Label();

    private VBox vBSelectDeck1, vBSelectDeck2;
    private Player p1, p2;

    public int gameState = 0;
    public boolean atk, skill, ult;
    public Skill skillSelected;
    public Player nextPlayer;
    public ParticleSystem particleSystem;
    public Region fog = new Region();
    public int nbRound = 1;
    public boolean entre2Tour = false;

    private Button createImageButton(String texte, String imagePath) {
        Button btn = new Button(texte);
        Image img = new Image(getClass().getResourceAsStream(imagePath));
        BackgroundImage bImg = new BackgroundImage(img,
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(100, 100, true, true, false, true));
        btn.setBackground(new Background(bImg));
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
        List<Deck> listDeck = loader.loadDecks(catalogueCarac, listeDeCarte);

        this.listCards = listeDeCarte;
        this.listCharacs = catalogueCarac;
        this.listDecks = listDeck;

        showMenu();
    }

    public void showMenu(){
        GridPane root = new GridPane();
        root.setAlignment(Pos.CENTER);

        Button playButton = createImageButton("PLAY", "/images/backgrounds/Genshin-Impact-Genius-Invokation-TCG.jpg");
        Button custButton = createImageButton("CUSTOMISATION", "/images/backgrounds/engine_background.jpg");
        Button collButton = createImageButton("COLLECTION", "/images/backgrounds/coll_background.jpg");

        playButton.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        custButton.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        collButton.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        root.getColumnConstraints().addAll(col1, col2);

        RowConstraints row0 = new RowConstraints();
        row0.setPercentHeight(50);
        RowConstraints row1 = new RowConstraints();
        row1.setPercentHeight(50);
        root.getRowConstraints().addAll(row0, row1);

        custButton.setOnMouseEntered(e -> { custButton.setStyle("-fx-font-size: 60px; -fx-text-fill: gold; -fx-font-weight: bold;"); col1.setPercentWidth(52); col2.setPercentWidth(48); row0.setPercentHeight(52); row1.setPercentHeight(48); });
        custButton.setOnMouseExited(e -> { custButton.setStyle("-fx-font-size: 40px; -fx-text-fill: white; -fx-font-weight: bold;"); col1.setPercentWidth(50); col2.setPercentWidth(50); row0.setPercentHeight(50); row1.setPercentHeight(50); });
        playButton.setOnMouseEntered(e -> { playButton.setStyle("-fx-font-size: 100px; -fx-text-fill: gold; -fx-font-weight: bold;"); col1.setPercentWidth(48); col2.setPercentWidth(52); });
        playButton.setOnMouseExited(e -> { playButton.setStyle("-fx-font-size: 40px; -fx-text-fill: white; -fx-font-weight: bold;"); col1.setPercentWidth(50); col2.setPercentWidth(50); });
        collButton.setOnMouseEntered(e -> { collButton.setStyle("-fx-font-size: 60px; -fx-text-fill: gold; -fx-font-weight: bold;"); col1.setPercentWidth(52); col2.setPercentWidth(48); row0.setPercentHeight(48); row1.setPercentHeight(52); });
        collButton.setOnMouseExited(e -> { collButton.setStyle("-fx-font-size: 40px; -fx-text-fill: white; -fx-font-weight: bold;"); col1.setPercentWidth(50); col2.setPercentWidth(50); row0.setPercentHeight(50); row1.setPercentHeight(50); });

        playButton.setOnAction(actionEvent -> showSelectDeck());
        custButton.setOnAction(actionEvent -> showCust());
        collButton.setOnAction(actionEvent -> showColl());

        root.add(custButton, 0, 0);
        root.add(playButton, 1, 0, 1, 2);
        root.add(collButton, 0, 1);
        Scene menuScene = new Scene(root, 1200, 800);
        primaryStage.setScene(menuScene);
        primaryStage.show();
    }

    public void showSelectDeck(){
        VBox root = new VBox(10);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #c88c56");

        boolean[] gameMode = {false};

        Deck deck1 = listDecks.getFirst().clonerPourJoueur();
        Deck deck2 = listDecks.getFirst().clonerPourJoueur();
        this.p1 = new Player("Joueur 1", 8, deck1);
        this.p2 = new Player("Joueur 2", 8, deck2);

        Region left = new Region();
        left.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        left.setStyle("-fx-background-color: blue;");
        Region right = new Region();
        right.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        right.setStyle("-fx-background-color: red;");

        Button retour = new Button("Retour");
        retour.setStyle("-fx-font-size: 20px;");
        retour.setOnAction(e -> {
            showMenu();
        });
        Label titre = new Label("Sélection des Decks", retour);
        Label p1Name = new Label(p1.getName());
        Label p2Name = new Label(p2.getName());
        p2Name.setVisible(false);
        titre.setStyle("-fx-font-size: 50px; -fx-text-fill: lightgray;");
        p1Name.setStyle("-fx-font-size: 75px; -fx-text-fill: lightgray;");
        p2Name.setStyle("-fx-font-size: 75px; -fx-text-fill: lightgray;");

        Button b1 = new Button("Selectionnez un deck");
        Button b2 = new Button("Selectionnez un deck");

        vBSelectDeck1 = new VBox(20);
        vBSelectDeck2 = new VBox(20);
        this.vBSelectDeck1.getChildren().addAll(p1Name, p1.getDeck().affichageDeck(), b1);
        this.vBSelectDeck2.getChildren().addAll(p2Name, p2.getDeck().affichageDeck(), b2);


        b1.setPrefWidth(200);
        b2.setPrefWidth(200);
        Button play = new Button("LANCER");
        play.setStyle("-fx-font-size: 30px");
        Button modeButton = new Button("⚫Passer Offline");

        VBox joueur1 = new VBox(10, p1Name, this.vBSelectDeck1, b1);
        joueur1.setAlignment(Pos.CENTER);
        joueur1.setVisible(false);
        VBox joueur2 = new VBox(10, p2Name, this.vBSelectDeck2, b2);
        joueur2.setAlignment(Pos.CENTER);
        HBox listDeck = new HBox(10, joueur1, joueur2);
        listDeck.setAlignment(Pos.CENTER);
        listDeck.setStyle(
                "-fx-background-color: rgb(22, 31, 38.6);" +
                "-fx-border-color: lightgray;" +
                        "-fx-border-width: 3px;" +
                        "-fx-border-radius: 5%;" +
                        "-fx-background-radius: 35.35;");
        listDeck.setPadding(new Insets(30));
        listDeck.setMaxWidth(Region.USE_PREF_SIZE);


        b1.setOnAction(e -> setSelectDeck(p1, b1));
        b2.setOnAction(e -> setSelectDeck(p2, b2));
        play.setOnAction(e -> showGame(gameMode[0]));
        modeButton.setOnAction(e -> {
            if (gameMode[0]) {
                modeButton.setText("⚫Passer Offline");
                gameMode[0] = false;
                joueur1.setVisible(false);
                p2Name.setVisible(false);
            } else {
                modeButton.setText("⚪Passer Online");
                gameMode[0] = true;
                joueur1.setVisible(true);
                p2Name.setVisible(true);
            }
        });


        root.getChildren().addAll(titre, listDeck, modeButton, play);

        System.out.println(p1.getDeck());
        System.out.println(p2.getDeck());


        this.selectDeck = new Scene(root, 800,600);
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

            item.setOnMouseClicked(e -> {
                Deck deckCopie = d.clonerPourJoueur();
                p.setDeck(deckCopie);
                p.creerPioche();
                if (p == p1) {
                    System.out.println(d + "\n" + p1.getDeck() + "\n###########################################");
                    this.vBSelectDeck1.getChildren().clear();
                    this.vBSelectDeck1.getChildren().addAll(p.getDeck().affichageDeck(), b);
                    popup.close();
                } else {
                    this.vBSelectDeck2.getChildren().clear();
                    this.vBSelectDeck2.getChildren().addAll(p.getDeck().affichageDeck(), b);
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

    public void showGame(Boolean gameMode) {
        if (gameMode) {
            Jeu jeu = new JeuLocal(this, primaryStage);
            jeu.launch();
        } else {
            // ✅ Popup de saisie IP/Port pour le mode Online
            Stage popup = new Stage();
            popup.initOwner(primaryStage);
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setTitle("Connexion au serveur");

            Label labelIp = new Label("Adresse IP :");
            labelIp.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");
            TextField champIp = new TextField("127.0.0.1");
            champIp.setPromptText("ex: 82.45.123.67");

            Label labelPort = new Label("Port :");
            labelPort.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");
            TextField champPort = new TextField("5000");
            champPort.setPromptText("ex: 5000");

            Label labelErreur = new Label("");
            labelErreur.setStyle("-fx-text-fill: red; -fx-font-size: 13px;");

            Button btnValider = new Button("Valider");
            btnValider.setStyle("-fx-font-size: 16px; -fx-background-color: #4CAF50; -fx-text-fill: white;");
            btnValider.setMaxWidth(Double.MAX_VALUE);

            btnValider.setOnAction(e -> {
                String ip = champIp.getText().trim();
                String portStr = champPort.getText().trim();

                if (ip.isEmpty()) {
                    labelErreur.setText("L'adresse IP ne peut pas être vide.");
                    return;
                }
                int port;
                try {
                    port = Integer.parseInt(portStr);
                    if (port < 1 || port > 65535) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    labelErreur.setText("Port invalide (1 - 65535).");
                    return;
                }

                popup.close();
                // ✅ Lance Network avec l'IP et le port saisis
                new Network(this, primaryStage, gameMode, ip, port);
            });

            VBox layout = new VBox(12, labelIp, champIp, labelPort, champPort, labelErreur, btnValider);
            layout.setPadding(new Insets(25));
            layout.setAlignment(Pos.CENTER_LEFT);
            layout.setPrefWidth(350);
            layout.setStyle("-fx-background-color: #2c3e50;");

            popup.setScene(new Scene(layout));
            popup.setResizable(false);
            popup.show();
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
            case 2008 -> {
                for (Character charac : deck.getCarac()) {
                    if (charac != null && charac.getId() == CharacterList.MONA) return null;
                }
                return "You need Mona in your deck.";
            }
            default -> { return null; }
        }
    }

    public Background setBackgroundGame(String path){
        Image bgImage = ImageCache.getImage(path);
        BackgroundImage bImg = new BackgroundImage(
                bgImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(100, 100, true, true, true, true)
        );
        return new Background(bImg);
    }

    public void showCust() {
        GridPane grid = new GridPane();
        grid.setBackground(setBackgroundGame("/images/backgrounds/Fungus_Mechanicus_Board.png"));

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setPercentWidth(25);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(75);
        grid.getColumnConstraints().addAll(col0, col1);

        ScrollPane scroll = new ScrollPane(this.cardVbox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        Button back = new Button("Retour");
        back.setOnAction(e -> {
            for (Deck d : this.listDecks) d.saveDeck();
            this.cardVbox.getChildren().clear();
            this.caracHbox.getChildren().clear();
            this.nomDeck = new Label();
            showMenu();
        });
        back.setStyle("-fx-font-size: 15px; -fx-text-fill: black");
        back.setOnMouseEntered(mouseEvent -> back.setStyle("-fx-font-size: 20px; -fx-text-fill: gold"));
        back.setOnMouseExited(mouseEvent -> back.setStyle("-fx-font-size: 15px; -fx-text-fill: black"));

        Label titre = new Label("DECKS");
        titre.setStyle("-fx-font-size: 30px; -fx-text-fill: black;");

        updateDeckList(this.deckVbox);

        grid.add(back, 0, 0);
        grid.add(this.deckVbox, 0, 1);
        grid.add(titre, 1, 0);
        grid.add(this.nomDeck, 1, 0);
        grid.add(this.caracHbox, 1, 1);
        grid.add(scroll, 1, 2);

        Scene deckScene = new Scene(grid, 1200, 800);
        primaryStage.setScene(deckScene);
        primaryStage.show();
    }

    public void updateDeckList(VBox container) {
        // Bouton de création de deck
        Stage popup = new Stage();
        popup.initOwner(primaryStage);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Créer un DECK");

        Button createDeck = new Button("Create Deck");
        createDeck.setOnAction(e -> {popup.show();});
        createDeck.setMaxWidth(Double.MAX_VALUE);
        createDeck.setStyle("-fx-background-color: lightblue");

        TextField nomDeck = new TextField("Nouveau deck");
        Button createButton = new Button("créer");
        createButton.setOnAction(e -> {
            Deck newDeck = new Deck(this, nomDeck.getText());
            listDecks.add(newDeck);
            updateDeckList(container);
            rafraichirInterfaceDeck(newDeck);
            popup.close();
        });
        VBox vbox = new VBox(10, nomDeck, createButton);
        vbox.setAlignment(Pos.CENTER);

        popup.setScene(new Scene(vbox, 300, 70));


        container.getChildren().clear();
        for (Deck d : this.listDecks) {
            Button deckBtn = new Button(d.getName());
            deckBtn.setMaxWidth(Double.MAX_VALUE);
            deckBtn.setOnAction(e -> rafraichirInterfaceDeck(d));
            container.getChildren().add(deckBtn);
        }
        container.getChildren().add(createDeck);
    }

    private Node creerVuePersonnage(Character p, int index, Deck deckActu) {
        VBox container = new VBox(5);
        container.setAlignment(Pos.CENTER);
        container.setCursor(Cursor.HAND);

        String path = "/images/cards/characters/" + p.getId() + "_character_card.png";
        ImageView iv = new ImageView(ImageCache.getImage(path));
        iv.setFitWidth(150);
        iv.setPreserveRatio(true);
        container.getChildren().add(iv);

        Label labelNom = new Label(p.getName());
        labelNom.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        container.getChildren().add(labelNom);
        container.setOnMouseClicked(e -> afficherDetailsPersonnage(p, index, deckActu));
        return container;
    }

    private Node creerVueCarte(Card c, int index, Deck deckActu) {
        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/cards/" + c.getId() + "_Card.jpg"));
        iv.setFitWidth(100);
        iv.setPreserveRatio(true);
        iv.setCursor(Cursor.HAND);

        iv.setOnMouseClicked(e -> afficherDetailsCarte(c, index, deckActu));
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
        layout.setStyle("-fx-background-color: #2c3e50;");

        String path = "/images/cards/characters/" + p.getId().toString() + "_character_card.png";
        ImageView bigView = new ImageView(ImageCache.getImage(path));
        bigView.setFitWidth(500);
        bigView.setPreserveRatio(true);

        Label info = new Label(p.getName() + " - " + p.getElement());
        info.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        VBox description = new VBox(5, info);
        description.setAlignment(Pos.CENTER);
        ScrollPane stats = new ScrollPane(description);
        stats.setMaxHeight(rec.getHeight()*0.3);
        stats.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        stats.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        stats.setStyle("-fx-background: transparent;" +
                "-fx-background-color: transparent;");
        for (Skill n : p.getData().getSkills()) description.getChildren().add(n.getDisplayDescription(p));

        Button btnChanger = new Button("Changer ce personnage");
        btnChanger.setPrefWidth(200);
        btnChanger.setOnAction(e -> { popup.close(); ouvrirSelectionNouveauPerso(index, deckActu); });

        layout.getChildren().addAll(p.affichageCard(), stats, btnChanger);
        popup.setScene(new Scene(layout));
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

        String path = "/images/cards/cards/" + c.getId() + "_Card.jpg";
        ImageView bigView = new ImageView(ImageCache.getImage(path));
        bigView.setFitWidth(300);
        bigView.setPreserveRatio(true);

        Label nameLabel = new Label(c.getName());
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        Button btnChanger = new Button("Remplacer la carte");
        btnChanger.setOnAction(e -> { popup.close(); ouvrirSelectionNouvelleCarte(index, deckActu); });

        layout.getChildren().addAll(bigView, c.getDescription(), btnChanger);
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
                                    Label msgLabel = new Label(message);
                                    msgLabel.setStyle("-fx-background-color: rgba(0,0,0,0.8);-fx-text-fill: red;-fx-font-size: 16px;-fx-font-weight: bold;-fx-padding: 10 20;-fx-background-radius: 5;");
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
            ImageView view = new ImageView((ImageCache.getImage("/images/cards/characters/" + nouveauPerso.getId().toString() + "_character_card.png")));
            view.setFitWidth(120);
            view.setPreserveRatio(true);
            item.setOnMouseClicked(e -> {
                if (deckContientPerso(deckActu, nouveauPerso.getId()) && !(nouveauPerso.getId() == CharacterList.EXEMPLE)) {
                    System.out.println("Personnage déjà présent !");
                } else {
                    deckActu.ajouterCharacter(nouveauPerso.getId(), indexDansDeck, this.listCharacs);
                    deckActu.saveDeck();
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

    private boolean deckContientPerso(Deck deck, CharacterList id) {
        for (Character c : deck.getCarac()) {
            if (c != null && c.getId() == id) return true;
        }
        return false;
    }

    private boolean deckContientCarte(Deck deck, int cardId) {
        for (Card c : deck.getCards()) {
            if (c != null && c.getId() == cardId && !(c instanceof EventCard) && !(c instanceof SupportCard) && !(c instanceof EquipementCard)) return true;
        }
        return false;
    }

    private void rafraichirInterfaceDeck(Deck deckActu) {
        if (deckActu == null) return;

        caracHbox.getChildren().clear();
        cardVbox.getChildren().clear();

        Character[] persosDuDeck = deckActu.getCarac();
        for (int i = 0; i < persosDuDeck.length; i++) {
            if (persosDuDeck[i] != null) {
                Node vuePerso = creerVuePersonnage(persosDuDeck[i], i, deckActu);
                caracHbox.getChildren().add(vuePerso);
            }
        }

        HBox ligneActuelle = new HBox(10);
        cardVbox.getChildren().add(ligneActuelle);

        Card[] cartes = deckActu.getCards();
        for (int i = 0; i < cartes.length; i++) {
            if (cartes[i] != null) {
                if (i > 0 && i % 5 == 0) {
                    ligneActuelle = new HBox(10);
                    cardVbox.getChildren().add(ligneActuelle);
                }
                Node vueCarte = creerVueCarte(cartes[i], i, deckActu);
                ligneActuelle.getChildren().add(vueCarte);
            }
        }
        this.nomDeck = new Label(deckActu.getName());
    }

    public void showColl() {}

    public int trouverPlayerJouant(Player[] p) {
        for (int i = 0; i < p.length; i++) {
            if (p[i].isPlaying()) return i;
        }
        return -1;
    }

    public Card getCardByID(int id) {
        for (List<Card> lC : listCards) {
            for (Card c : lC) {
                if (c.getId() == id) return c;
            }
        }
        return null;
    }

    public Character getCharacByID(CharacterList id) {
        for (Character c: listCharacs) if (c.getId() == id) return c;
        return null;
    }

    public Player[] getPlayers() {
        return new Player[]{p1, p2};
    }

    public static void main(String[] args) throws Exception {
        launch(args);
        LoadCharacter loaderCarac = new LoadCharacter();
        List<Character> listeCarac = loaderCarac.loadCharac();
        LoadCard loaderCard = new LoadCard();
        List<Card>[] listeCartes = loaderCard.createCards();
        System.setProperty("javafx.sg.warn", "false");
        App part = new App();
    }
}