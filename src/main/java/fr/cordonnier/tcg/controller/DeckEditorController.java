package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;
import fr.cordonnier.tcg.modelsBis.GameState;
import fr.cordonnier.tcg.modelsBis.GameState.Phase;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.modelsBis.game_events.*;
import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.views.*;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import java.util.*;
import fr.cordonnier.tcg.persistence.DeckData;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Customisation des decks. */
public class DeckEditorController {
    private final AppController app;
    private final DeckEditorView view = new DeckEditorView();

    public DeckEditorController(AppController app) { this.app = app; }

    public void open() {
        view.back.setOnAction(e -> close());
        listDecks();
        app.show(view, 1200, 800);
    }

    private void close() {
        app.decks.save();
        app.showMenu();
    }

    private Stage popup(Parent root, String title, double width, double height) {
        Stage popup = new Stage();
        popup.initOwner(app.stage);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle(title);
        popup.setScene(width > 0 ? new Scene(root, width, height) : new Scene(root));
        popup.show();
        return popup;
    }

    private void listDecks() {
        view.deckList.getChildren().clear();
        for (DeckData d : app.decks.all()) {
            Button b = new Button(d.name);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> show(d));
            view.deckList.getChildren().add(b);
        }
        Button create = DeckEditorView.createDeckButton();
        create.setOnAction(e -> askName());
        view.deckList.getChildren().add(create);
    }

    private void askName() {
        TextField name = new TextField("Nouveau deck");
        Button create = new Button("créer");
        VBox box = new VBox(10, name, create);
        box.setAlignment(javafx.geometry.Pos.CENTER);
        Stage popup = popup(box, "Créer un DECK", 300, 70);
        create.setOnAction(e -> create(name.getText(), popup));
    }

    private void create(String name, Stage popup) {
        DeckData deck = app.decks.create(name);
        listDecks();
        show(deck);
        popup.close();
    }

    private void show(DeckData deck) {
        view.deckName.setText(deck.name);
        view.characters.getChildren().clear();
        view.cards.getChildren().clear();
        for (int i = 0; i < deck.characterIds.size(); i++) {
            int slot = i;
            CharacterTileView tile = new CharacterTileView(CharacterInfo.get(deck.characterIds.get(i)), 150, true);
            tile.setOnMouseClicked(e -> characterDetails(deck, slot));
            view.characters.getChildren().add(tile);
        }
        HBox line = new HBox(10);
        view.cards.getChildren().add(line);
        for (int i = 0; i < DeckData.CARDS; i++) {
            if (i > 0 && i % 5 == 0) view.cards.getChildren().add(line = new HBox(10));
            int slot = i;
            CardInfo card = i < deck.cardIds.size() ? CardInfo.byId(deck.cardIds.get(i)) : null;
            ThumbnailView thumb = new ThumbnailView(card);
            thumb.setOnMouseClicked(e -> cardDetails(deck, slot, card));
            line.getChildren().add(thumb);
        }
    }

    private void characterDetails(DeckData deck, int slot) {
        CharacterInfo info = CharacterInfo.get(deck.characterIds.get(slot));
        DetailsView details = DetailsView.of(info);
        Stage popup = popup(details, "Détails : " + info.name, 0, 0);
        details.change.setOnAction(e -> pickCharacter(deck, slot, popup));
    }

    private void cardDetails(DeckData deck, int slot, CardInfo card) {
        if (card == null) {
            pickCard(deck, slot, null);
            return;
        }
        DetailsView details = DetailsView.of(card);
        Stage popup = popup(details, "Détails : " + card.title, 0, 0);
        details.change.setOnAction(e -> pickCard(deck, slot, popup));
    }

    private void pickCharacter(DeckData deck, int slot, Stage details) {
        details.close();
        CatalogueView catalogue = new CatalogueView(false, 800);
        Stage popup = popup(catalogue, "", 850, 600);
        for (CharacterList id : CharacterList.values()) {
            CharacterTileView tile = new CharacterTileView(CharacterInfo.get(id), 120, false);
            tile.setOnMouseClicked(e -> setCharacter(deck, slot, id, popup));
            catalogue.items.getChildren().add(tile);
        }
    }

    private void setCharacter(DeckData deck, int slot, CharacterList id, Stage popup) {
        if (id != CharacterList.EXEMPLE && deck.characterIds.contains(id)) return;
        deck.characterIds.set(slot, id);
        app.decks.save();
        popup.close();
        show(deck);
    }

    private void pickCard(DeckData deck, int slot, Stage details) {
        if (details != null) details.close();
        CatalogueView catalogue = new CatalogueView(true, 600);
        Stage popup = popup(catalogue, "", 650, 500);
        catalogue.back.setOnAction(e -> popup.close());
        for (CardInfo card : CardInfo.values()) {
            ThumbnailView thumb = new ThumbnailView(card);
            thumb.setOnMouseClicked(e -> setCard(deck, slot, card, catalogue, popup));
            catalogue.items.getChildren().add(thumb);
        }
    }

    private void setCard(DeckData deck, int slot, CardInfo card, CatalogueView catalogue, Stage popup) {
        long cryo = deck.characterIds.stream().filter(c -> CharacterInfo.get(c).element == Element.CRYO).count();
        if (card == CardInfo.WOVEN_ICE && cryo < 2) {
            catalogue.error("You need at least 2 Cryo characters in your deck.");
        } else if (card == CardInfo.PROPHECY_OF_SUBMERSION && !deck.characterIds.contains(CharacterList.MONA)) {
            catalogue.error("You need Mona in your deck.");
        } else {
            while (deck.cardIds.size() <= slot) deck.cardIds.add(0);
            deck.cardIds.set(slot, card.id);
            popup.close();
            show(deck);
        }
    }
}
