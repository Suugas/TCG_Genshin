package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.GameEvent;
import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.jeu.Jeu;
import java.util.ArrayList;
import java.util.List;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class TrashCardButtonController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final javafx.scene.layout.StackPane layout;
    private final javafx.scene.layout.VBox menu;
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.cards.Card card;

    public TrashCardButtonController(javafx.scene.layout.StackPane layout, javafx.scene.layout.VBox menu, fr.cordonnier.tcg.models.jeu.Jeu jeu, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.cards.Card card) {
        this.layout = layout;
        this.menu = menu;
        this.jeu = jeu;
        this.p = p;
        this.card = card;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent e) {
            // On ferme le petit menu d'abord
            layout.getChildren().remove(menu);
            jeu.plt.removeIndicSummons();
            jeu.plt.removeIndic3000(p);
            jeu.plt.cardClicked = false;

            // On vérifie s'il a ASSEZ de dés au total avant même d'ouvrir la fenêtre
            jeu.displayDiceSelector(p, List.of(new Cost(Element.UNALIGNED, 1)), false, () -> {
                // Ce code ne s'exécutera QUE quand le joueur cliquera sur "Valider" !
                System.out.println("Carte mise à la poubelle : " + card.getName());

                for (SupportCard s : new ArrayList<>(p.getSup())) s.onEvent(new GameEvent.CardDiscarded(p, jeu));

                p.getMain().remove(card);
                jeu.plt.updateMain(jeu);
                p.selectedDices.clear();
            }, new CardDescriptionView(card));
            e.consume();
    }
}
