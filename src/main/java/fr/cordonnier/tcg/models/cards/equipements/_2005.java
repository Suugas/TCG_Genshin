package fr.cordonnier.tcg.models.cards.equipements;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.views.*;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.TypeEquipement;
import fr.cordonnier.tcg.models.character.Character;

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
    public void executerCarte(Player p, GameEngine engine, Card card, Character c)
    {
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        engine.board().cardClicked = false;

        List<Cost> coutEffectif = Cost.appliquerReduction(this.getCost(), p.getFront().costReductions);

        Runnable action = () -> {
            engine.sendToNet((CommandCodec.useCard(getId(), card, c, engine)));
            afterExec(p, engine, card, c).run();
        };

        if (DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) != null
                || coutEffectif.getFirst().getElement() == Element.MATCHING) {
            engine.displayDiceSelector(p, coutEffectif, true, action, new CardDescriptionView(this));
        } else {
            System.out.println("Vous n'avez pas assez de dés pour jouer la carte " + this.getName());
        }
    }

    @Override
    public Runnable afterExec(Player p, GameEngine engine, Card card, Character charac)
    {
        return () -> {
            engine.board().displayPlayingCard(this, p, engine, () -> {
                p.getFront().costReductions.forEach(cr -> {
                    if (cr.estDisponible()) cr.consommer();
                });
                p.useCard(this, engine, charac);
                engine.board().updateMainP(engine, p);
            });
        };
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character charac) {
        CostReduction reduction = new CostReduction(List.of(new Cost(Element.HYDRO, 1)), 1, 1);
        charac.costReductions.add(reduction);
        this.costReductionRef = reduction;
    }
}
