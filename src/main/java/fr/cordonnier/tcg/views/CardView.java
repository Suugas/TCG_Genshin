package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.modelsBis.GameController;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class CardView extends StackPane{
    private Card card;
    private GameController gc;

    public CardView(GameController gc, Card card) {
        this.gc = gc;
        this.card = card;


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
    }
}
