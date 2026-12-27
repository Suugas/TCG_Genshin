package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.controller.CardViewController;
import fr.cordonnier.tcg.controller.TrashCardButtonController;
import fr.cordonnier.tcg.controller.ValidCardButtonController;
import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.modelsBis.GameController;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class CardView extends StackPane{
    private Card card;
    private GameController gc;
    private Player player;


    public CardView(GameController gc, Card card, Player player) {
        this.gc = gc;
        this.card = card;
        this.player = player;


        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/cards/" + this.getId() + "_Card.jpg"));
        iv.setFitWidth(133);
        iv.setPreserveRatio(true);
        iv.setCursor(Cursor.HAND);

        VBox costDisplay = new CostView(card);

        this.getChildren().addAll(iv, costDisplay);

        this.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        StackPane.setAlignment(costDisplay, Pos.TOP_LEFT);

        // Décalage négatif pour l'effet "débordement" sur le coin
        StackPane.setMargin(costDisplay, new Insets(-5, 0, 0, -15));

        this.setOnMouseClicked(new CardViewController(gc, this, player));
    }

    public void afficherMenuActions(StackPane layout, Player p, Jeu jeu) {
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
        btnValid.setOnMouseClicked(new ValidCardButtonController(player, card));

        // 2. BOUTON INFO : En attente pour plus tard
        btnInfo.setOnMouseClicked(e -> {
            jeu.plt.cardClicked = false;
            System.out.println("TODO : Afficher les détails de la carte " + card.getName());
            // On peut fermer le menu après avoir cliqué, si tu le souhaites :
            jeu.plt.removeIndicSummons();
            jeu.plt.removeIndic3000(p);
            layout.getChildren().remove(menu);
            e.consume();
        });

        // 3. BOUTON DELETE : Jette la carte à la poubelle
        btnDelete.setOnMouseClicked(new TrashCardButtonController(this, player, menu));

        layout.getChildren().add(menu);
    }

    public Card getCard() {
        return card;
    }
}
