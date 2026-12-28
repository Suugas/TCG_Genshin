package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.modelsBis.state.*;
import java.util.*;

/** Toutes les données d'une partie. Le siège 0 est le joueur qui commence. */
public class GameState {
    public enum Phase { MULLIGAN, SELECT, ROLL, ACTION, OVER }

    private final PlayerState[] players;
    public final Random random;
    public Phase phase = Phase.MULLIGAN;
    public int round = 1;
    public int turn = 0;
    public int nextStarter = -1;

    public GameState(PlayerState p0, PlayerState p1, Random random) {
        this.players = new PlayerState[]{p0, p1};
        this.random = random;
    }

    public PlayerState player(int seat) { return players[seat]; }
    public PlayerState opponent(PlayerState p) { return players[1 - p.seat]; }
    public PlayerState localPlayer() { return players[0].local ? players[0] : players[1]; }

    public void draw(PlayerState p, int n) {
        for (int i = 0; i < n && p.handCount < PlayerState.MAX_HAND; i++) {
            if (p.deckCount <= 0) return;
            p.deckCount--;
            if (p.local) p.hand.add(p.deck.remove(random.nextInt(p.deck.size())));
            p.handCount++;
        }
    }

    public void createDie(PlayerState p, Element e) { if (p.local) p.dice.add(e); }

    public Element randomFace() { return Element.values()[random.nextInt(Element.FACES)]; }

    public void removeFromHand(PlayerState p, CardInfo card) {
        if (p.local) p.hand.remove(card);
        p.handCount--;
    }
}
