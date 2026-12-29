package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import java.util.List;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuLocalActionController implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.scene.control.Button targetBtn;
    private final javafx.scene.control.Label targetTitle;
    private final javafx.scene.layout.VBox description;
    private final fr.cordonnier.tcg.models.Player p;
    private final java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser;
    private final java.util.List<fr.cordonnier.tcg.models.cards.Card> mainDeDepart;
    private final int[] cartesARepiocher;
    private final int indexJoueur;
    private final boolean[] joueursPrets;
    private final javafx.scene.layout.BorderPane mainUI;
    private final javafx.scene.layout.Pane layerAnimations;
    private final java.lang.Runnable fin;
    private final fr.cordonnier.tcg.models.jeu.JeuLocal owner;

    public JeuLocalActionController(javafx.scene.control.Button targetBtn, javafx.scene.control.Label targetTitle, javafx.scene.layout.VBox description, fr.cordonnier.tcg.models.Player p, java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser, java.util.List<fr.cordonnier.tcg.models.cards.Card> mainDeDepart, int[] cartesARepiocher, int indexJoueur, boolean[] joueursPrets, javafx.scene.layout.BorderPane mainUI, javafx.scene.layout.Pane layerAnimations, java.lang.Runnable fin, fr.cordonnier.tcg.models.jeu.JeuLocal owner) {
        this.targetBtn = targetBtn;
        this.targetTitle = targetTitle;
        this.description = description;
        this.p = p;
        this.cartesADefausser = cartesADefausser;
        this.mainDeDepart = mainDeDepart;
        this.cartesARepiocher = cartesARepiocher;
        this.indexJoueur = indexJoueur;
        this.joueursPrets = joueursPrets;
        this.mainUI = mainUI;
        this.layerAnimations = layerAnimations;
        this.fin = fin;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                    targetBtn.setDisable(true);
                    targetBtn.setText("En attente de l'adversaire...");
                    targetTitle.setOpacity(0.3);
                    description.setVisible(false);

                    p.getPioche().addAll(cartesADefausser);
                    mainDeDepart.removeAll(cartesADefausser);
                    p.getMain().addAll(mainDeDepart);
                    cartesARepiocher[indexJoueur] = cartesADefausser.size();

                    joueursPrets[indexJoueur] = true;

                    // Quand les deux joueurs ont validé
                    if (joueursPrets[0] && joueursPrets[1]) {
                        owner.gameWindow.getChildren().removeAll(mainUI, layerAnimations);
                        owner.fog.setVisible(false);

                        owner.plt.updateMain(owner);

                        int[] valideFinPioche = {0};
                        Runnable testFinPioche = () -> {
                            if (valideFinPioche[0] == 0) valideFinPioche[0]++;
                            else fin.run();
                        };

                        if (cartesARepiocher[0] > 0) owner.plt.listPlayers[0].piocherCard(cartesARepiocher[0], owner, testFinPioche);
                        else testFinPioche.run();

                        if (cartesARepiocher[1] > 0) owner.plt.listPlayers[1].piocherCard(cartesARepiocher[1], owner, testFinPioche);
                        else testFinPioche.run();
                    }
    }
}
