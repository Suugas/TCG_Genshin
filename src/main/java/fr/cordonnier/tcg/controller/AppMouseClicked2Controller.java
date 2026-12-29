package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import java.awt.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.utils.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import fr.cordonnier.tcg.*;
import javafx.event.EventHandler;

public class AppMouseClicked2Controller implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.Deck deckActu;
    private final fr.cordonnier.tcg.models.cards.Card nouvelleCarte;
    private final javafx.stage.Stage selectionStage;
    private final int indexDansDeck;
    private final fr.cordonnier.tcg.App owner;

    public AppMouseClicked2Controller(fr.cordonnier.tcg.models.Deck deckActu, fr.cordonnier.tcg.models.cards.Card nouvelleCarte, javafx.stage.Stage selectionStage, int indexDansDeck, fr.cordonnier.tcg.App owner) {
        this.deckActu = deckActu;
        this.nouvelleCarte = nouvelleCarte;
        this.selectionStage = selectionStage;
        this.indexDansDeck = indexDansDeck;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent e) {
                            if (owner.deckContientCarte(deckActu, nouvelleCarte.getId()) && nouvelleCarte.getId() != 0) {
                                System.out.println("Carte déjà présente dans le deck !");
                            } else {
                                String message = owner.getAddableMessage(nouvelleCarte, deckActu);
                                if (message != null) {
                                    Label msgLabel = new Label(message);
                                    msgLabel.setStyle("-fx-background-color: rgba(0,0,0,0.8);-fx-text-fill: red;-fx-font-size: 16px;-fx-font-weight: bold;-fx-padding: 10 20;-fx-background-radius: 5;");
                                    StackPane overlay = (StackPane) selectionStage.getScene().getRoot();
                                    overlay.getChildren().add(msgLabel);
                                    PauseTransition pause = new PauseTransition(Duration.seconds(2));
                                    pause.setOnFinished(ev -> overlay.getChildren().remove(msgLabel));
                                    pause.play();
                                } else {
                                    deckActu.ajouterCard(nouvelleCarte.getId(), indexDansDeck, owner.listCards);
                                    selectionStage.close();
                                    owner.rafraichirInterfaceDeck(deckActu);
                                }
                            }
    }
}
