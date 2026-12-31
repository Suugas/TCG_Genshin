package fr.cordonnier.tcg.models.character.characters.raiden;

import fr.cordonnier.tcg.animations.Animation;
import fr.cordonnier.tcg.animations.BuffAnimation;
import fr.cordonnier.tcg.animations.ProjectileAnimation;
import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.cards.equipements._2011;
import fr.cordonnier.tcg.models.cards.summons._5005;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.Infusion;
import fr.cordonnier.tcg.modelsBis.GameEngine;

import java.util.List;

public class Raiden_skill_1 extends Skill {
    public Raiden_skill_1() {
        super(
                "Raiden_skill_1",
                "Transcendence: Baleful Omen",
                "Summons 1 Eye of Stormy Judgment\n\n" +
                        "Eye of Stormy Judgment\n" +
                        "End Phase: Deal 1 Electro DMG.\n\n" +
                        "When this Summon is on the field: Your characters' Elemental Bursts deal +1 DMG.\n" +
                        "Usage(s): 3.\n",
                List.of(
                        new Cost(Element.ELECTRO, 3)
                ),
                DgtType.ELECTRO,
                0,
                0,
                true
        );
    }

    @Override
    protected Animation creerAnimation(Character attaquant, Character cible, Player p, GameEngine engine, DgtType type) {
        return new BuffAnimation(engine, attaquant, DgtType.ELECTRO);
    }

    @Override
    public void lancerSkill(Character cible, Player p, GameEngine engine) {
        Character lanceur = p.getFront();
        resoudreSansDegats(p, engine,
                new BuffAnimation(engine, lanceur, dgtType),
                () -> {
            Summons eye = (Summons) p.getCardSummById(5005);
            if (eye != null) p.getSum().remove(eye);
            try {
                p.useCard(new _5005(), engine, lanceur);
            } catch (Exception e) {
                throw new IllegalStateException("La carte 5005 (Sacred Cryo Pearl) n'a pas été trouvé", e);
            }
            engine.board().updateSumm(engine, p);
        });
    }
}
