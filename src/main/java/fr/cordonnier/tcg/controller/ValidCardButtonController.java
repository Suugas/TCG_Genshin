package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class ValidCardButtonController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.cards.Card card;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;

    public ValidCardButtonController(fr.cordonnier.tcg.models.cards.Card card, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.jeu.Jeu jeu) {
        this.card = card;
        this.p = p;
        this.jeu = jeu;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent e) {
            // Un équipement se pose sur un personnage (indicateur doré), pas avec ce bouton.
            if (card instanceof fr.cordonnier.tcg.models.cards.EquipementCard) {
                System.out.println("Choisissez d'abord le personnage à équiper");
            } else {
                card.executerCarte(p, jeu, null, null);
            }
            e.consume();
    }
}
