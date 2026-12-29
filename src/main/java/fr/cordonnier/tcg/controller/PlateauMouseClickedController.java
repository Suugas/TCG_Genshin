package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.plateau.*;
import javafx.event.EventHandler;

public class PlateauMouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.cards.EventCard c;
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final fr.cordonnier.tcg.models.cards.Summons s;
    private final fr.cordonnier.tcg.models.plateau.Plateau owner;

    public PlateauMouseClickedController(fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.cards.EventCard c, fr.cordonnier.tcg.models.jeu.Jeu jeu, fr.cordonnier.tcg.models.cards.Summons s, fr.cordonnier.tcg.models.plateau.Plateau owner) {
        this.p = p;
        this.c = c;
        this.jeu = jeu;
        this.s = s;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
                // TRÈS IMPORTANT : On arrête l'animation pour libérer la mémoire
                owner.removeIndic3000(p);
                System.out.println("Carte d'invocation cliquée : On joue " + c.getName());
                c.executerCarte(p, jeu, s, null);
                event.consume();
    }
}
