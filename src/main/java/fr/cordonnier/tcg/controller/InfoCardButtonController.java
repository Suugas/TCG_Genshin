package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class InfoCardButtonController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final fr.cordonnier.tcg.models.cards.Card card;
    private final fr.cordonnier.tcg.models.Player p;
    private final javafx.scene.layout.StackPane layout;
    private final javafx.scene.layout.VBox menu;

    public InfoCardButtonController(fr.cordonnier.tcg.models.jeu.Jeu jeu, fr.cordonnier.tcg.models.cards.Card card, fr.cordonnier.tcg.models.Player p, javafx.scene.layout.StackPane layout, javafx.scene.layout.VBox menu) {
        this.jeu = jeu;
        this.card = card;
        this.p = p;
        this.layout = layout;
        this.menu = menu;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent e) {
            jeu.plt.cardClicked = false;
            System.out.println("TODO : Afficher les détails de la carte " + card.getName());
            // On peut fermer le menu après avoir cliqué, si tu le souhaites :
            jeu.plt.removeIndicSummons();
            jeu.plt.removeIndic3000(p);
            layout.getChildren().remove(menu);
            e.consume();
    }
}
