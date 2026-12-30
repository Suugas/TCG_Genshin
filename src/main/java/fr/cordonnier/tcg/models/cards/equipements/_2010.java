package fr.cordonnier.tcg.models.cards.equipements;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.effect.effects.Sacrificial_Sword;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.TypeEquipement;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;

import java.util.List;

public class _2010 extends EquipementCard {
    public _2010() throws Exception
    {
        super(
                2010,
                "Sacrificial Sword",
                "The character deals +1 DMG.\nAfter the character uses an Elemental Skill: Create 1 Elemental Die of the same Elemental Type as this character. (Once per Round)\n(Only Sword Characters can equip this. A character can equip a maximum of 1 Weapon)",
                true,
                List.of(new Cost(Element.MATCHING, 3)),
                TypeEquipement.WEAPON
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character charac)
    {
        // +1 DMG géré dans calculDmgBuff via l'effet
        charac.listEffect.add(
                new Sacrificial_Sword().configure(1, -1, EffectTag.BUFF)
        );
    }
}
