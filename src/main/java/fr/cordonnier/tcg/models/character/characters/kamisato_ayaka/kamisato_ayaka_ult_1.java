package fr.cordonnier.tcg.models.character.characters.kamisato_ayaka;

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

public class kamisato_ayaka_ult_1 extends Skill {
    public kamisato_ayaka_ult_1() {
        super(
                "kamisato_ayaka_ult_1",
                "Kamisato Art: Soumetsu",
                "Deals 4 Cryo DMG, summons 1 Frostflake Seki no To.\n" +
                        "\n" +
                        "Frostflake Seki no To\n" +
                        "End Phase: Deal 2 Cryo DMG.\n" +
                        "Usage(s): 2",
                List.of(new Cost(Element.CRYO, 3),
                        new Cost(Element.ENERGY, 3)
                ),
                DgtType.CRYO,
                4,
                0,
                true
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
                    // Ult Ayaka → Frostflake Seki no To
                    Card cardSeki = jeu.getApp().getCardByID(5002);
                    if (cardSeki != null) {
                        p.useCard(new fr.cordonnier.tcg.models.cards.Summons(
                                cardSeki, 2, 2, DgtType.CRYO), jeu, null);
                        jeu.plt.updateSumm(jeu, p);
                    } else System.err.println("Carte 5002 (Frostflake Seki no To) introuvable !");
                },
                () -> jeu.plt.finTour(jeu)
        );
    }
}