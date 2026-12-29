package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class CardViewController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.Player p;
    private final javafx.scene.layout.StackPane cardLayout;
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final fr.cordonnier.tcg.models.cards.Card card;

    public CardViewController(fr.cordonnier.tcg.models.Player p, javafx.scene.layout.StackPane cardLayout, fr.cordonnier.tcg.models.jeu.Jeu jeu, fr.cordonnier.tcg.models.cards.Card card) {
        this.p = p;
        this.cardLayout = cardLayout;
        this.jeu = jeu;
        this.card = card;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
            if (p.playing) {
                // On vérifie si CETTE carte a déjà le menu d'ouvert
                boolean aDejaLeMenu = cardLayout.getChildren().stream()
                        .anyMatch(n -> "MENU_ACTION".equals(n.getId()));

                if (!aDejaLeMenu) {

                    // 1. LE GRAND NETTOYAGE D'ABORD !
                    // On efface tout ce qui traînait avant (y compris les anciens indicateurs)
                    jeu.plt.resetActionVariables(jeu, jeu.plt.getPlayingPlayer());

                    if (card instanceof Summons || card instanceof SupportCard) {
                        jeu.plt.displayIndicSummSupp(p, jeu, card);
                    }else if(card instanceof EquipementCard){
                        jeu.plt.displayIndicEquipement(p, jeu, (EquipementCard)card);
                    }else if(card instanceof EventCard){
                        switch (card.getId()){
                            case 3000 -> jeu.plt.displayIndic3000(p, jeu, (EventCard)card);
                            case 3004 -> jeu.plt.displayIndicWoodenSword(p, jeu, (EventCard) card);
                            case 3033 -> jeu.plt.displayIndicQuickKnit(p, jeu, (EventCard) card);
                        }
                    }
                    // (Astuce : tu pourras rajouter "|| card instanceof SupportCard" plus tard si besoin)

                    // 3. On ferme les autres menus de la main
                    for (Card c : p.getMain()) {
                        if (c != card && c.affichageInGame != null) {
                            c.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
                        }
                    }

                    // 4. METTRE À JOUR LE PLATEAU (APRÈS LE RESET !)
                    jeu.plt.cardClicked = true;
                    // plt.cardSelected = this; // Si tu as ajouté cet attribut dans PlateauLocal

                    // 5. AFFICHER LE MENU SUR CETTE CARTE
                    cardLayout.getChildren().add(new CardActionMenuView(cardLayout, card, p, jeu));

                } else {
                    // 6. FERMER LE MENU SI ON RECLIQUE DESSUS
                    cardLayout.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
                    jeu.plt.resetActionVariables(jeu, jeu.plt.getPlayingPlayer());
                    jeu.plt.cardClicked = false;
                    // plt.cardSelected = null;
                }
            }
            if (jeu.gameState == 1) jeu.plt.updateDescription(new CardDescriptionView(card), p);
    }
}
