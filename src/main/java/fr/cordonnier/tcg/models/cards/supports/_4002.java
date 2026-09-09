package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;

import java.util.List;

public class _4002 extends SupportCard {

    public _4002() throws Exception {
        super(
                4002,
                "Flower-Feather Clan",
                "After you Discard 2 cards: Your next off-field character gains 1 stack of \"The next time this character switches to become your active character, recover 1 Elemental Die of the corresponding color.\" (Can stack. Triggers 1 stack each time.)",
                true,
                List.of(new Cost(Element.MATCHING, 0)),
                0,
                -1,
                TypeSupport.LOCATION
        );
    }

    @Override
    public void nouveauTour(Player p, Jeu jeu, Runnable actionFin) {
        if (duration > 0) {
            duration -= 1;
        }
    }

    @Override
    public void activation(Player p, Jeu jeu, Card card, Character c) {
        Runnable reset = () -> {
            jeu.plt.updateSupp(jeu, p);
            jeu.plt.updateCharac(jeu, () -> {
            });
        };
        if (status != 1) status++;
        else {
            status = 0;
            if (p.getNextCharacter().getEffect(EffectType.Flower_Feather) == null)
                p.getNextCharacter().listEffect.add(new Effect(EffectType.Flower_Feather, 1, -1, 0, EffectTag.BUFF));
            else
                p.getNextCharacter().getEffect(EffectType.Flower_Feather).setValue(p.getNextCharacter().getEffect(EffectType.Flower_Feather).getValue() + 1);
        }
        reset.run();
    }
}
