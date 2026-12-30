package fr.cordonnier.tcg.models.character.characters.mona;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;

import java.util.List;

public class mona_skill_1 extends Skill {
    public mona_skill_1() {
        super(
                "mona_skill_1",
                "Mirror Reflection of Doom",
                "Deals 1 Hydro DMG, summons 1 Reflection.\n\nReflection\nWhen your active character receives DMG: Decrease DMG taken by 1.\nUsage(s): 1. When the Usage is depleted, this card will not be discarded.\nEnd Phase: Discard this card, deal 1 Hydro DMG.",
                List.of(new Cost(Element.HYDRO, 3)),
                DgtType.HYDRO,
                1,
                0,
                true
        );
    }

    @Override
    public void lancerSkill(Character charac, Player p, GameEngine engine) {
        Character playingCharacter = p.getFront();

        DgtType typeEffectif = this.dgtType;

        int dmg = this.dmg + playingCharacter.calculDmgBuff(typeEffectif, p);

        // Illusory Bubble — double les dégâts si skill
        if (playingCharacter.getEffect(EffectType.Illusory_Bubble_Buff) != null) {
            dmg *= 2;
            playingCharacter.listEffect
                    .removeIf(e -> e.getType() == EffectType.Illusory_Bubble_Buff);
        }

        resoudre(dmg, typeEffectif, charac, p, engine,
                () -> {
                    Card cardReflection = engine.getCardById(5003);
                    if (cardReflection != null) {
                        p.useCard(new fr.cordonnier.tcg.models.cards.Summons(
                                cardReflection, 1, 1, DgtType.HYDRO), engine, null);
                        engine.board().updateSumm(engine, p);
                    } else System.err.println("Carte 5003 (Reflection) introuvable !");

                    // Sacrificial Sword — 1 dé élémentaire après skill_1 (Once per Round)
                    Effect sacrificial = playingCharacter.getEffect(EffectType.Sacrificial_Sword);
                    if (sacrificial != null && sacrificial.status == 0) {
                        p.getPool().getPool().add(new Dice(playingCharacter.element));
                        engine.board().updatePool(p, engine);
                        sacrificial.status = 1;
                    }

                    // When the Crane Returned
                    if (p.conditions.getOrDefault(Condition.CRANE_EFFECT, false)) {
                        p.conditions.put(Condition.CRANE_EFFECT, false);
                        Character next = p.getNextCharacter();
                        if (next != null) p.switchFront(next, engine);
                    }
                }
        );
    }
}
