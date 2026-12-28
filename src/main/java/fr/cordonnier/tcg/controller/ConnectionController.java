package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;
import fr.cordonnier.tcg.modelsBis.GameState;
import fr.cordonnier.tcg.modelsBis.commands.Command;
import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.net.NetworkClient;
import fr.cordonnier.tcg.net.Protocol;
import fr.cordonnier.tcg.persistence.DeckData;
import fr.cordonnier.tcg.views.ConnectionView;
import fr.cordonnier.tcg.views.GameView;
import java.util.*;

/** Connexion au salon, échange des decks, puis relais des messages vers la partie. */
public class ConnectionController implements NetworkClient.Listener {
    private final AppController app;
    private final ConnectionView view;
    private NetworkClient network;
    private GameController game;
    private DeckData deck;
    private String pseudo;
    private int seat;

    public ConnectionController(AppController app) {
        this.app = app;
        this.view = new ConnectionView(app.decks.all());
    }

    public void open() {
        view.connect.setOnAction(e -> connect());
        view.back.setOnAction(e -> quit());
        app.show(view);
    }

    private void connect() {
        pseudo = view.pseudo.getText().trim();
        String room = view.room.getText().trim();
        if (pseudo.isEmpty() || !room.matches("[1-9][0-9]{3}")) {
            view.status.setText("Pseudo vide ou ID de salon invalide.");
            return;
        }
        deck = app.decks.all().get(Math.max(0, view.deck.getSelectionModel().getSelectedIndex()));
        view.connect.setDisable(true);
        view.status.setText("Connexion...");
        network = new NetworkClient(this);
        network.connect(pseudo, Integer.parseInt(room));
    }

    private void quit() {
        if (network != null) network.close();
        network = null;
        app.showMenu();
    }

    @Override
    public void onConnected() { view.status.setText("En attente d'un adversaire..."); }

    @Override
    public void onError(String message) {
        if (network == null) return;
        view.status.setText(message);
        view.connect.setDisable(false);
        app.show(view);
    }

    @Override
    public void onMessage(String line) {
        if (line.startsWith("start.")) {
            seat = line.substring(6).equals(pseudo) ? 0 : 1;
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
        foe.deckCount = (int) Arrays.stream(parts[2].split(":")).map(Integer::parseInt).filter(id -> CardInfo.byId(id) != null).count();
        GameState state = new GameState(seat == 0 ? me : foe, seat == 0 ? foe : me, new Random());
        GameView gameView = new GameView(seat);
        app.show(gameView);
        game = new GameController(new GameEngine(state), gameView, network::send, this::quit);
    }
}
