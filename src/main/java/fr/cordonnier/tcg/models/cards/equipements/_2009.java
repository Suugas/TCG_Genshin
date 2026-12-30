package fr.cordonnier.tcg.models.cards.equipements;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.CostReduction;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.TypeEquipement;
import fr.cordonnier.tcg.models.character.Character;

import java.util.List;

public class _2009 extends EquipementCard {
    public _2009() throws Exception {
        super(
                2009,
                "Kanten Senmyou Blessing",
                "The Cryo Elemental Infusion created by your Kamisato Ayaka, who has this card equipped, allows the character to which it is attached to deal +1 Cryo DMG.\n" +
                        "When you switch to Kamisato Ayaka, who has this card equipped: Spend 1 fewer Elemental Die. (Once per Round)\n" +
                        "(You must have Kamisato Ayaka in your deck to add this card to your deck.)",
                true,
                List.of(new Cost(Element.CRYO, 2)),
                TypeEquipement.TALENT
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character charac)
    {
        p.switchReductions.add(new CostReduction(
                List.of(new Cost(Element.UNALIGNED, 1)), 1, 1));
    }
}
