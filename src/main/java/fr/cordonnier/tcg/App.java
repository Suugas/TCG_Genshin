package fr.cordonnier.tcg;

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
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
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

        boolean[] gameMode = {false};

        Button b1 = new Button("Selectionnez un deck");
        Button b2 = new Button("Selectionnez un deck");
        Button play = new Button("LANCER");
        Button modeButton = new Button("🔵Online");
        modeButton.setStyle("-fx-font-size: 30px");

        vBSelectDeck1 = new VBox(20);
        vBSelectDeck2 = new VBox(20);

        b1.setOnAction(e -> {
            setSelectDeck(p1, b1);
        });
        b2.setOnAction(e -> {
            setSelectDeck(p2, b2);
        });
        play.setOnAction(e -> {
            showGame(gameMode[0]);
        });
        modeButton.setOnAction(e -> {
            if (gameMode[0]){
                modeButton.setText("⚪Local");
                gameMode[0] = false;
            }else {
                modeButton.setText("⚫Online");
                gameMode[0] = true;
            }
        });

        this.vBSelectDeck1.getChildren().addAll(p1Name, p1.getDeck().affichageDeck(), b1);
        this.vBSelectDeck2.getChildren().addAll(p2Name, p2.getDeck().affichageDeck(), b2);
        System.out.println(p1.getDeck());
        System.out.println(p2.getDeck());
        grid.add(titre, 0, 0, 2, 1);
        grid.add(this.vBSelectDeck1, 0, 1);
        grid.add(this.vBSelectDeck2, 1, 1);
        grid.add(play, 0, 2);
        grid.add(modeButton, 1, 2);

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

    public void showGame(Boolean gameMode){
        if(gameMode){
            Jeu jeu = new JeuLocal(this, primaryStage);
            jeu.launch();
        }else {
            new Network(this, primaryStage, gameMode);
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

    public Player[] getPlayers(){
        return new Player[]{p1, p2};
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




