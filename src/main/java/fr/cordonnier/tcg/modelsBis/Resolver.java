package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.modelsBis.game_events.GameEvent;
import java.util.*;
import java.util.function.Consumer;

/** File des étapes de règles restant à exécuter. */
public class Resolver {
    private final Deque<Consumer<List<GameEvent>>> steps = new ArrayDeque<>();
    private boolean waitingForChoice;

    public void add(Consumer<List<GameEvent>> step)   { steps.addLast(step); }
    public void react(Consumer<List<GameEvent>> step) { steps.addFirst(step); }
    public void pause()  { waitingForChoice = true; }
    public void resume() { waitingForChoice = false; }
    public boolean isWaiting() { return waitingForChoice; }
    public void clear()  { steps.clear(); waitingForChoice = false; }

    public List<GameEvent> run() {
        List<GameEvent> events = new ArrayList<>();
        while (!waitingForChoice && !steps.isEmpty()) steps.poll().accept(events);
        return events;
    }
}
