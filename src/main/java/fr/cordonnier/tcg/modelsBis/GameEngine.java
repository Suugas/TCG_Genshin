package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.modelsBis.commands.ChooseCharacter;
import fr.cordonnier.tcg.modelsBis.commands.Command;
import fr.cordonnier.tcg.modelsBis.commands.UseSkill;
import fr.cordonnier.tcg.modelsBis.game_events.GameEvent;

import java.util.List;

public class GameEngine{
    private final GameState state;   // joueurs, PV, dés, invocations
    private final Resolver resolver;  // ce qui reste à faire

    public GameEngine(Player p1, Player p2) {
        state = new GameState(p1, p2);
        resolver = new Resolver();
    }

    public boolean isLegal(Command c) {
        // est-ce son tour ? a-t-il assez de dés ? (à écrire)
        return true;
    }

    public List<GameEvent> execute(Command c) {
        switch (c) {
            case UseSkill s ->
                    resolver.add(events -> state.useSkill(s, events));
            case ChooseCharacter ch -> {
                state.switchTo(ch);
                resolver.resume();
            }
            default -> throw new IllegalStateException("Unexpected value: " + c);
        }
        return resolver.run();   // applique les règles et renvoie ce qui s'est passé
    }
}
