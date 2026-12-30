package fr.cordonnier.tcg.models.character.characters.ganyu;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.effect.effects.Ice_Lotus;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;

import java.util.List;

public class ganyu_skill_1 extends Skill {
    public ganyu_skill_1(){
        super(
                "ganyu_skill_1",
                "Trail of the Qilin",
                "Deals 1 Cryo DMG, creates 1 Ice Lotus.\n\nIce Lotus\nWhen your active character receives DMG: Decreases DMG taken by 1.\nUsage(s): 2",
                List.of(new Cost(Element.CRYO, 3)),
                DgtType.CRYO,
                1,
                0,
                true
        );
    }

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
                    // ✅ Ganyu skill_1 — Trail of the Qilin : Ice Lotus (shield 2 usages)
                    Effect iceLotus = playingCharacter.getEffect(EffectType.Ice_Lotus);
                    if (iceLotus == null) {
                        playingCharacter.listEffect.add(
                                new Ice_Lotus().configure(2, -1, EffectTag.SHIELD));
                    } else {
                        iceLotus.setValue(2);
                    }
                    engine.board().updateCharac(engine, () -> {});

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
