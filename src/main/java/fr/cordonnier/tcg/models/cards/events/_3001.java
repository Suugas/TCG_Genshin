package fr.cordonnier.tcg.models.cards.events;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Deck;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.utils.ActionManager;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class _3001 extends EventCard {

    public _3001() throws Exception {
        super(
                3001,
                "\"An Adventure Through the Morning Mist\"",
                "Put at most 2 cards with the lowest cost in your Hand at the bottom of your deck, then draw the same number of cards.\nAfter this card is Discarded: Adventure once.",
                true,
                List.of(new Cost(Element.MATCHING, 0))
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card ca, Character charac) {
        if (!p.getMain().isEmpty()) {
            List<Card> mainTriee = Deck.trierParCoutCrois(new ArrayList<>(p.getMain()));
            List<Card> listADefausse = new ArrayList<>();
            listADefausse.add(mainTriee.getFirst());
            if (mainTriee.size() >= 2) {
                listADefausse.add(mainTriee.get(1));
            }
            ActionManager effet3001 = new ActionManager();
            effet3001.ajouterAction(fin -> {
                p.defausser(listADefausse, engine);
                PauseTransition attente = new PauseTransition(Duration.millis(1500));
                attente.setOnFinished(e -> fin.run()); // "L'attente est finie, passe à la suite !"
                attente.play();
            });
            effet3001.jouerProchaineAction(() -> {p.piocherCard(listADefausse.size(), engine, ()->{});
            });
        }
    }

}