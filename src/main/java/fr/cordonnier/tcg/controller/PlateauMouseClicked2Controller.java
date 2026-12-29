package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.character.Character;
import javafx.animation.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.plateau.*;
import javafx.event.EventHandler;

public class PlateauMouseClicked2Controller implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.cards.EquipementCard c;
    private final fr.cordonnier.tcg.models.character.Character charac;
    private final fr.cordonnier.tcg.models.plateau.Plateau owner;

    public PlateauMouseClicked2Controller(fr.cordonnier.tcg.models.jeu.Jeu jeu, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.cards.EquipementCard c, fr.cordonnier.tcg.models.character.Character charac, fr.cordonnier.tcg.models.plateau.Plateau owner) {
        this.jeu = jeu;
        this.p = p;
        this.c = c;
        this.charac = charac;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
                    // TRÈS IMPORTANT : On arrête l'animation pour libérer la mémoire
                    owner.resetActionVariables(jeu, p);
                    System.out.println("Zone d'invocation cliquée : On joue " + c.getName());
                    c.executerCarte(p, jeu, null, charac);
                    event.consume();
    }
}
