package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.effect.effects.Flower_Feather;

import java.util.List;

public class _4002 extends SupportCard {

    public _4002() throws Exception {
        super(
                4002,
                "Flower-Feather Clan",
                "After you Discard 2 cards: Your next off-field character gains 1 Flower Feather.\n" +
                        "When a character with Flower Feather becomes active: Recover 1 Elemental Die of the corresponding color.",
                true,
                List.of(new Cost(Element.MATCHING, 0)),
                0, -1,
                TypeSupport.LOCATION
        );
    }

    @Override
    public void nouveauTour(Player p, GameEngine engine, Runnable actionFin) {
        actionFin.run(); // ✅ BUG FIX — était manquant
    }

    // ✅ Quand le joueur défausse une carte → incrémente le compteur
    @Override
    public void onCardDiscarded(Player p, GameEngine engine) {
        if (status != 1) {
            status++;
        } else {
            // 2e défausse → donne 1 Flower_Feather au prochain personnage
            status = 0;
            Character next = p.getNextCharacter();
            if (next != null) {
                Flower_Feather ff = (Flower_Feather) next.getEffect(EffectType.Flower_Feather);
                if (ff == null) {
                    ff = new Flower_Feather();
                    ff.setValue(1);
                    next.listEffect.add(ff);
                } else {
                    ff.setValue(ff.getValue() + 1);
                }
            }
        }
        engine.board().updateSupp(engine, p);
        engine.board().updateCharac(engine, () -> {});
    }

    // ✅ Quand un personnage avec Flower_Feather switch in → donne 1 dé élémentaire
    @Override
    public void onSwitchIn(Character c, Player p, GameEngine engine) {
        Flower_Feather ff = (Flower_Feather) c.getEffect(EffectType.Flower_Feather);
        if (ff != null) {
            if (ff.getValue() <= 1) {
                c.listEffect.removeIf(e -> e.getType() == EffectType.Flower_Feather);
            } else {
                ff.setValue(ff.getValue() - 1);
            }
            p.getPool().getPool().add(new Dice(c.element));
            engine.board().updatePool(p, engine);
        }
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character c) {
        // Carte passive — aucune action immédiate à l'activation
        engine.board().updateSupp(engine, p);
    }
}