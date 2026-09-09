package fr.cordonnier.tcg.models.cards;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.equipements.*;
import fr.cordonnier.tcg.models.cards.events.*;
import fr.cordonnier.tcg.models.cards.summons._5000;
import fr.cordonnier.tcg.models.cards.summons._5002;
import fr.cordonnier.tcg.models.cards.summons._5003;
import fr.cordonnier.tcg.models.cards.summons._5004;
import fr.cordonnier.tcg.models.cards.supports.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.plateau.Plateau;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.scene.Node;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.*;
import javafx.scene.image.ImageView;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public abstract class Card {
    private int id;
    private String name;
    public List<Cost> cost;
    public String description;
    public boolean drawable;
    @JsonIgnore
    public boolean activation;
    @JsonIgnore
    public StackPane affichageInGame;

    // -------------------- CONSTRUCTEUR ---------------------------
    public Card() throws Exception {}

    public Card(int id, String name) throws Exception {
        this.id = id;
        this.name = name;
    }

    public Card(int id, String name, String description, boolean drawable, List<Cost> cost) throws Exception {
        this.id = id;
        this.name = name;
        this.cost = cost;
        this.description = description;
        this.drawable = drawable;
    }

    // 1. Le constructeur de copie mis à jour
    public Card(Card c) {
        this.id = c.getId();
        this.name = c.getName();
        this.description = c.description;
        this.drawable = c.drawable;
        // TRÈS IMPORTANT : On crée une NOUVELLE liste pour la copie
        if (c.getCost() != null) {
            this.cost = c.getCost();
        } else {
            this.cost = List.of(new Cost(Element.UNALIGNED, 0));
        }
    }

    // ------------------- METHODES ------------------------

    // 2. La méthode magique qui sera écrasée par les enfants
    public abstract Card copier();

    public void executerCarte(Player p, Jeu jeu, Card card, Character charac)
    {
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        jeu.plt.cardClicked = false;
        jeu.plt.updateCharac(jeu, () -> {});

        // ✅ On calcule le coût effectif avec les réductions du personnage actif
        List<Cost> coutEffectif = Cost.appliquerReduction(this.getCost(), p.getFront().costReductions);

        Runnable action = () -> {
            String carte = "null";
            String character = "null";
            if (card != null) carte = (jeu.getPlayerHoldCard(card) == jeu.p1 ? 0 : 1) + ":" + jeu.getProvenanceCard(card) + ":" + card.getId();
            if (charac != null) character = jeu.getPlayerHoldCharac(charac) + ":" + charac.id;
            jeu.sendToNet("card." + getId() + "." + carte + "." + character);
            afterExec(p, jeu, card, charac).run();
        };

        if (Cost.calculerQte(coutEffectif) == 0) {
            action.run();
        } else if (DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) != null
                || coutEffectif.getFirst().getElement() == Element.MATCHING) {
            jeu.displayDiceSelector(p, coutEffectif, true, action, getDescription());
        } else {
            System.out.println("Vous n'avez pas assez de dés pour jouer la carte " + this.getName());
        }
    }

    public Runnable afterExec(Player p, Jeu jeu, Card card, Character charac) {
        return () -> {
            jeu.plt.displayPlayingCard(this, p, jeu, () -> {
                p.getFront().costReductions.forEach(cr -> {
                    if (cr.estDisponible()) cr.consommer();
                });
                p.useCard(this, jeu, null);
                jeu.plt.updateMainP(jeu, p);
                if (!(this instanceof Summons)) activation(p, jeu, null, null);
            });
        };
    }

    public Node affichageCard(){
        String path = "/images/cards/cards/" + this.getId() + "_Card.jpg";

        ImageView iv = new ImageView(ImageCache.getImage(path));
        iv.setFitWidth(120);
        iv.setPreserveRatio(true);
        iv.setCursor(Cursor.HAND);

        VBox costDisplay = getCostDisplay(getCost());
        StackPane.setAlignment(costDisplay, Pos.TOP_LEFT);
        StackPane.setMargin(costDisplay, new Insets(-5, 0, 0, -15));

        // 3. LE CONTENEUR (Modifié pour coller à l'image)
        StackPane cardLayout = new StackPane(iv, costDisplay);

        return cardLayout;
    }

    public Node affichageDosCard(){
        String path = "/images/cards/verso_card.png";

        ImageView iv = new ImageView(ImageCache.getImage(path));
        iv.setFitWidth(120);
        iv.setPreserveRatio(true);
        iv.setCursor(Cursor.HAND);

        return iv;
    }

    public StackPane affichageCardJeu(Player p, Jeu jeu){

        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/cards/" + this.getId() + "_Card.jpg"));
        iv.setFitWidth(133);
        iv.setPreserveRatio(true);
        iv.setCursor(Cursor.HAND);

        VBox costDisplay = getCostDisplay(getCost());

        // 3. LE CONTENEUR (Modifié pour coller à l'image)
        StackPane cardLayout = new StackPane(iv, costDisplay);

        // On force le StackPane à ne pas être plus grand que l'ImageView
        cardLayout.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        StackPane.setAlignment(costDisplay, Pos.TOP_LEFT);

        // Décalage négatif pour l'effet "débordement" sur le coin
        StackPane.setMargin(costDisplay, new Insets(-5, 0, 0, -15));

        cardLayout.setOnMouseClicked(event -> {
            if (p.playing) {
                // On vérifie si CETTE carte a déjà le menu d'ouvert
                boolean aDejaLeMenu = cardLayout.getChildren().stream()
                        .anyMatch(n -> "MENU_ACTION".equals(n.getId()));

                if (!aDejaLeMenu) {

                    // 1. LE GRAND NETTOYAGE D'ABORD !
                    // On efface tout ce qui traînait avant (y compris les anciens indicateurs)
                    jeu.plt.resetActionVariables(jeu, jeu.plt.getPlayingPlayer());

                    if (this instanceof Summons || this instanceof SupportCard) {
                        jeu.plt.displayIndicSummSupp(p, jeu, this);
                    }else if(this instanceof EquipementCard){
                        jeu.plt.displayIndicEquipement(p, jeu, (EquipementCard)this);
                    }else if(this instanceof EventCard){
                        switch (id){
                            case 3000 -> jeu.plt.displayIndic3000(p, jeu, (EventCard)this);
                            case 3004 -> jeu.plt.displayIndicWoodenSword(p, jeu, (EventCard) this);
                            case 3033 -> jeu.plt.displayIndicQuickKnit(p, jeu, (EventCard) this);
                        }
                    }
                    // (Astuce : tu pourras rajouter "|| this instanceof SupportCard" plus tard si besoin)

                    // 3. On ferme les autres menus de la main
                    for (Card c : p.getMain()) {
                        if (c != this && c.affichageInGame != null) {
                            c.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
                        }
                    }

                    // 4. METTRE À JOUR LE PLATEAU (APRÈS LE RESET !)
                    jeu.plt.cardClicked = true;
                    // plt.cardSelected = this; // Si tu as ajouté cet attribut dans PlateauLocal

                    // 5. AFFICHER LE MENU SUR CETTE CARTE
                    afficherMenuActions(cardLayout, p, jeu);

                } else {
                    // 6. FERMER LE MENU SI ON RECLIQUE DESSUS
                    cardLayout.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
                    jeu.plt.resetActionVariables(jeu, jeu.plt.getPlayingPlayer());
                    jeu.plt.cardClicked = false;
                    // plt.cardSelected = null;
                }
            }
            if (jeu.gameState == 1) jeu.plt.updateDescription(getDescription(), p);
        });        // Effet visuel au survol (facultatif mais recommandé pour le feedback)
        affichageInGame = cardLayout;
        return affichageInGame;
    }

    private void afficherMenuActions(StackPane layout, Player p, Jeu jeu) {
        ImageView btnValid = new ImageView(ImageCache.getImage("/images/valid.png"));
        ImageView btnInfo = new ImageView(ImageCache.getImage("/images/info.png"));
        ImageView btnDelete = new ImageView(ImageCache.getImage("/images/trash.png"));

        btnValid.setFitWidth(35);
        btnValid.setPreserveRatio(true);
        btnValid.setCursor(Cursor.HAND);

        btnInfo.setFitWidth(35);
        btnInfo.setPreserveRatio(true);
        btnInfo.setCursor(Cursor.HAND);

        btnDelete.setFitWidth(35);
        btnDelete.setPreserveRatio(true);
        btnDelete.setCursor(Cursor.HAND);

        VBox menu = new VBox(5, btnValid, btnInfo, btnDelete);
        menu.setId("MENU_ACTION");
        menu.setAlignment(Pos.CENTER);
        menu.setStyle("-fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 5;");

        // 1. BOUTON VALIDE : Fait juste disparaître les boutons
        btnValid.setOnMouseClicked(e -> {
            this.executerCarte(p, jeu, null, null);
            e.consume();
        });
        // 2. BOUTON INFO : En attente pour plus tard
        btnInfo.setOnMouseClicked(e -> {
            jeu.plt.cardClicked = false;
            System.out.println("TODO : Afficher les détails de la carte " + this.getName());
            // On peut fermer le menu après avoir cliqué, si tu le souhaites :
            jeu.plt.removeIndicSummons();
            jeu.plt.removeIndic3000(p);
            layout.getChildren().remove(menu);
            e.consume();
        });

        // 3. BOUTON DELETE : Jette la carte à la poubelle
        btnDelete.setOnMouseClicked(e -> {
            // On ferme le petit menu d'abord
            layout.getChildren().remove(menu);
            jeu.plt.removeIndicSummons();
            jeu.plt.removeIndic3000(p);
            jeu.plt.cardClicked = false;

            // On vérifie s'il a ASSEZ de dés au total avant même d'ouvrir la fenêtre
            jeu.displayDiceSelector(p, List.of(new Cost(Element.UNALIGNED, 1)), false, () -> {
                // Ce code ne s'exécutera QUE quand le joueur cliquera sur "Valider" !
                System.out.println("Carte mise à la poubelle : " + this.getName());

                if (p.getSupportCard(4002) != null) p.getSupportCard(4002).activation(p, jeu, null, null);

                p.getMain().remove(this);
                jeu.plt.updateMain(jeu);
                p.selectedDices.clear();
            }, getDescription());
            e.consume();
        });

        layout.getChildren().add(menu);
    }

    // --------------------- TRIGGER ------------------------

    // -------------------------------------------------------
