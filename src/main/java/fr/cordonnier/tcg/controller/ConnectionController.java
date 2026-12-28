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
import fr.cordonnier.tcg.net.NetworkClient;
import fr.cordonnier.tcg.net.Protocol;
import fr.cordonnier.tcg.persistence.DeckData;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Choix du deck, salon, échange des decks, puis relais des messages vers la partie. */
public class ConnectionController implements NetworkClient.Listener {
    private final AppController app;
    private final DeckSelectionView selection;
    private final WaitingView waiting = new WaitingView();
    private NetworkClient network;
    private GameController game;
    private DeckData deck;
    private String pseudo;
    private int seat;

    public ConnectionController(AppController app) {
        this.app = app;
        this.deck = app.decks.all().getFirst();
        this.selection = new DeckSelectionView(deck.characterIds);
    }

    public void open() {
        selection.back.setOnAction(e -> app.showMenu());
        selection.choose.setOnAction(e -> pickDeck());
        selection.play.setOnAction(e -> askRoom());
        selection.mode.setTooltip(new javafx.scene.control.Tooltip("Le jeu local n'est pas disponible."));
        app.show(selection, 800, 600);
    }

    private Stage popup(javafx.scene.Parent root, String title, double width, double height) {
        Stage popup = new Stage();
        popup.initOwner(app.stage);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle(title);
        popup.setScene(width > 0 ? new Scene(root, width, height) : new Scene(root));
        popup.show();
        return popup;
    }

    private void pickDeck() {
        DeckPickerView picker = new DeckPickerView();
        Stage popup = popup(picker, "Sélection du deck pour Joueur 2", 850, 600);
        for (DeckData d : app.decks.all())
            picker.addDeck(d.name, d.characterIds).setOnMouseClicked(e -> picked(d, popup));
    }

    private void picked(DeckData chosen, Stage popup) {
        deck = chosen;
        selection.show(chosen.characterIds);
        popup.close();
    }

    private void askRoom() {
        RoomView room = new RoomView();
        Stage popup = popup(room, "Connexion au serveur", 0, 0);
        popup.setResizable(false);
        room.valid.setOnAction(e -> connect(room, popup));
    }

    private void connect(RoomView view, Stage popup) {
        pseudo = view.pseudo.getText().trim();
        String room = view.room.getText().trim();
        if (pseudo.isEmpty()) {
            view.error.setText("Le pseudo ne peut pas être vide.");
            return;
        }
        if (!room.matches("[1-9][0-9]{3}")) {
            view.error.setText("ID invalide.");
            return;
        }
        popup.close();
        app.stage.setTitle("Connexion");
        app.show(waiting, 700, 500);
        network = new NetworkClient(this);
        network.connect(pseudo, Integer.parseInt(room));
    }

    private void leave() {
        if (network != null) network.close();
        network = null;
        app.stage.setFullScreen(false);
        app.showMenu();
    }

    @Override
    public void onConnected() { waiting.waiting(); }

    @Override
    public void onError(String message) {
        if (network == null) return;
        waiting.error(message);
        if (game != null) app.show(waiting, 700, 500);
    }

    @Override
    public void onMessage(String line) {
        if (line.startsWith("start.")) {
            seat = line.substring(6).equals(pseudo) ? 0 : 1;
            waiting.starting();
            network.send(encodeDeck(deck));
        } else if (line.startsWith("deck.")) {
            startGame(line);
        } else if (game != null) {
            Command c = Protocol.decode(line, 1 - seat);
            if (c != null) game.receive(c);
        }
    }

    static String encodeDeck(DeckData d) {
        return "deck." + String.join(":", d.characterIds.stream().map(Enum::name).toList())
                + "." + String.join(":", d.cardIds.stream().map(String::valueOf).toList());
    }

    private void startGame(String line) {
        String[] parts = line.split("\\.");
        List<CharacterList> theirs = Arrays.stream(parts[1].split(":")).map(CharacterList::valueOf).toList();
        List<CardInfo> cards = deck.cardIds.stream().map(CardInfo::byId).filter(Objects::nonNull).toList();
        PlayerState me = new PlayerState(seat, true, deck.characterIds, cards);
        PlayerState foe = new PlayerState(1 - seat, false, theirs, List.of());
        foe.deckCount = (int) Arrays.stream(parts[2].split(":")).map(Integer::parseInt)
                .filter(id -> CardInfo.byId(id) != null).count();
        GameState state = new GameState(seat == 0 ? me : foe, seat == 0 ? foe : me, new Random());
        GameView view = new GameView(seat);
        game = new GameController(new GameEngine(state), view, network::send, this::leave);
        Delay.later(() -> enterGame(view));
    }

    private void enterGame(GameView view) {
        var screen = javafx.stage.Screen.getPrimary().getBounds();
        app.show(view, screen.getWidth(), screen.getHeight());
        app.stage.setFullScreen(true);
        Delay.later(game::start);
    }
}
