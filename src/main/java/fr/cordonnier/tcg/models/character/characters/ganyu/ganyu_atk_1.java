package fr.cordonnier.tcg.models.character.characters.ganyu;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.jeu.JeuCoop;
import fr.cordonnier.tcg.utils.ActionManager;
import javafx.animation.*;
import javafx.util.Duration;

import java.util.List;

public class ganyu_atk_1 extends Skill {
    public ganyu_atk_1() {
        super(
                "ganyu_atk_1",
                "Liutian Archery",
                "Deals 2 Physical DMG.",
                List.of(new Cost(Element.CRYO, 1),
                        new Cost(Element.UNALIGNED, 2)
                ),
                DgtType.PHYSICAL,
                2,
                0,
                true
        );
    }

    @Override
    public void lancerSkill(Character charac, Player p, Jeu jeu) {
        if (jeu instanceof JeuCoop && p.isPlaying()) ((JeuCoop)jeu).getNetwork().send(CommandCodec.encode(new UseSkill(getId())));
        Character playingCharacter = p.getFront();

        DgtType typeEffectif = this.dgtType;

        int dmg = this.dmg + playingCharacter.calculDmgBuff(typeEffectif, p);

        charac.apply(typeEffectif);
        if (giveUltStack) {
            playingCharacter.stackUlt++;
            System.out.println("[ENERGY] " + playingCharacter.name + " stackUlt = " + playingCharacter.stackUlt);
        }

        jeu.skillSelected = null;
        jeu.plt.grid.applyCss();
        jeu.plt.grid.layout();

        final DgtType typeEffectifFinal = typeEffectif;
        this.animation(dmg, typeEffectifFinal, charac, p, jeu, () -> {}, () -> jeu.plt.finTour(jeu));
    }
}
