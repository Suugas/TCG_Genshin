package fr.cordonnier.tcg.models.character.characters.kamisato_ayaka;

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

    public void lancerSkill(Character charac, Player p, GameEngine engine) {
        Character playingCharacter = p.getFront();

        DgtType typeEffectif = this.dgtType;

        int dmg = this.dmg + playingCharacter.calculDmgBuff(typeEffectif, p);

        resoudre(dmg, typeEffectif, charac, p, engine,
                () -> {
                    // Ult Ayaka → Frostflake Seki no To
                    Card cardSeki = engine.getCardById(5002);
                    if (cardSeki != null) {
                        p.useCard(new fr.cordonnier.tcg.models.cards.Summons(
                                cardSeki, 2, 2, DgtType.CRYO), engine, null);
                        engine.board().updateSumm(engine, p);
                    } else System.err.println("Carte 5002 (Frostflake Seki no To) introuvable !");
                }
        );
    }
}