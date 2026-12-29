package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.modelsBis.commands.*;

import java.util.ArrayList;
import java.util.Arrays;

/** Seul endroit qui connaît le format des messages réseau. */
public final class CommandCodec {
    private CommandCodec() {}

    public static String encode(Command command) {
        return switch (command) {
            case UseSkill c -> "skill." + c.skillId();
            case ChooseCharacter c -> "switch." + c.character().name();
            case PassTurn c -> "endRound";
            case PhaseOver c -> "over";
            case UseCard c -> "card." + c.cardId()
                    + "." + (c.card() == null ? "null" : c.card().player() + ":" + c.card().zone() + ":" + c.card().cardId())
                    + "." + (c.character() == null ? "null" : c.character().player() + ":" + c.character().character().name());
            case StartGame c -> "start." + c.starter();
            case LoadDeck c -> throw new IllegalArgumentException("Le deck est envoyé par Deck.toString()");
        };
    }

    /** Renvoie null pour un message inconnu. */
    public static Command decode(String message) {
        String[] parts = message.split("\\.");
        return switch (parts[0]) {
            case "skill" -> new UseSkill(parts[1]);
            case "switch" -> new ChooseCharacter(CharacterList.getCharacterList(parts[1]));
            case "endRound" -> new PassTurn();
            case "over" -> new PhaseOver();
            case "start" -> new StartGame(parts[1]);
            case "card" -> {
                CardTarget card = null;
                CharacterTarget character = null;
                if (!parts[2].equals("null")) {
                    String[] t = parts[2].split(":");
                    card = new CardTarget(Integer.parseInt(t[0]), t[1], Integer.parseInt(t[2]));
                }
                if (!parts[3].equals("null")) {
                    String[] t = parts[3].split(":");
                    character = new CharacterTarget(Integer.parseInt(t[0]), CharacterList.getCharacterList(t[1]));
                }
                yield new UseCard(Integer.parseInt(parts[1]), card, character);
            }
            case "deck" -> new LoadDeck(
                    Arrays.stream(parts[1].split(":")).filter(s -> !s.isBlank()).map(s -> CharacterList.getCharacterList(s.equals("null") ? "EXEMPLE" : s)).toList(),
                    new ArrayList<>(Arrays.stream(parts[2].split(":")).filter(s -> !s.isBlank()).map(s -> s.equals("null") ? 0 : Integer.parseInt(s)).toList()));
            default -> null;
        };
    }

    /** Construit la commande d'une carte jouée localement, avec les cibles vues par l'adversaire. */
    public static UseCard useCard(int cardId, Card target, Character character, Jeu jeu) {
        CardTarget cardTarget = null;
        CharacterTarget characterTarget = null;
        for (Player p : jeu.getApp().getPlayers()) {
            // Chez l'adversaire, les deux joueurs sont inversés.
            int mirrored = p == jeu.p1 ? 1 : 0;
            for (Card c : p.getMain()) if (c == target) cardTarget = new CardTarget(mirrored, "main", c.getId());
            for (Card c : p.getSup()) if (c == target) cardTarget = new CardTarget(mirrored, "supp", c.getId());
            for (Card c : p.getSum()) if (c == target) cardTarget = new CardTarget(mirrored, "summ", c.getId());
            for (Character c : p.getCharac()) if (c == character) characterTarget = new CharacterTarget(mirrored, c.id);
        }
        return new UseCard(cardId, cardTarget, characterTarget);
    }
}
