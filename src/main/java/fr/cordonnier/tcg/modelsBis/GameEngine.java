package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.models.Deck;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

/** Applique les actions de l'adversaire. Dans ce sens, l'adversaire est toujours le joueur 0. */
public class GameEngine {
    private final Jeu jeu;

    public GameEngine(Jeu jeu) {
        this.jeu = jeu;
    }

    private Player opponent() { return jeu.getApp().getPlayers()[0]; }
    private Player local() { return jeu.getApp().getPlayers()[1]; }

    public boolean isLegal(Command command) {
        return switch (command) {
            case UseSkill c -> opponent().getFront() != null && local().getFront() != null
                    && opponent().getFront().getSkillById(c.skillId()) != null;
            case ChooseCharacter c -> {
                Character next = opponent().getCharacterById(c.character());
                yield next != null && next != opponent().getFront();
            }
            case UseCard c -> jeu.getCardFrom(jeu.getCollectionCards(), c.cardId()) != null;
            case PassTurn c -> true;
            case PhaseOver c -> true;
            case LoadDeck c -> c.characters().size() == 3;
            case StartGame c -> false; // géré par le salon (Network)
        };
    }

    public void execute(Command command) {
        switch (command) {
            case UseSkill c -> opponent().getFront().getSkillById(c.skillId())
                    .lancerSkill(local().getFront(), opponent(), jeu);
            case ChooseCharacter c -> chooseCharacter(c);
            case UseCard c -> useCard(c);
            case PassTurn c -> opponent().endRound(jeu, jeu.plt);
            case PhaseOver c -> opponent().over = true;
            case LoadDeck c -> loadDeck(c);
            case StartGame c -> {}
        }
    }

    private void chooseCharacter(ChooseCharacter c) {
        Player opponent = opponent();
        Character next = opponent.getCharacterById(c.character());
        opponent.effectuerSwitch(jeu, next, () -> opponent.switchFront(next, jeu));
        if (local().getFront() != null && jeu.gameState == 0) {
            ActionManager actionManager = new ActionManager();
            actionManager.ajouterAction(fin -> {
                PauseTransition pause = new PauseTransition(Duration.seconds(
                        Announcer.getAnnouncer(Announcer.START_ROUND, jeu, jeu.plt.getPlayingPlayer())));
                pause.setOnFinished(e -> fin.run());
                pause.play();
            });
            actionManager.jouerProchaineAction(() -> jeu.rollPhase(() -> {}));
        }
    }

    private void useCard(UseCard c) {
        Card target = null;
        Character character = null;
        if (c.card() != null) {
            Player p = jeu.getApp().getPlayers()[c.card().player()];
            target = switch (c.card().zone()) {
                case "main" -> p.getCardMainById(c.card().cardId());
                case "summ" -> p.getCardSummById(c.card().cardId());
                case "supp" -> p.getCardSuppById(c.card().cardId());
                default -> null;
            };
        }
        if (c.character() != null) {
            character = jeu.getApp().getPlayers()[c.character().player()].getCharacterById(c.character().character());
        }
        jeu.getCardFrom(jeu.getCollectionCards(), c.cardId()).copier()
                .afterExec(opponent(), jeu, target, character).run();
    }

    private void loadDeck(LoadDeck c) {
        Character[] characters = c.characters().stream().map(Character::getCharacter).toArray(Character[]::new);
        Card[] cards = c.cards().stream().map(id -> jeu.getApp().getCardByID(id).copier()).toArray(Card[]::new);
        jeu.p1.setDeck(new Deck(characters, cards));
    }
}
