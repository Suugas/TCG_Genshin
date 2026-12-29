package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import java.util.List;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopAction4Controller implements EventHandler<javafx.event.ActionEvent> {
    private final java.util.List<fr.cordonnier.tcg.models.Cost> costs;
    private final fr.cordonnier.tcg.models.Player p;
    private final boolean conso;
    private final java.lang.Runnable action;
    private final fr.cordonnier.tcg.models.jeu.JeuCoop owner;

    public JeuCoopAction4Controller(java.util.List<fr.cordonnier.tcg.models.Cost> costs, fr.cordonnier.tcg.models.Player p, boolean conso, java.lang.Runnable action, fr.cordonnier.tcg.models.jeu.JeuCoop owner) {
        this.costs = costs;
        this.p = p;
        this.conso = conso;
        this.action = action;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            // 1. Ici, tu pourras appeler ta méthode pour vérifier si p.selectedDices correspond à coutAttendu
            // Pour l'exemple, on va dire que c'est toujours valide si le joueur a sélectionné le bon nombre de dés

            if (DicePool.rechercherDices(costs, p.selectedDices, p) != null) { // Remplace par ta vraie fonction de vérification

                // 2. C'est valide ! On retire les dés sélectionnés de la vraie Pool du joueur
                if (conso) p.getPool().getPool().removeAll(p.selectedDices);
                else p.convertirDiceVoulu(p.selectedDices, owner);
                p.selectedDices.clear();

                // 3. On ferme la fenêtre
                p.skillState = 1;
                owner.gameWindow.getChildren().removeIf(node -> "selectDice".equals(node.getId()));
                owner.fog.setVisible(false);
                owner.plt.updatePlat(owner);
                // 4. LA MAGIE EST ICI : On lance l'action qui était en attente !
                action.run();

            } else {
                System.out.println("Sélection invalide !"); // Tu pourras faire trembler la fenêtre en rouge ici
            }
    }
}
