package fr.cordonnier.tcg.models.character.characters.mona;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Condition;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

import java.util.List;

public class Mona extends Character {
    public Mona(){
        super(
                CharacterList.MONA,
                "Mona",
                10,
                10,
                List.of(
                        new mona_atk_1(),
                        new mona_skill_1(),
                        new mona_ult_1()
                ),
                Element.HYDRO,
                "catalyst"
                );
    }

    @Override
    public void onSwitchOut(Player p, GameEngine engine, Runnable actionFin) {
        // ✅ Passif Mona — Illusory Torrent (Once per Round)
        if (!p.conditions.getOrDefault(Condition.MONA_PASSIVE_USED, false)) {
            p.conditions.put(Condition.LEAVE_IT_TO_ME, true);
            p.conditions.put(Condition.MONA_PASSIVE_USED, true);
        }
        super.onSwitchOut(p, engine, actionFin);
    }

    @Override
    public void onEndRound(Player p, GameEngine engine, Runnable actionFin) {
        // ✅ Reset du passif Illusory Torrent
        p.conditions.put(Condition.MONA_PASSIVE_USED, false);
        super.onEndRound(p, engine, actionFin);
    }
}
