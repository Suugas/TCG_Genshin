package fr.cordonnier.tcg.models.character.characters.ganyu;

import fr.cordonnier.tcg.animations.Animation;
import fr.cordonnier.tcg.animations.ProjectileAnimation;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.utils.ActionManager;
import javafx.animation.*;
import javafx.util.Duration;

import java.util.List;

public class ganyu_atk_2 extends Skill {
    public ganyu_atk_2(){
        super(
                "ganyu_atk_2",
                "Frostflake Arrow",
                "Deals 2 Cryo DMG, deals 2 Piercing DMG to all opposing characters on standby.",
                List.of(new Cost(Element.CRYO, 5)),
                DgtType.CRYO,
                2,
                0,
                true
        );
    }

    @Override
    protected Animation creerAnimation(Character attaquant, Character cible, Player p, GameEngine engine, DgtType type) {
        return new ProjectileAnimation(engine, p, attaquant, cible, type);
    }

    public void lancerSkill(Character charac, Player p, GameEngine engine) {
        Character playingCharacter = p.getFront();

        DgtType typeEffectif = this.dgtType;

        int dmg = this.dmg + playingCharacter.calculDmgBuff(typeEffectif, p);

        resoudre(dmg, typeEffectif, charac, p, engine,
                () -> {
                    // ✅ Ganyu atk_2 — Frostflake Arrow : 2 PIERCING sur le banc adverse
                    for (Character c : engine.board().getOtherPlayer(p).getCharac()) {
                        if (c != null && c != charac && c.pv > 0) {
                            c.pv -= c.calculDmgReceived(2, DgtType.PIERCING, p, engine);
                        }
                    }
                    engine.board().updateCharac(engine, () -> {});
                }
        );
    }
}