//                     HOOKS CARTE
// -------------------------------------------------------

    /**
     * Appelé quand un personnage utilise une compétence (atk/skill/ult).
     * Déclenché pour toutes les cartes en zone de soutien du joueur propriétaire.
     */
    public void onSkillUsed(String skillId, Character user, Player p, Jeu jeu) {}

    /**
     * Appelé quand un personnage devient le personnage actif (switch in).
     */
    public void onSwitchIn(Character c, Player p, Jeu jeu) {}

    /**
     * Appelé quand un personnage cesse d'être le personnage actif (switch out).
     */
    public void onSwitchOut(Character c, Player p, Jeu jeu) {}

    public abstract void onStartEndPhase(Player p);

    // Méthode utilitaire pour générer le style de tes boutons
    private Label creerBoutonMenu(String texte, String couleurBordure) {
        Label l = new Label(texte);
        l.setCursor(Cursor.HAND);
        l.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 5 10 5 10;" +
                        "-fx-border-color: " + couleurBordure + ";" +
                        "-fx-border-width: 2px;" +
                        "-fx-background-radius: 5;" +
                        "-fx-border-radius: 5;"
        );
        return l;
    }

    public abstract void activation(Player p, Jeu jeu, Card card, Character c);

    public void updateElse(Player p, Jeu jeu){
        for(Card c: p.getMain()) if (c != this) c.affichageInGame = c.affichageCardJeu(p, jeu);
    }

    //----------------------------------------------
    //             GETTER / SETTER
    //----------------------------------------------

    public static Card getCard(int id) throws Exception
    {
        switch (id){
            // EQUIPMENTS
            case 2004 -> {
                return new _2004();
            }
            case 2005 -> {
                return new _2005();
            }
            case 2006 -> {
                return new _2006();
            }
            case 2007 -> {
                return new _2007();
            }
            case 2008 -> {
                return new _2008();
            }
            case 2009 -> {
                return new _2009();
            }
            case 2010 -> {
                return new _2010();
            }
            // EVENTS
            case 3000 -> {
                return new _3000();
            }
            case 3001 -> {
                return new _3001();
            }
            case 3002 -> {
                return new _3002();
            }
            case 3003 -> {
                return new _3003_off();
            }
            case 3004 -> {
                return new _3004();
            }
            case 3007 -> {
                return new _3007();
            }
            case 3024 -> {
                return new _3024();
            }
            case 3031 -> {
                return new _3031();
            }
            case 3032 -> {
                return new _3032();
            }
            case 3033 -> {
                return new _3033();
            }
            case 3034 -> {
                return new _3034();
            }
            // SUMMONS
            case 5000 -> {
                return new _5000();
            }
            case 5002 -> {
                return new _5002();
            }
            case 5003 -> {
                return new _5003();
            }
            case 5004 -> {
                return new _5004();
            }
            // SUPPORTS
            case 4001 -> {
                return new _4001();
            }
            case 4002 -> {
                return new _4002();
            }
            case 4003 -> {
                return new _4003();
            }
            case 4004 -> {
                return new _4004();
            }
            case 4005 -> {
                return new _4005();
            }
            case 4006 -> {
                return new _4006();
            }
            case 4007 -> {
                return new _4007();
            }
            case 4008 -> {
                return new _4008();
            }
            case 4009 -> {
                return new _4009();
            }
            case 4010 -> {
                return new _4010();
            }
            // DEFAULT
            default -> {return null;}
        }
    }

    public void setName(String name){
        this.name = name;
    }

    public String getName(){
        return name;
    }

    public void setId(int id){
        this.id = id;
    }

    public int getId(){
        return id;
    }

    @JsonIgnore
    public VBox getCostDisplay(List<Cost> costs){
        VBox res = new  VBox();
        for (Cost c : costs) {
            ImageView iv = c.getElement().getVisualCost();
            iv.setFitWidth(50);
            iv.setPreserveRatio(true);
            Label cLabel = new Label("" + c.getQte());
            cLabel.setStyle("-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 40px;" +
                    "-fx-effect: dropshadow(three-pass-box, black, 1, 1.0, 0, 0);"
            );
            StackPane.setAlignment(cLabel, Pos.CENTER);
            StackPane cost = new StackPane(iv, cLabel);
            cost.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            res.getChildren().add(cost);
        }
        return res;
    }

    public Node getDescription() {
        Text nom = new Text(name);
        nom.setWrappingWidth(210);
        nom.setStyle("-fx-fill: lightgray; " +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;");

        Text text = new Text(description);
        text.setStyle("-fx-fill: white; -fx-font-size: 18px;" +
                "-fx-font-weight: bold");
        text.setWrappingWidth(210);

        VBox textDescription = new VBox(5, nom, text);
        textDescription.setPadding(new Insets(5, 5, 5, 10));

        ScrollPane scroll = new ScrollPane(textDescription);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);  // ✅ pas de scroll horizontal
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefWidth(250);
        scroll.setMaxHeight(250);
        scroll.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;"
        );

        Region background = new Region();
        background.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE); // ✅ remplit le StackPane
        background.setStyle(
                "-fx-background-color: rgba(42, 51, 58.6, 0.95);" +
                        "-fx-background-radius: 5%;" +
                        "-fx-border-color: gray;" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 5%;"
        );

        StackPane res = new StackPane(background, scroll);
        res.setPrefWidth(270);  // ✅ taille pilotée par le StackPane
        res.setMaxHeight(300);

        return res;
    }

    public List<Cost> getCost() {
        return cost;
    }

    public List<Dice> getCostDice(){
        List<Dice> res = new ArrayList<>();
        for (Cost c: getCost()){
            res.add(new Dice(c.getElement()));
        }
        return res;
    }

    //----------------------------------------------
    //                  toString
    //----------------------------------------------
    @Override
    public String toString(){
        return ("ID : " + id + " - Nom : " + name);
    }
}
