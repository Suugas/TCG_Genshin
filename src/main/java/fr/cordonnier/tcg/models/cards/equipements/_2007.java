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

public class _2007 extends EquipementCard {

    public _2007() throws Exception {
        super(
                2007,
                "Heart of Depth",
                "When you play a Talent card or a Character uses a Skill: Spend 1 less Hydro Die. (Once per Round)\n" +
                        "Roll Phase: 2 of the starting Elemental Dice you roll are always guaranteed to be Hydro.\n" +
                        "(A character can equip a maximum of 1 Artifact)\n",
                true,
                List.of(new Cost(Element.MATCHING, 2)),
                TypeEquipement.ARTEFACT
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character charac)
    {
        CostReduction reduction = new CostReduction(List.of(new Cost(Element.HYDRO, 1)), 1, 1);
        charac.costReductions.add(reduction);
        this.costReductionRef = reduction;
    }
}
