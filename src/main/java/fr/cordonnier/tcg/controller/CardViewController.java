package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.cards.SupportCard;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class CardViewController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.Player p;
    private final javafx.scene.layout.StackPane cardLayout;
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final fr.cordonnier.tcg.models.cards.Card card;

    public CardViewController(fr.cordonnier.tcg.models.Player p, javafx.scene.layout.StackPane cardLayout, fr.cordonnier.tcg.modelsBis.GameEngine engine, fr.cordonnier.tcg.models.cards.Card card) {
        this.p = p;
        this.cardLayout = cardLayout;
        this.engine = engine;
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
                    engine.board().resetActionVariables(engine, engine.board().getPlayingPlayer());

                    if (card instanceof Summons || card instanceof SupportCard) {
                        engine.board().displayIndicSummSupp(p, engine, card);
                    }else if(card instanceof EquipementCard){
                        engine.board().displayIndicEquipement(p, engine, (EquipementCard)card);
                    }else if(card instanceof EventCard){
                        switch (card.getId()){
                            case 3000 -> engine.board().displayIndic3000(p, engine, (EventCard)card);
                            case 3004 -> engine.board().displayIndicWoodenSword(p, engine, (EventCard) card);
                            case 3033 -> engine.board().displayIndicQuickKnit(p, engine, (EventCard) card);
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
                    engine.board().cardClicked = true;
                    // plt.cardSelected = this; // Si tu as ajouté cet attribut dans PlateauLocal

                    // 5. AFFICHER LE MENU SUR CETTE CARTE
                    cardLayout.getChildren().add(new CardActionMenuView(cardLayout, card, p, engine));

                } else {
                    // 6. FERMER LE MENU SI ON RECLIQUE DESSUS
                    cardLayout.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
                    engine.board().resetActionVariables(engine, engine.board().getPlayingPlayer());
                    engine.board().cardClicked = false;
                    // plt.cardSelected = null;
                }
            }
            if (engine.gameState == 1) engine.board().updateDescription(new CardDescriptionView(card), p);
    }
}
