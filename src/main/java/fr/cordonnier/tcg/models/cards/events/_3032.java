package fr.cordonnier.tcg.models.cards.events;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Dice;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;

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
    public void activation(Player p, Jeu jeu, Card ca, Character charac) {
        p.getPool().getPool().add(new Dice(Element.OMNI));
        p.getPool().getPool().add(new Dice(Element.OMNI));
        jeu.plt.updatePool(p, jeu);
    }

}