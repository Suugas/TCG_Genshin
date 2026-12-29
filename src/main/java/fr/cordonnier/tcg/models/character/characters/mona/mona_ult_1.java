package fr.cordonnier.tcg.models.character.characters.mona;

import fr.cordonnier.tcg.models.effect.effects.Illusory_Bubble_Buff;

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

import java.util.List;

public class mona_ult_1 extends Skill {
    public mona_ult_1() {
        super(
                "mona_ult_1",
                "Stellaris Phantasm",
                "Deals 4 Hydro DMG, creates 1 Illusory Bubble.\n\nIllusory Bubble\nWhen dealing Skill DMG: Remove this status and double the DMG dealt for this instance.",
                List.of(new Cost(Element.HYDRO, 3),
                        new Cost(Element.ENERGY, 3)
                ),
                DgtType.HYDRO,
                4,
                0,
                false
        );
    }

    public void lancerSkill(fr.cordonnier.tcg.models.character.Character charac, Player p, Jeu jeu) {
        if (jeu instanceof JeuCoop && p.isPlaying()) ((JeuCoop)jeu).getNetwork().send(CommandCodec.encode(new UseSkill(getId())));
        Character playingCharacter = p.getFront();

        DgtType typeEffectif = this.dgtType;

        int dmg = this.dmg + playingCharacter.calculDmgBuff(typeEffectif, p);

        charac.apply(typeEffectif);
        if (giveUltStack)
            playingCharacter.stackUlt++;

        jeu.skillSelected = null;
        jeu.plt.grid.applyCss();
        jeu.plt.grid.layout();

        final DgtType typeEffectifFinal = typeEffectif;
        this.animation(dmg, typeEffectifFinal, charac, p, jeu,
                () -> {
                    // Ult Mona → Illusory Bubble
                    playingCharacter.listEffect.add(
                            new Illusory_Bubble_Buff().configure(1, -1, EffectTag.BUFF));
                    jeu.plt.updateCharac(jeu, () -> {});
                },
                () -> jeu.plt.finTour(jeu)
        );
    }
}
