package fr.cordonnier.tcg.models.cards.events;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.character.Character;

import java.util.List;

public class _3033 extends EventCard {

    public _3033() throws Exception {
        super(
                3033,
                "Quick Knit",
                "Choose one Summon on your side and grant it +1 Usage(s).",
                true,
                List.of(new Cost(Element.MATCHING, 1))
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card ca, Character charac) {
        Summons cible = (Summons) ca;
        cible.setDuration(cible.getDuration() + 1);
        engine.board().updateSumm(engine, p);
    }

}