package fr.cordonnier.tcg.models.cards.events;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Condition;
import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.character.Character;

import java.util.List;

public class _3007 extends EventCard {

    public _3007() throws Exception {
        super(
                3007,
                "When the Crane Returned",
                "The next time you use a Skill: Switch your next character in to be the active character.",
                true,
                List.of(new Cost(Element.MATCHING, 1))
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card ca, Character charac) {
        p.conditions.put(Condition.CRANE_EFFECT, true);
    }

}