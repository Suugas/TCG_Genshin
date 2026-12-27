package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.views.CardView;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class TrashCardButtonController implements EventHandler<MouseEvent> {
    private CardView cardView;
    private Player player;
    private VBox menu;

    public TrashCardButtonController(CardView cardView, Player player, VBox menu) {
        this.cardView = cardView;
        this.player = player;
        this.menu = menu;
    }

    @Override
    public void handle(MouseEvent event) {
        // On ferme le petit menu d'abord
        cardView.getChildren().remove(menu);
        jeu.plt.removeIndicSummons();
        jeu.plt.removeIndic3000(player);
        jeu.plt.cardClicked = false;

        // On vérifie s'il a ASSEZ de dés au total avant même d'ouvrir la fenêtre
        jeu.displayDiceSelector(p, List.of(new Cost(Element.UNALIGNED, 1)), false, () -> {
            // Ce code ne s'exécutera QUE quand le joueur cliquera sur "Valider" !
            System.out.println("Carte mise à la poubelle : " + cardView.getCard().getName());

            for (SupportCard s : new ArrayList<>(player.getSup())) s.onCardDiscarded(player, jeu);

            player.getMain().remove(cardView.getCard());
            jeu.plt.updateMain(jeu);
            player.selectedDices.clear();
        }, cardView.getCard().getDescription());
        event.consume();
    }
}
