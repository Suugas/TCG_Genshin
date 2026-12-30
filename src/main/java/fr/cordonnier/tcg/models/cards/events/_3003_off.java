package fr.cordonnier.tcg.models.cards.events;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.character.Character;

import java.util.List;

public class _3003_off extends EventCard {

    public _3003_off() throws Exception {
        super(
                3003,
                "Yumemi Style Special Snacks",
                "When this card enters your Hand: If your active character's HP is above 5, deal 1 Anemo DMG. Otherwise, heal them for 2 HP. After this effect is applied, draw 1 card and then discard this card.",
                true,
                List.of(new Cost(Element.MATCHING, 0))
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card ca, Character charac) {

    }

}