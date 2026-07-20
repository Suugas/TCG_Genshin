package fr.cordonnier.tcg.models.cards.equipement;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.scene.layout.StackPane;

import java.util.List;

public class _2004 extends EquipementCard {

    public _2004() throws Exception {
        super(
                2004,
                "Wine-Stained Tricorne",
                "When the character uses a Skill or equips a Talent: Spend 1 less Hydro Die. (Once per Round)\n(A character can equip a maximum of 1 Artifact)",
                true,
                List.of(new Cost(Element.UNALIGNED, 2))
        );
    }

    @Override
    public void executerCarte(Player p, Jeu jeu, Card card, Character charac) {

    }

    @Override
    public Runnable afterExec(Player p, Jeu jeu, Card card, Character charac) {
        return () -> {
            jeu.plt.displayPlayingCard(this, p, jeu, () -> {
                p.getFront().costReductions.forEach(cr -> {
                    if (cr.estDisponible()) cr.consommer();
                });
                p.useCard(this, jeu, null);
                jeu.plt.updateMainP(jeu, p);
            });
        };
    }

    @Override
    public void activation(Player p, Jeu jeu, Card card, Character charac) {
        CostReduction reduction = new CostReduction(List.of(new Cost(Element.HYDRO, 1)), 1, 1);
        charac.costReductions.add(reduction);
        this.costReductionRef = reduction;
    }
}
