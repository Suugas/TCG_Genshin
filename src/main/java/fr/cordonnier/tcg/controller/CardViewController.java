package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.modelsBis.GameController;
import fr.cordonnier.tcg.views.CardView;
import javafx.event.EventHandler;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class CardViewController implements EventHandler<MouseEvent> {
    private GameController gc;
    private CardView cv;
    private Player player;

    public CardViewController(GameController gc, CardView cv, Player player) {
        this.gc = gc;
        this.cv = cv;
        this.player = player;
    }

    @Override
    public void handle(MouseEvent event) {
        if (event.getEventType() == MouseEvent.MOUSE_PRESSED) {
            if (player.playing) {
                boolean aDejaLeMenu = cv.getChildren().stream()
                        .anyMatch(n -> "MENU_ACTION".equals(n.getId()));

                if (!aDejaLeMenu) {
                    //jeu.plt.resetActionVariables(jeu, jeu.plt.getPlayingPlayer());

                    /*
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
                     */

                    for (Card c : player.getMain()) {
                        if (c != cv.getCard() && c.affichageInGame != null) {
                            c.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
                        }
                    }

                    jeu.plt.cardClicked = true;

                    cv.afficherMenuActions(cv, player, jeu);

                } else {
                    cv.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
                    jeu.plt.resetActionVariables(jeu, jeu.plt.getPlayingPlayer());
                    jeu.plt.cardClicked = false;
                }
            }
            if (jeu.gameState == 1) jeu.plt.updateDescription(cv.getCard().getDescription(), player);
        }
    }
}
