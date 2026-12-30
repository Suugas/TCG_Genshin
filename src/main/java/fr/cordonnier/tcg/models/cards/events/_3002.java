package fr.cordonnier.tcg.models.cards.events;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.effect.effects.Called_In_For_Cleanup;

import java.util.List;

public class _3002 extends EventCard {

    public _3002() throws Exception {
        super(
                3002,
                "\"Called In For Cleanup\"",
                "Your active character will deal +1 DMG the next time they deal DMG. (Can stack. Max +2)",
                true,
                List.of(new Cost(Element.MATCHING, 0))
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card ca, Character charac) {
        Called_In_For_Cleanup effet = (Called_In_For_Cleanup) p.getFront().getEffect(EffectType.Called_In_For_Cleanup);
        if (effet == null) {
            effet = new Called_In_For_Cleanup();
            p.getFront().applyEffect(effet);
        } else {
            effet.setValue(Math.min(2, effet.getValue() + 1)); // max +2
        }
        engine.board().updateCharacPlayer(p, engine, () -> {});
    }

}