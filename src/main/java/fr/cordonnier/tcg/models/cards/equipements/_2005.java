package fr.cordonnier.tcg.models.cards.equipements;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.TypeEquipement;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;

import java.util.List;

public class _2005 extends EquipementCard {

    public _2005() throws Exception
    {
        super(
                2005,
                "Broken Rime's Echo",
                "When you play a Talent card or a Character uses a Skill: Spend 1 less Cryo Die. (Once per Round)\n(A character can equip a maximum of 1 Artifact)",
                true,
                List.of(new Cost(Element.UNALIGNED, 2)),
                TypeEquipement.ARTEFACT
        );
    }

    @Override
    public void executerCarte(Player p, Jeu jeu, Card card, Character c)
    {
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        jeu.plt.cardClicked = false;

        List<Cost> coutEffectif = Cost.appliquerReduction(this.getCost(), p.getFront().costReductions);

        Runnable action = () -> {
            String carte = "null";
            String character = "null";
            if (card != null) carte = (jeu.getPlayerHoldCard(card) == jeu.p1 ? 0 : 1) + ":" + jeu.getProvenanceCard(card) + ":" + card.getId();
            if (c != null) character = jeu.getPlayerHoldCharac(c) + ":" + c.id;
            jeu.sendToNet("card." + getId() + "." + carte + "." + character);
            afterExec(p, jeu, card, c).run();
        };

        if (DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) != null
                || coutEffectif.getFirst().getElement() == Element.MATCHING) {
            jeu.displayDiceSelector(p, coutEffectif, true, action, getDescription());
        } else {
            System.out.println("Vous n'avez pas assez de dés pour jouer la carte " + this.getName());
        }
    }

    @Override
    public Runnable afterExec(Player p, Jeu jeu, Card card, Character charac)
    {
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
