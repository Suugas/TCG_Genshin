package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.modelsBis.commands.ChooseCharacter;
import fr.cordonnier.tcg.modelsBis.commands.UseSkill;
import fr.cordonnier.tcg.modelsBis.game_events.GameEvent;

import java.util.List;

public class GameState {
    private int round;
    private final List<Player> players;

    public GameState(Player p1, Player p2) {
        this.round = 1;
        this.players = List.of(p1, p2);
    }

    public void useSkill(UseSkill c, List<GameEvent> events){

    }

    public void switchTo(ChooseCharacter c){

    }

    public List<Player> getPlayers() {
        return players;
    }
}
