package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.modelsBis.game_events.GameEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

public class Resolver {
    private final Deque<Consumer<List<GameEvent>>> steps = new ArrayDeque<>();
    private boolean waitingForChoice;

    public void add(Consumer<List<GameEvent>> step)   { steps.addLast(step); }
    public void react(Consumer<List<GameEvent>> step) { steps.addFirst(step); } // effet déclenché

    public void pause()  { waitingForChoice = true; }
    public void resume() { waitingForChoice = false; }

    public List<GameEvent> run() {
        List<GameEvent> events = new ArrayList<>();
        while (!waitingForChoice && !steps.isEmpty()) steps.poll().accept(events);
        return events;
    }
}
