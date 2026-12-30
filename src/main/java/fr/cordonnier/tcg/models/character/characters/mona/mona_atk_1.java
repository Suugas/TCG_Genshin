package fr.cordonnier.tcg.models.character.characters.mona;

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

import java.util.List;

public class mona_atk_1 extends Skill {
    public mona_atk_1() {
        super(
                "mona_atk_1",
                "Ripple of Fate",
                "Deals 1 Hydro DMG.",
                List.of(new Cost(Element.HYDRO, 1),
                        new Cost(Element.UNALIGNED, 2)
                ),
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

        resoudre(dmg, typeEffectif, charac, p, engine,
                () -> {}
        );
    }
}
