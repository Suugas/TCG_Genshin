package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.models.Deck;
import fr.cordonnier.tcg.models.GameEvent;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.util.Arrays;

/** Traduit les commandes de l'adversaire en appels au moteur. */
public class GameController {
    private final GameEngine engine;

    public GameController(GameEngine engine) {
        this.engine = engine;
    }

    public void submit(Command command) {
        if (isLegal(command)) execute(command);
        else System.err.println("Commande refusée : " + command);
    }

    private Player opponent() { return engine.p1; }
    private Player local() { return engine.p2; }

    private boolean isLegal(Command command) {
        return switch (command) {
            case UseSkill c -> opponent().getFront() != null && local().getFront() != null
                    && opponent().getFront().getSkillById(c.skillId()) != null;
            case ChooseCharacter c -> {
                Character next = opponent().getCharacterById(c.character());
                yield next != null && next != opponent().getFront();
            }
            case UseCard c -> engine.getCardFrom(engine.getCollectionCards(), c.cardId()) != null;
            case PassTurn c -> true;
            case PhaseOver c -> true;
            case LoadDeck c -> c.characters().size() == 3;
            case StartGame c -> false; // géré par le salon (Network)
        };
    }

    private void execute(Command command) {
        switch (command) {
            case UseSkill c -> engine.useOpponentSkill(opponent().getFront().getSkillById(c.skillId()));
            case ChooseCharacter c -> chooseCharacter(c);
            case UseCard c -> useCard(c);
            case PassTurn c -> engine.passTurn(opponent());
            case PhaseOver c -> engine.opponentFinishedPhase();
            case LoadDeck c -> loadDeck(c);
            case StartGame c -> {}
        }
    }

    private void chooseCharacter(ChooseCharacter c) {
        Player opponent = opponent();
        Character next = opponent.getCharacterById(c.character());
        opponent.effectuerSwitch(engine, next, () -> opponent.switchFront(next, engine));
        if (local().getFront() != null && engine.gameState == 0) {
            ActionManager actionManager = new ActionManager();
            actionManager.ajouterAction(fin -> {
                PauseTransition pause = new PauseTransition(Duration.seconds(
                        Announcer.getAnnouncer(Announcer.START_ROUND, engine, engine.board().getPlayingPlayer())));
                pause.setOnFinished(e -> fin.run());
                pause.play();
            });
            actionManager.jouerProchaineAction(() -> engine.rollPhase(engine::declencherStartBattle));
        }
    }

    private void useCard(UseCard c) {
        Card target = null;
        Character character = null;
        if (c.card() != null) {
            Player p = engine.getPlayers()[c.card().player()];
            target = switch (c.card().zone()) {
                case "main" -> p.getCardMainById(c.card().cardId());
                case "summ" -> p.getCardSummById(c.card().cardId());
                case "supp" -> p.getCardSuppById(c.card().cardId());
                default -> null;
            };
        }
        if (c.character() != null) {
            character = engine.getPlayers()[c.character().player()].getCharacterById(c.character().character());
        }
        engine.getCardFrom(engine.getCollectionCards(), c.cardId()).copier()
                .afterExec(opponent(), engine, target, character).run();
    }

    private void loadDeck(LoadDeck c) {
        Character[] characters = c.characters().stream().map(Character::getCharacter).toArray(Character[]::new);
        Card[] cards = c.cards().stream().map(id -> engine.getCardById(id).copier()).toArray(Card[]::new);
        engine.p1.setDeck(new Deck(characters, cards));
    }
}
