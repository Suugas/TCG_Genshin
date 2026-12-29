package fr.cordonnier.tcg.models.cards.equipements;

import fr.cordonnier.tcg.models.effect.effects.Illusory_Bubble_Buff;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.TypeEquipement;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;

import java.util.List;

public class _2008 extends EquipementCard {
    public _2008() throws Exception {
        super(
                2008,
                "Prophecy of Submersion",
                "Combat Action: When your active character is Mona, equip this card.\n" +
                        "When Mona equips this card, immediately use Stellaris Phantasm once.\n" +
                        "When your Mona, who has this card equipped, is the active character, the Hydro-Related Reactions you trigger deal +2 additional DMG.\n" +
                        "(You must have Mona in your deck to add this card to your deck.)",
                true,
                List.of(new Cost(Element.HYDRO, 3), new Cost(Element.ENERGY, 3)),
                TypeEquipement.TALENT
        );
    }

    @Override
    public void onPlay(Player p, Jeu jeu, Card card, Character charac)
    {
        Player adversaire = jeu.plt.getOtherPlayer(p);
        if (adversaire.getFront() != null) {
            for (Skill s : charac.skills) {
                if (s.getId().equals("ult_1")) {
                    int dmg = s.getDmg() + charac.calculDmgBuff(DgtType.HYDRO, p);

                    // Illusory Bubble si déjà actif
                    if (charac.getEffect(EffectType.Illusory_Bubble_Buff) != null) {
                        dmg *= 2;
                        charac.listEffect
                                .removeIf(e -> e.getType() == EffectType.Illusory_Bubble_Buff);
                    }

                    adversaire.getFront().apply(DgtType.HYDRO);

                    // ✅ Animation sans finTour via la surcharge
                    s.animation(dmg, DgtType.HYDRO, adversaire.getFront(), p, jeu,
                            () -> {
                                // Illusory Bubble créé après l'animation
                                charac.listEffect.add(
                                        new Illusory_Bubble_Buff().configure(1, -1, EffectTag.BUFF));
                                jeu.plt.updateCharac(jeu, () -> {});
                            },
                            () -> {} // ✅ pas de finTour
                    );
                    break;
                }
            }
        }
    }
}
