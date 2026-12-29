package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;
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

public class JeuCoopActionController implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.scene.control.Button valid;
    private final javafx.scene.control.Label labelTitre;
    private final javafx.scene.layout.VBox description;
    private final fr.cordonnier.tcg.models.Player p;
    private final java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser;
    private final java.util.List<fr.cordonnier.tcg.models.cards.Card> mainDeDepart;
    private final int[] cartesARepiocher;
    private final javafx.scene.layout.Pane layerCartes;
    private final javafx.scene.layout.HBox cardsHBox;
    private final boolean[] joueursPrets;
    private final javafx.animation.Timeline pollRemote;
    private final javafx.scene.layout.GridPane layerUIBackground;
    private final javafx.scene.layout.GridPane layerDescriptions;
    private final java.lang.Runnable fin;
    private final fr.cordonnier.tcg.models.jeu.JeuCoop owner;

    public JeuCoopActionController(javafx.scene.control.Button valid, javafx.scene.control.Label labelTitre, javafx.scene.layout.VBox description, fr.cordonnier.tcg.models.Player p, java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser, java.util.List<fr.cordonnier.tcg.models.cards.Card> mainDeDepart, int[] cartesARepiocher, javafx.scene.layout.Pane layerCartes, javafx.scene.layout.HBox cardsHBox, boolean[] joueursPrets, javafx.animation.Timeline pollRemote, javafx.scene.layout.GridPane layerUIBackground, javafx.scene.layout.GridPane layerDescriptions, java.lang.Runnable fin, fr.cordonnier.tcg.models.jeu.JeuCoop owner) {
        this.valid = valid;
        this.labelTitre = labelTitre;
        this.description = description;
        this.p = p;
        this.cartesADefausser = cartesADefausser;
        this.mainDeDepart = mainDeDepart;
        this.cartesARepiocher = cartesARepiocher;
        this.layerCartes = layerCartes;
        this.cardsHBox = cardsHBox;
        this.joueursPrets = joueursPrets;
        this.pollRemote = pollRemote;
        this.layerUIBackground = layerUIBackground;
        this.layerDescriptions = layerDescriptions;
        this.fin = fin;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                owner.sendToNet(CommandCodec.encode(new PhaseOver()));
                valid.setDisable(true);
                valid.setText("En attente de l'adversaire...");
                labelTitre.setOpacity(0.3);
                description.setVisible(false);

                p.getPioche().addAll(cartesADefausser);
                mainDeDepart.removeAll(cartesADefausser);
                p.getMain().addAll(mainDeDepart);

                cartesARepiocher[1] = cartesADefausser.size();

                layerCartes.getChildren().remove(cardsHBox);
                joueursPrets[1] = true;

                if (joueursPrets[0]) {
                    // J1 avait déjà validé — on peut continuer
                    pollRemote.stop();
                    owner.finStartingHand(
                            layerUIBackground, layerCartes, layerDescriptions,
                            cartesARepiocher, fin
                    );
                }
                // sinon on attend le poll
    }
}
