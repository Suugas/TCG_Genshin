package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import javafx.event.EventHandler;

public class SummonsFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.cards.Summons owner;

    public SummonsFinishedController(fr.cordonnier.tcg.models.jeu.Jeu jeu, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.cards.Summons owner) {
        this.jeu = jeu;
        this.p = p;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            jeu.plt.grid.applyCss();
            jeu.plt.grid.layout();

            Character cible = jeu.plt.getOtherPlayer(p).getFront();

            if (cible != null) {
                final double startX = owner.getPos()[0];
                final double startY = owner.getPos()[1];
                double endX = cible.getPos()[0];
                double endY = cible.getPos()[1];

                owner.activation_hit(jeu, p, cible, startX, startY, endX, endY);

                // Dégâts standard (pour tous sauf 5003 qui a son propre calcul)
                int degatsFinaux = cible.calculDmgReceived(owner.damage, owner.element, p, jeu);
                cible.pv -= degatsFinaux;
                jeu.plt.updateCharac(jeu, () -> {});
                jeu.testFin();
            }
    }
}
