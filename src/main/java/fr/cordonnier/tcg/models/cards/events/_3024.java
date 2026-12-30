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

public class _3024 extends EventCard {

    public _3024() throws Exception {
        super(
                3024,
                "Leave It to Me!",
                "The next time you perform \"Switch Character\": This switch will be considered a Fast Action instead of a Combat Action.",
                true,
                List.of(new Cost(Element.MATCHING, 0))
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card ca, Character charac) {
        p.conditions.put(Condition.LEAVE_IT_TO_ME, true);
    }

}