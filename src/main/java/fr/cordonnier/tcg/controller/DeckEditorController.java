package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.persistence.DeckData;
import fr.cordonnier.tcg.views.*;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.util.Arrays;

public class DeckEditorController {
    private final AppController app;
    private final DeckEditorView view = new DeckEditorView();
    private DeckData deck;

    public DeckEditorController(AppController app) { this.app = app; }

    public void open() {
        view.back.setOnAction(e -> close());
        view.create.setOnAction(e -> select(app.decks.create(view.newName.getText().trim())));
        select(app.decks.all().getFirst());
        app.show(view);
    }

    private void close() {
        app.decks.save();
        app.showMenu();
    }

    private void select(DeckData selected) {
        deck = selected;
        view.deckList.getChildren().clear();
        for (DeckData d : app.decks.all()) {
            Button b = new Button(d.name);
            b.setOnAction(e -> select(d));
            view.deckList.getChildren().add(b);
        }
        showContent();
    }

    private void showContent() {
        view.content.characters.getChildren().clear();
        view.content.cards.getChildren().clear();
        for (int i = 0; i < deck.characterIds.size(); i++) {
            int slot = i;
            CharacterInfo info = CharacterInfo.get(deck.characterIds.get(i));
            CharacterView v = new CharacterView(info.id, info.name);
            v.update(new Fighter(info.id));
            v.setOnMouseClicked(e -> pickCharacter(slot));
            view.content.characters.getChildren().add(v);
        }
        for (int i = 0; i < DeckData.CARDS; i++) view.content.cards.getChildren().add(cardSlot(i));
    }

    private javafx.scene.Node cardSlot(int slot) {
        CardInfo card = slot < deck.cardIds.size() ? CardInfo.byId(deck.cardIds.get(slot)) : null;
        javafx.scene.Node node = card == null ? new CardBackView(90) : new CardView(card, 90, card.cost);
        node.setOnMouseClicked(e -> pickCard(slot));
        return node;
    }

    private void pickCharacter(int slot) {
        FlowPane choices = new FlowPane(10, 10);
        Stage popup = popup(choices);
        for (CharacterList id : CharacterList.values()) {
            CharacterView v = new CharacterView(id, CharacterInfo.get(id).name);
            v.update(new Fighter(id));
            v.setOnMouseClicked(e -> setCharacter(popup, slot, id));
            choices.getChildren().add(v);
        }
        popup.show();
    }

    private void setCharacter(Stage popup, int slot, CharacterList id) {
        popup.close();
        if (id != CharacterList.EXEMPLE && deck.characterIds.contains(id)) {
            view.message.setText("Personnage déjà présent.");
            return;
        }
        deck.characterIds.set(slot, id);
        showContent();
    }

    private void pickCard(int slot) {
        FlowPane choices = new FlowPane(10, 10);
        Stage popup = popup(choices);
        for (CardInfo card : CardInfo.values()) {
            CardView v = new CardView(card, 100, card.cost);
            v.setOnMouseClicked(e -> setCard(popup, slot, card));
            choices.getChildren().add(v);
        }
        popup.show();
    }

    private void setCard(Stage popup, int slot, CardInfo card) {
        popup.close();
        long cryo = deck.characterIds.stream().filter(c -> CharacterInfo.get(c).element == Element.CRYO).count();
        if (card == CardInfo.WOVEN_ICE && cryo < 2) {
            view.message.setText("Il faut au moins 2 personnages Cryo.");
        } else if (card == CardInfo.PROPHECY_OF_SUBMERSION && !deck.characterIds.contains(CharacterList.MONA)) {
            view.message.setText("Il faut Mona dans le deck.");
        } else {
            while (deck.cardIds.size() <= slot) deck.cardIds.add(0);
            deck.cardIds.set(slot, card.id);
            showContent();
        }
    }

    private Stage popup(FlowPane choices) {
        Stage popup = new Stage();
        popup.initOwner(app.stage);
        popup.initModality(Modality.APPLICATION_MODAL);
        ScrollPane scroll = new ScrollPane(choices);
        scroll.setFitToWidth(true);
        choices.setStyle("-fx-padding: 15; -fx-background-color: #2c3e50;");
        popup.setScene(new Scene(scroll, 850, 600));
        return popup;
    }
}
