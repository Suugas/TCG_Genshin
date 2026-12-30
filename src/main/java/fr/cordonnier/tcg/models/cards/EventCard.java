package fr.cordonnier.tcg.models.cards;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.views.*;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.utils.ActionManager;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class EventCard extends Card{

    // Constructeur vide pour Jackson (JSON)
    public EventCard() throws Exception {
        super();
    }

    public EventCard(int id, String name, String description, boolean drawable, List<Cost> cost) throws Exception {
        super(
                id,
                name,
                description,
                drawable,
                cost
        );
    }

    // 1. Le constructeur de copie spécifique à Summons
    public EventCard(EventCard s) {
        super(s); // Appelle Card(Card c) pour copier l'ID, le nom et le coût
    }

    // 2. On écrase la méthode copier()
    @Override
    public EventCard copier() {
        // Renvoie un vrai objet Summons !
        return new EventCard(this);
    }

    @Override
    public void executerCarte(Player p, GameEngine engine, Card card, Character charac)
    {
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        engine.board().cardClicked = false;

        // ✅ Même correction ici
        List<Cost> coutEffectif = Cost.appliquerReduction(this.getCost(), p.getFront().costReductions);

        Runnable action = () -> {
            engine.sendToNet((CommandCodec.useCard(getId(), card, charac, engine)));
            afterExec(p, engine, card, charac).run();
        };

        if (Cost.calculerQte(coutEffectif) == 0) {
            action.run();
        } else if (DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) != null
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
                p.useCard(this, engine, null);
                engine.board().updateMainP(engine, p);
                engine.board().updateCharac(engine, () -> {
                });
                onPlay(p, engine, card, charac);
            });
        };
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card ca, Character charac)
    {}

    public void onStartEndPhase(Player p, GameEngine engine)
    {}
}
