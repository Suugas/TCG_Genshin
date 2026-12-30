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

public class _3032 extends EventCard {

    public _3032() throws Exception {
        super(
                3032,
                "The Bestest Travel Companion!",
                "Create 2 Omni Element.",
                true,
                List.of(new Cost(Element.UNALIGNED, 2))
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card ca, Character charac) {
        p.getPool().getPool().add(new Dice(Element.OMNI));
        p.getPool().getPool().add(new Dice(Element.OMNI));
        engine.board().updatePool(p, engine);
    }

}