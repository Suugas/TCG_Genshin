package fr.cordonnier.tcg.models.cards;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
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
        // Les cartes Event n'ont pas d'état propre : on recrée la VRAIE classe de la carte
        // (_3031, _3001, ...) pour conserver sa méthode activation().
        // Sans ça, la copie était un EventCard générique dont l'effet était vide.
        try {
            Card carte = Card.getCard(getId());
            if (carte instanceof EventCard event) return event;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new EventCard(this);
    }

    @Override
    public void executerCarte(Player p, Jeu jeu, Card card, Character charac)
    {
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        jeu.plt.cardClicked = false;

        // ✅ Même correction ici
        List<Cost> coutEffectif = Cost.appliquerReduction(this.getCost(), p.getFront().costReductions);

        Runnable action = () -> {
            String carte = "null";
            String character = "null";
            if (card != null) carte = (jeu.getPlayerHoldCard(card) == jeu.p1 ? 0 : 1) + ":" + jeu.getProvenanceCard(card) + ":" + card.getId();
            if (charac != null) character = jeu.getPlayerHoldCharac(charac) + ":" + charac.id;
            jeu.sendToNet("card." + getId() + "." + carte + "." + character);
            afterExec(p, jeu, card, charac).run();
        };

        if (Cost.calculerQte(coutEffectif) == 0) {
            action.run();
        } else if (DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) != null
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
                p.useCard(this, jeu, null);
                jeu.plt.updateMainP(jeu, p);
                jeu.plt.updateCharac(jeu, () -> {
                });
                activation(p, jeu, card, charac);
            });
        };
    }

    @Override
    public void activation(Player p, Jeu jeu, Card ca, Character charac)
    {}

    public void onStartEndPhase(Player p, Jeu jeu)
    {}
}