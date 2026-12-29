package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import java.awt.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.utils.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import fr.cordonnier.tcg.*;
import javafx.event.EventHandler;

public class AppMouseClicked3Controller implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.Deck deckActu;
    private final fr.cordonnier.tcg.models.character.Character nouveauPerso;
    private final int indexDansDeck;
    private final javafx.stage.Stage selectionStage;
    private final fr.cordonnier.tcg.App owner;

    public AppMouseClicked3Controller(fr.cordonnier.tcg.models.Deck deckActu, fr.cordonnier.tcg.models.character.Character nouveauPerso, int indexDansDeck, javafx.stage.Stage selectionStage, fr.cordonnier.tcg.App owner) {
        this.deckActu = deckActu;
        this.nouveauPerso = nouveauPerso;
        this.indexDansDeck = indexDansDeck;
        this.selectionStage = selectionStage;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent e) {
                if (owner.deckContientPerso(deckActu, nouveauPerso.id) && !(nouveauPerso.id == CharacterList.EXEMPLE)) {
                    System.out.println("Personnage déjà présent !");
                } else {
                    deckActu.ajouterCharacter(nouveauPerso.id, indexDansDeck, owner.listCharacs);
                    deckActu.saveDeck();
                    selectionStage.close();
                    owner.rafraichirInterfaceDeck(deckActu);
                }
    }
}
