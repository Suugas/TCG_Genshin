package fr.cordonnier.tcg.models.cards;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;

import java.util.List;

/** Emplacement vide d'un deck (identifiant 0). N'entre jamais dans la pioche. */
public class PlaceholderCard extends Card {
    public PlaceholderCard() {
        super(template());
    }

    private static Card template() {
        try {
            return new Card(0, "Exemple", "Emplacement vide", false, List.of(new Cost(Element.UNALIGNED, 0))) {
                @Override public Card copier() { return new PlaceholderCard(); }
                @Override public void onStartEndPhase(Player p, GameEngine engine) {}
                @Override public void onPlay(Player p, GameEngine engine, Card card, Character c) {}
            };
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Override public Card copier() { return new PlaceholderCard(); }
    @Override public void onStartEndPhase(Player p, GameEngine engine) {}
    @Override public void onPlay(Player p, GameEngine engine, Card card, Character c) {}
}
