package fr.cordonnier.tcg.models.character.characters.keqing;

import fr.cordonnier.tcg.models.effect.Infusion;

import fr.cordonnier.tcg.models.cards.equipements._2011;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.modelsBis.GameEngine;

import java.util.List;

public class Keqing_skill_1 extends Skill {
    public Keqing_skill_1() {
        super(
                "Keqing_skill_1",
                "Stellar Restoration",
                "Deals 3 Electro DMG, creates 1 Lightning Stiletto.\n" +
                        "Lightning Stiletto\n" +
                        "Combat Action: Switch your Keqing in to be your active character and immediately use Stellar Restoration once. This instance of Stellar Restoration will grant Keqing Electro Infusion without creating another Lightning Stiletto.\n" +
                        "(When Keqing uses Stellar Restoration with this card in Hand: Instead of creating another Lightning Stiletto, discard this card and Keqing gains Electro Infusion)\n" +
                        "Electro Infusion\n" +
                        "When the character to which it is attached to deals Physical Damage, it will be turned into Electro DMG.\n" +
                        "Duration (Rounds): 2",
                List.of(
                        new Cost(Element.ELECTRO, 3)
                ),
                DgtType.ELECTRO,
                3,
                0,
                true
        );
    }

    /** Stylet en main : on le consomme pour l'infusion. Sinon on en crée un. */
    @Override
    protected void apresImpact(Character cible, Player p, GameEngine engine) {
        Card stylet = p.getMain().stream().filter(c -> c.getId() == _2011.ID).findFirst().orElse(null);
        if (stylet != null) {
            p.getMain().remove(stylet);
            infuser(p.getFront());
        } else if (p.getMain().size() < 10) {
            try {
                p.getMain().add(new _2011());
            } catch (Exception e) {
                throw new IllegalStateException("Impossible de créer le Lightning Stiletto", e);
            }
        }
        engine.board().updateMainP(engine, p);
        super.apresImpact(cible, p, engine);
    }

    /** Version jouée par la carte Lightning Stiletto : infusion, et pas de nouveau stylet. */
    public void lancerAvecStylet(Character cible, Player p, GameEngine engine) {
        Character keqing = p.getFront();
        DgtType type = keqing.modifyDgtType(this.dgtType, this.id, p, engine);
        int degats = keqing.applyDamageEffects(this.dmg, type, this.id, p, engine);
        resoudre(degats, type, cible, p, engine, () -> {
            infuser(keqing);
            super.apresImpact(cible, p, engine);
        });
    }

    private void infuser(Character keqing) {
        // Une nouvelle infusion remplace l'ancienne (la durée repart à 2).
        keqing.listEffect.removeIf(e -> e instanceof Infusion);
        keqing.listEffect.add(new Infusion(Element.ELECTRO, 2));
    }
}
