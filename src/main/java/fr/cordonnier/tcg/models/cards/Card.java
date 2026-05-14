package fr.cordonnier.tcg.models.cards;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.Character;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.scene.Node;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.geometry.Side;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javax.swing.event.ListDataEvent;
import javafx.scene.Node;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.scene.layout.FlowPane;
import javafx.scene.Cursor;
import javafx.util.Pair;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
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

    public Card() throws Exception {}

    public Card(int id, String name) throws Exception {
        this.id = id;
        this.name = name;
    }

    // Dans Card.java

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

    // 2. La méthode magique qui sera écrasée par les enfants
    public abstract Card copier();

    public void executerCarte(Player p, Plateau plt, App app, Card card) {
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        plt.cardClicked = false;
        plt.updateCharac(app, () -> {});

        // ✅ On calcule le coût effectif avec les réductions du personnage actif
        List<Cost> coutEffectif = Cost.appliquerReduction(this.getCost(), p.getFront().getData().costReductions);

        Runnable action = () -> {
            p.getFront().getData().costReductions.forEach(cr -> {
                if (cr.estDisponible()) cr.consommer();
            });
            p.useCard(this, plt, app, null);
            plt.updateMainP(app, p);
            if (!(this instanceof Summons)) activation(p, plt, app, null, null);
        };

        if (Cost.calculerQte(coutEffectif) == 0) {
            action.run();
        } else if (DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) != null
                || coutEffectif.getFirst().getElement() == Element.MATCHING) {
            app.displayDiceSelector(p, coutEffectif, true, action);
        } else {
            System.out.println("Vous n'avez pas assez de dés pour jouer la carte " + this.getName());
        }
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

    public StackPane affichageCardJeu(Player p, Plateau plt, App app){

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
                    plt.resetActionVariables(app, app.plt.getPlayingPlayer());

                    if (this instanceof Summons || this instanceof SupportCard) {
                        plt.displayIndicSummSupp(p, app, this);
                    }else if(this instanceof EquipementCard){
                        plt.displayIndicEquipement(p, app, (EquipementCard)this);
                    }else if(this instanceof EventCard){
                        switch (id){
                            case 3000 -> plt.displayIndic3000(p, app, (EventCard)this);
                            case 3004 -> plt.displayIndicWoodenSword(p, app, (EventCard) this);
                            case 3033 -> plt.displayIndicQuickKnit(p, app, (EventCard) this);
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
                    plt.cardClicked = true;
                    // plt.cardSelected = this; // Si tu as ajouté cet attribut dans Plateau

                    // 5. AFFICHER LE MENU SUR CETTE CARTE
                    afficherMenuActions(cardLayout, p, plt, app);

                } else {
                    // 6. FERMER LE MENU SI ON RECLIQUE DESSUS
                    cardLayout.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
                    plt.removeIndicSummons();
                    plt.removeIndicEquipement(p);
                    plt.removeIndic3000(p);
                    plt.cardClicked = false;
                    // plt.cardSelected = null;
                }
            }
        });        // Effet visuel au survol (facultatif mais recommandé pour le feedback)

        /*
        cardLayout.setOnMouseEntered(e -> {
            cardLayout.setStyle("-fx-border-color: yellow; -fx-border-width: 2px; -fx-border-radius: 5%;");
            cardLayout.setTranslateY(-100);
            if (cardLayout.getParent() instanceof HBox) {
                HBox mainBox = (HBox) cardLayout.getParent();

                // On cherche la position (l'index) de NOTRE carte dans la main
                int monIndex = mainBox.getChildren().indexOf(cardLayout);

                // On parcourt toutes les cartes de la main
                for (int i = 0; i < mainBox.getChildren().size(); i++) {
                    Node autreCarte = mainBox.getChildren().get(i);
                    if (i > monIndex) {
                        // Les cartes qui sont après moi se décalent vers la droite
                        autreCarte.setTranslateX(90);
                    }
                }
            }
        });
        cardLayout.setOnMouseExited(e -> {
            cardLayout.setStyle("-fx-border-width: 0px;");
            if (cardLayout.getParent() instanceof HBox) {
                HBox mainBox = (HBox) cardLayout.getParent();

                // On remet TOUTES les cartes à leur position d'origine (0)
                for (Node autreCarte : mainBox.getChildren()) {
                    autreCarte.setTranslateX(0);
                }
            }
            cardLayout.setTranslateY(0);
        });

         */
        affichageInGame = cardLayout;
        return affichageInGame;
    }

    private void afficherMenuActions(StackPane layout, Player p, Plateau plt, App app) {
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
            this.executerCarte(p, plt, app, null);
            e.consume();
        });
        // 2. BOUTON INFO : En attente pour plus tard
        btnInfo.setOnMouseClicked(e -> {
            plt.cardClicked = false;
            System.out.println("TODO : Afficher les détails de la carte " + this.getName());
            // On peut fermer le menu après avoir cliqué, si tu le souhaites :
            plt.removeIndicSummons();
            plt.removeIndic3000(p);
            layout.getChildren().remove(menu);
            e.consume();
        });

        // 3. BOUTON DELETE : Jette la carte à la poubelle
        btnDelete.setOnMouseClicked(e -> {
            // On ferme le petit menu d'abord
            layout.getChildren().remove(menu);
            plt.removeIndicSummons();
            plt.removeIndic3000(p);
            plt.cardClicked = false;

            // On vérifie s'il a ASSEZ de dés au total avant même d'ouvrir la fenêtre
            app.displayDiceSelector(p, List.of(new Cost(Element.UNALIGNED, 1)), false, () -> {
                // Ce code ne s'exécutera QUE quand le joueur cliquera sur "Valider" !
                System.out.println("Carte mise à la poubelle : " + this.getName());

                if (p.getSupportCard(4002) != null) p.getSupportCard(4002).activation(p, plt, app, null, null);

                p.getMain().remove(this);
                plt.updateMain(app);
                p.selectedDices.clear();
            });
            e.consume();
        });

        layout.getChildren().add(menu);
    }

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

    public abstract void activation(Player p, Plateau plt, App app, Card card, Character c);

    public void updateElse(Player p, Plateau plt, App app){
        for(Card c: p.getMain()) if (c != this) c.affichageInGame = c.affichageCardJeu(p, plt, app);
    }

    //----------------------------------------------
    //             GETTER / SETTER
    //----------------------------------------------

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
