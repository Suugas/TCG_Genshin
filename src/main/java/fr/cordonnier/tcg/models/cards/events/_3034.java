package fr.cordonnier.tcg.models.cards.events;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Dice;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.character.Character;

import java.util.List;

public class _3034 extends EventCard {

    public _3034() throws Exception {
        super(
                3034,
                "Elemental Resonance: Woven Ice",
                "Create 1 Cryo Die.\n(You must have at least 2 Cryo characters in your deck to add this card to your deck.)",
                true,
                List.of(new Cost(Element.MATCHING, 0))
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card ca, Character charac) {
        p.getPool().getPool().add(new Dice(Element.CRYO));
        engine.board().updatePool(p, engine);
    }

}