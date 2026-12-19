package fr.cordonnier.tcg.models.cards.events;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;

import java.util.List;

public class _3031 extends EventCard {
    public _3031() throws Exception {
        super(
                3031,
                "Strategize",
                "Draw 2 cards.",
                true,
                List.of(new Cost(Element.MATCHING, 1))
        );
    }

    @Override
    public void activation(Player p, Jeu jeu, Card ca, Character charac)
    {
        p.piocherCard(2, jeu, () -> {});
    }
}
