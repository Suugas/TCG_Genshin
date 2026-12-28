package fr.cordonnier.tcg.modelsBis.state;

import java.util.*;

/**
 * Un joueur. La main, la pioche et les dés ne sont connus que sur la machine
 * de leur propriétaire : pour l'adversaire on ne garde que handCount.
 */
public class PlayerState {
    public static final int MAX_HAND = 10;
    public static final int MAX_ZONE = 4;

    public final int seat;
    public final boolean local;
    public final List<Fighter> fighters = new ArrayList<>();
    public int active = -1;
    public final List<CardInfo> hand = new ArrayList<>();
    public final List<CardInfo> deck = new ArrayList<>();
    public int handCount;
    /** Taille de la pioche, connue des deux machines. */
    public int deckCount;
    public final List<Element> dice = new ArrayList<>();
    public final List<Summon> summons = new ArrayList<>();
    public final List<Support> supports = new ArrayList<>();
    public final List<CostReduction> switchReductions = new ArrayList<>();
    public boolean craneReady, leaveItToMe, monaPassiveUsed, endedRound, ready;

    public PlayerState(int seat, boolean local, List<CharacterList> characters, List<CardInfo> cards) {
        this.seat = seat;
        this.local = local;
        characters.forEach(c -> fighters.add(new Fighter(c)));
        deck.addAll(cards);
        deckCount = cards.size();
    }

    public Fighter front() { return active < 0 ? null : fighters.get(active); }

    public Fighter fighter(CharacterList id) {
        return fighters.stream().filter(f -> f.id() == id).findFirst().orElse(null);
    }

    public boolean alive() { return fighters.stream().anyMatch(Fighter::isAlive); }

    /** Indice du prochain personnage vivant, ou de l'actif s'il n'y en a pas d'autre. */
    public int nextAlive() {
        for (int j = 1; j < fighters.size(); j++) {
            int i = (active + j) % fighters.size();
            if (fighters.get(i).isAlive()) return i;
        }
        return active;
    }
}
