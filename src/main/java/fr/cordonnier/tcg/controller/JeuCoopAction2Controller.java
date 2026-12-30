package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import java.util.List;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopAction2Controller implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.scene.control.Button valid;
    private final javafx.scene.control.Label labelTitre;
    private final javafx.scene.layout.VBox description;
    private final fr.cordonnier.tcg.models.Player p;
    private final java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser;
    private final java.util.List<fr.cordonnier.tcg.models.cards.Card> mainDeDepart;
    private final int[] cartesARepiocher;
    private final int indexJoueur;
    private final java.util.List<javafx.scene.image.ImageView> imagesCartes;
    private final javafx.scene.layout.Pane layerCartes;
    private final boolean[] joueursPrets;
    private final javafx.scene.layout.GridPane layerUIBackground;
    private final javafx.scene.layout.GridPane layerDescriptions;
    private final java.lang.Runnable fin;
    private final fr.cordonnier.tcg.views.CoopGameView owner;

    public JeuCoopAction2Controller(javafx.scene.control.Button valid, javafx.scene.control.Label labelTitre, javafx.scene.layout.VBox description, fr.cordonnier.tcg.models.Player p, java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser, java.util.List<fr.cordonnier.tcg.models.cards.Card> mainDeDepart, int[] cartesARepiocher, int indexJoueur, java.util.List<javafx.scene.image.ImageView> imagesCartes, javafx.scene.layout.Pane layerCartes, boolean[] joueursPrets, javafx.scene.layout.GridPane layerUIBackground, javafx.scene.layout.GridPane layerDescriptions, java.lang.Runnable fin, fr.cordonnier.tcg.views.CoopGameView owner) {
        this.valid = valid;
        this.labelTitre = labelTitre;
        this.description = description;
        this.p = p;
        this.cartesADefausser = cartesADefausser;
        this.mainDeDepart = mainDeDepart;
        this.cartesARepiocher = cartesARepiocher;
        this.indexJoueur = indexJoueur;
        this.imagesCartes = imagesCartes;
        this.layerCartes = layerCartes;
        this.joueursPrets = joueursPrets;
        this.layerUIBackground = layerUIBackground;
        this.layerDescriptions = layerDescriptions;
        this.fin = fin;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                    valid.setDisable(true);
                    valid.setText("En attente de l'adversaire...");
                    labelTitre.setOpacity(0.3);
                    description.setVisible(false); // On cache la bulle quand on a validé

                    // 1. Remettre les cartes défaussées dans la pioche
                    p.getPioche().addAll(cartesADefausser);

                    // 2. Ne garder que les cartes non défaussées
                    mainDeDepart.removeAll(cartesADefausser);
                    p.getMain().addAll(mainDeDepart);

                    // 3. Mémoriser combien de cartes ce joueur devra repiocher
                    cartesARepiocher[indexJoueur] = cartesADefausser.size();

                    // 4. Nettoyer l'affichage
                    for(ImageView img : imagesCartes) layerCartes.getChildren().remove(img);
                    joueursPrets[indexJoueur] = true;

                    // --- QUAND LES DEUX JOUEURS ONT VALIDÉ ---
                    if (joueursPrets[0] && joueursPrets[1]) {
                        owner.gameWindow.getChildren().removeAll(layerUIBackground, layerCartes, layerDescriptions);
                        owner.fog.setVisible(false);

                        // On met à jour sans provoquer le crash de DicePool
                        owner.plt.updateMain(owner.engine);

                        int[] valideFinPioche = {0};
                        Runnable testFinPioche = () -> {
                            if (valideFinPioche[0] == 0) valideFinPioche[0]++;
                            else fin.run();
                        };

                        // 🌟 REPIOCHE DYNAMIQUE AVEC ANIMATION 🌟
                        if (cartesARepiocher[0] > 0) {
                            owner.plt.listPlayers[0].piocherCard(cartesARepiocher[0], owner.engine, testFinPioche);
                        }else testFinPioche.run();
                        if (cartesARepiocher[1] > 0) {
                            owner.plt.listPlayers[1].piocherCard(cartesARepiocher[1], owner.engine, testFinPioche);
                        }else testFinPioche.run();
                    }
    }
}
