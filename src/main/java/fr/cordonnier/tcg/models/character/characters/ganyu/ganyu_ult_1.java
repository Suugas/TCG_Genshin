package fr.cordonnier.tcg.models.character.characters.ganyu;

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
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.jeu.JeuCoop;

import java.util.List;

public class ganyu_ult_1 extends Skill {
    public ganyu_ult_1(){
        super(
                "ganyu_ult_1",
                "Celestial Shower",
                "Deals 2 Cryo DMG, deals 1 Piercing DMG to all opposing characters on standby, summons 1 Sacred Cryo Pearl.\n\nSacred Cryo Pearl\nEnd Phase: Deal 1 Cryo DMG, deal 1 Piercing DMG to all opposing characters on standby.\nUsage(s): 2",
                List.of(
                        new Cost(Element.CRYO, 3),
                        new Cost(Element.ENERGY, 3)),
                DgtType.CRYO,
                2,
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
        if (giveUltStack) {
            playingCharacter.stackUlt++;
            System.out.println("[ENERGY] " + playingCharacter.name + " stackUlt = " + playingCharacter.stackUlt);
        }

        jeu.skillSelected = null;
        jeu.plt.grid.applyCss();
        jeu.plt.grid.layout();

        final DgtType typeEffectifFinal = typeEffectif;
        this.animation(dmg, typeEffectifFinal, charac, p, jeu,
                () -> {
                    // ✅ Ganyu ult_1 — Celestial Shower : 1 PIERCING banc + Sacred Cryo Pearl
                    for (fr.cordonnier.tcg.models.character.Character c : jeu.plt.getOtherPlayer(p).getCharac()) {
                        if (c != null && c != charac && c.pv > 0) {
                            c.pv -= c.calculDmgReceived(1, DgtType.PIERCING, p, jeu);
                        }
                    }
                    Card pearl = jeu.getApp().getCardByID(5004);
                    if (pearl != null) {
                        p.useCard(new fr.cordonnier.tcg.models.cards.Summons(
                                pearl, 2, 1, DgtType.CRYO), jeu, null);
                        jeu.plt.updateSumm(jeu, p);
                    } else System.err.println("Carte 5004 (Sacred Cryo Pearl) introuvable !");
                    jeu.plt.updateCharac(jeu, () -> {});
                },
                () -> jeu.plt.finTour(jeu)
        );
    }
}
