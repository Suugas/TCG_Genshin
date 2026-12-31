package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Network;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;
import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/** Modèle principal d'une partie en ligne : son état, ses règles et toutes les actions des joueurs. */
public class GameEngine {
    private final App app;
    private final Network network;
    private final List<Card> collectionCards = new ArrayList<>();
    private GameDisplay display;

    public final Player p1; // adversaire
    public final Player p2; // joueur local
    public int gameState = 0;
    public boolean atk, skill, ult;
    public Skill skillSelected;
    public Player nextPlayer;
    public int nbRound = 1;
    public boolean entre2Tour = false;
    private int idStartPlayer;

    public GameEngine(App app, Network network) {
        this.app = app;
        this.network = network;
        for (List<Card> cards : app.listCards) collectionCards.addAll(cards);
        this.p1 = app.getPlayers()[0];
        this.p2 = app.getPlayers()[1];
        p1.creerPioche();
        p2.creerPioche();
    }

    /** La vue s'attache elle-même au modèle, avant de construire le plateau. */
    public void attach(GameDisplay display) { this.display = display; }

    public void start(int startPlayer) {
        this.idStartPlayer = startPlayer;
        network.send(p2.getDeck().toString());
        display.launch();
    }

    // ---------------------------------------------------------------- accès à l'affichage
    public CoopBoardView board() { return display.board(); }
    public StackPane window() { return display.window(); }
    public Region fog() { return display.fog(); }
    public ParticleSystem particles() { return display.particles(); }
    public void rollPhase(Runnable then) { display.rollPhase(then); }
    public void displayDiceSelector(Player p, List<Cost> costs, boolean consume, Runnable action, Node description) {
        display.displayDiceSelector(p, costs, consume, action, description);
    }
    public void displayCardSelector(Player p, List<Card> cards, int count, String title) {
        display.displayCardSelector(p, cards, count, title);
    }

    // ---------------------------------------------------------------- actions des joueurs
    public void useSkill(Player p, Skill skill, List<Cost> coutEffectif) {
        Player adversaire = opponentOf(p);
        if (p.playing && adversaire.getFront() != null) {

            // ✅ Bloqué si le front actif est Frozen
            if (p.getFront().isEffectApplied(EffectType.FROZEN)) {
                System.out.println("Skill bloqué : " + p.getFront().name + " est Frozen !");
                return;
            }

            List<Cost> coutDes = new ArrayList<>();
            int coutEnergy = 0;
            for (Cost c : coutEffectif) {
                if (c.getElement() == Element.ENERGY) coutEnergy += c.getQte();
                else coutDes.add(c);
            }

            if (coutEnergy > 0 && p.getFront().stackUlt < coutEnergy) {
                System.out.println("Pas assez d'énergie ! (" + p.getFront().stackUlt + "/" + coutEnergy + ")");
                return;
            }

            final int energyRequired = coutEnergy;
            board().resetActionVariables(this, board().getPlayingPlayer());

            displayDiceSelector(p, coutDes, true, () -> {
                p.getFront().costReductions.forEach(cr -> {
                    if (cr.estDisponible()) cr.consommer();
                });

                if (energyRequired > 0) {
                    p.getFront().stackUlt = 0;
                }

                Character targetCharacter = adversaire.getFront();
                if (targetCharacter != null) resolveSkill(p, skill);
                else System.err.println("Error: No active character to attack.");
            }, new SkillDescriptionView(skill));
        }
    }

    /** Compétence annoncée par l'adversaire : les coûts ont déjà été payés chez lui. */
    public void useOpponentSkill(Skill skill) { resolveSkill(p1, skill); }

    private void resolveSkill(Player attacker, Skill skill) {
        if (isLocal(attacker) && attacker.isPlaying()) sendToNet(new UseSkill(skill.getId()));
        skill.lancerSkill(opponentOf(attacker).getFront(), attacker, this);
    }

    public void switchCharacter(Player p, Character c, Runnable closeMenu) {
        // ✅ Coût de base avec réduction Dawn Winery
        List<Cost> coutBase = List.of(new Cost(Element.UNALIGNED, 1));
        List<Cost> coutEffectif = Cost.appliquerReduction(coutBase, p.switchReductions);

        if (Cost.calculerQte(coutEffectif) > 0 &&
                DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) == null) {
            System.out.println("Pas assez de dés pour switcher !");

            return;
        }

        Runnable effectuerSwitch = () -> {
            // ✅ Consommer la réduction si utilisée
            if (Cost.calculerQte(coutEffectif) < Cost.calculerQte(coutBase)) {
                p.switchReductions.forEach(cr -> { if (cr.estDisponible()) cr.consommer(); });
            }
            sendToNet(new ChooseCharacter(c.id));
            p.effectuerSwitch(this, c, () -> {
                p.boutonSwitchActive = false;
                p.switchFront(c, this);
                c.displaySkillCharac(p, this);
                closeMenu.run();
            });
        };

        if (Cost.calculerQte(coutEffectif) == 0) {
            effectuerSwitch.run(); // ✅ Switch gratuit
        } else {
            displayDiceSelector(p, coutEffectif, true, effectuerSwitch, new javafx.scene.layout.Pane());
        }
    }

    public void chooseCharacter(Player p, Character c, Runnable actionSuivante) {
        if (gameState == 0){
            System.out.println(p);
            p.switchFront(c, this);
            sendToNet(new ChooseCharacter(c.id));
            System.out.println("Carte cliquée : " + c.name + " (ID: " + c.id + ")");
            if (board().getOtherPlayer(p).getFront() != null) {
                ActionManager actionManager = new ActionManager();
                actionManager.ajouterAction(fin -> {
                    PauseTransition pauseDemarrage = new PauseTransition(Duration.seconds(Announcer.getAnnouncer(Announcer.START_ROUND, this, board().getPlayingPlayer())));
                    pauseDemarrage.setOnFinished(done -> fin.run());
                    pauseDemarrage.play();
                });
                actionManager.jouerProchaineAction(() -> {
                    rollPhase(this::declencherStartBattle);
                });
            };
            board().updateCharac(this, () -> {});
            c.displaySkillCharac(p, this);
        }else if (gameState == 2 || gameState == 1){
            System.out.println(p);
            p.switchFront(c, this);
            System.out.println("Carte cliquée : " + c.name + " (ID: " + c.name + ")");
            board().updateCharac(this, () -> {});
            c.displaySkillCharac(p, this);
            actionSuivante.run();
        }
    }

    public void replaceDefeated(Player p, Character c) {
        p.switchFront(c, this);
        board().updateCharac(this, () -> {});
        c.displaySkillCharac(p, this);
    }

    public void playCard(Player p, Card card, Card target, Character character) {
        // Un équipement se pose sur un personnage : sans cible, il n'y a rien à faire.
        if (card instanceof EquipementCard && character == null) {
            System.out.println("Choisissez d'abord le personnage à équiper");
            return;
        }
        card.executerCarte(p, this, target, character);
    }

    public void discardCard(Player p, Card card) {
        displayDiceSelector(p, List.of(new Cost(Element.UNALIGNED, 1)), false, () -> {
            // Ce code ne s'exécutera QUE quand le joueur cliquera sur "Valider" !
            System.out.println("Carte mise à la poubelle : " + card.getName());

            for (SupportCard s : new ArrayList<>(p.getSup())) s.onEvent(new GameEvent.CardDiscarded(p, this));

            p.getMain().remove(card);
            board().updateMain(this);
            p.selectedDices.clear();
        }, new CardDescriptionView(card));
    }

    public void confirmDiceSelection(Player p, List<Cost> costs, boolean conso, Runnable action) {
        // 1. Ici, tu pourras appeler ta méthode pour vérifier si p.selectedDices correspond à coutAttendu
        // Pour l'exemple, on va dire que c'est toujours valide si le joueur a sélectionné le bon nombre de dés

        if (DicePool.rechercherDices(costs, p.selectedDices, p) != null) { // Remplace par ta vraie fonction de vérification

            // 2. C'est valide ! On retire les dés sélectionnés de la vraie Pool du joueur
            if (conso) p.getPool().getPool().removeAll(p.selectedDices);
            else p.convertirDiceVoulu(p.selectedDices, this);
            p.selectedDices.clear();

            // 3. On ferme la fenêtre
            p.skillState = 1;
            window().getChildren().removeIf(node -> "selectDice".equals(node.getId()));
            fog().setVisible(false);
            board().updatePlat(this);
            // 4. LA MAGIE EST ICI : On lance l'action qui était en attente !
            action.run();
        } else {
            System.out.println("Sélection invalide !"); // Tu pourras faire trembler la fenêtre en rouge ici
        }
    }

    public void passTurn(Player player) {
        if (gameState != 1 || entre2Tour) return;
        if (isLocal(player)) sendToNet(new PassTurn());
        entre2Tour = true;

        board().resetActionVariables(this, player);
        board().resetPlayer(this);

        ActionManager manager = new ActionManager();

        if (board().isPlayer1(player)) {
            // --- C'est le joueur 1 qui passe ---
            manager.ajouterAction(fin -> {
                PauseTransition pause = new PauseTransition(
                Duration.seconds(Announcer.getAnnouncer(Announcer.ENDING_ROUND, this, player))
                );
                pause.setOnFinished(e -> fin.run());
                pause.play();
            });
            manager.jouerProchaineAction(() -> {
                board().sablier.getChildren().stream()
                        .filter(n -> "action".equals(n.getId()))
                        .findFirst()
                        .ifPresent(fleche -> ((ImageView) fleche).setRotate(180));
                endTurn();
                if (nextPlayer == null) {
                    nextPlayer = board().listPlayers[0];
                } else {
                    gameState = 2;
                    startEndPhase();
                }
            });
        } else {
            // --- C'est le joueur 2 qui passe ---
            manager.ajouterAction(fin -> {
                PauseTransition pause = new PauseTransition(
                Duration.seconds(Announcer.getAnnouncer(Announcer.ENDING_ROUND, this, player))
                );
                pause.setOnFinished(e -> fin.run());
                pause.play();
            });
            manager.jouerProchaineAction(() -> {
                endTurn();
                if (nextPlayer == null) {
                    nextPlayer = board().listPlayers[1];
                } else {
                    gameState = 2;
                    startEndPhase();
                }
            });
        }
    }

    public void opponentFinishedPhase() { p1.over = true; }

    public void setRolledDice(List<Dice> dice) { p2.getPool().setPool(dice); }

    // ---------------------------------------------------------------- déroulement
    public void endTurn() {
        System.out.println("--- FIN DE TOUR ---");
        window().getChildren().removeIf(node -> "selectDice".equals(node.getId()));

        Player joueurA = board().getPlayingPlayer();
        if (joueurA == null) joueurA = board().listPlayers[0];
        Player joueurActuel = joueurA;

        if (testFin()) return;

        RotateTransition flecheRotation = new RotateTransition(Duration.seconds(0.5), board().sablier.getChildren().get(1));
        Player prochainJoueur;
        if (board().getOtherPlayer(joueurActuel) == nextPlayer) {
            prochainJoueur = joueurActuel;
        } else {
            prochainJoueur = board().getOtherPlayer(joueurActuel);
            flecheRotation.setByAngle(180);
        }

        joueurActuel.skillState = 0;
        joueurActuel.playing = false;
        board().updateCharac(this, () -> {});
        board().resetPlayer(this);

        ActionManager actions = new ActionManager();

        // âœ… Ã‰TAPE 0 : onEndTurn uniquement pour J2 (joueur local)
        // J1 distant gÃ¨re ses propres onEndTurn de son cÃ´tÃ©
        actions.ajouterAction(fin -> {
            if (!board().isPlayer1(joueurActuel)) {
                joueurActuel.finTour(this, fin); // âœ… J2 local â†’ hook onEndTurn
            } else {
                fin.run(); // J1 distant â†’ on ne touche pas Ã  ses persos
            }
        });

        // Ã‰TAPE 1 : Front du joueur actuel mort ?
        actions.ajouterAction(fin -> {
            if (joueurActuel.getFront() != null && !(joueurActuel.getFront().pv > 0)) {
                // âœ… En coop : sÃ©lection seulement si c'est J2 (joueur local)
                if (!board().isPlayer1(joueurActuel)) {
                    requireReplacement(joueurActuel, fin);
                } else {
                    // J1 mort â†’ on attend que le rÃ©seau envoie son switch
                    fin.run();
                }
            } else {
                fin.run();
            }
        });

        // Ã‰TAPE 2 : Front de l'adversaire mort ?
        actions.ajouterAction(fin -> {
            Player adversaire = board().getOtherPlayer(joueurActuel);
            if (adversaire.getFront() != null && !(adversaire.getFront().pv > 0)) {
                // âœ… En coop : sÃ©lection seulement si l'adversaire est J2 (joueur local)
                if (!board().isPlayer1(adversaire)) {
                    requireReplacement(adversaire, fin);
                } else {
                    // J1 adversaire mort â†’ le rÃ©seau gÃ¨re son switch
                    fin.run();
                }
            } else {
                fin.run();
            }
        });

        // Ã‰TAPE 3 : Sablier + annonceur
        actions.ajouterAction(fin -> {
            int duree = 2;
            if (nextPlayer == null)
                    duree = Announcer.getAnnouncer(Announcer.TURN, this, prochainJoueur);
            flecheRotation.play();
            PauseTransition pauseSablier = new PauseTransition(Duration.seconds(0.5));
            pauseSablier.setOnFinished(e -> board().updateSablier(this));
            pauseSablier.play();
            PauseTransition pauseAnnonce = new PauseTransition(Duration.seconds(duree));
            pauseAnnonce.setOnFinished(e -> fin.run());
            pauseAnnonce.play();
        });

        // Ã‰TAPE 4 : Prochain joueur joue
        actions.jouerProchaineAction(() -> {
            prochainJoueur.playing = true;
            prochainJoueur.skillState = board().isPlayer1(prochainJoueur) ? 0 : 1;
            entre2Tour = false;
            board().updateCharac(this, () -> {});
            board().updateSablier(this);   // ✅
            board().updatePlat(this);      // ✅
            board().updateMain(this);      // ✅
        });
    }

    public void requireReplacement(Player p, Runnable finAction) {
        Announcer.getAnnouncer(Announcer.CHOOSING_CHARAC_IF_DEAD, this, p);
        p.getFront().front = false;
        board().updateCharac(this, finAction);
    }

    public void beginActionPhase(Runnable finAction) {
        ActionManager actionSupport = new ActionManager();

        for (Player p : board().listPlayers) {
            for (SupportCard s : new ArrayList<>(p.getSup())) {
                final SupportCard card = s;
                final Player joueur = p;
                actionSupport.ajouterAction(fin -> card.onEvent(new GameEvent.ActionPhaseStart(joueur, this, fin)));
            }
        }
        actionSupport.jouerProchaineAction(() -> {
            if (nextPlayer == null) return;
            Announcer.getAnnouncer(Announcer.TURN, this, nextPlayer);
            gameState = 1;
            nextPlayer.playing = true;
            nextPlayer.skillState = 1;
            nextPlayer = null;
            board().getPlayingPlayer().getFront().displaySkillCharac(board().getPlayingPlayer(), this);
            board().updateSablier(this);
            board().updatePlat(this);
            board().updateMain(this);
            if (finAction != null) finAction.run();
        });
    }

    public void startEndPhase() {
        System.out.println("--- FIN DE MANCHE ---");
        if (testFin()) return;

        for (Player p : board().listPlayers) for (SupportCard s: p.getSup()) s.onEvent(new GameEvent.EndPhase(p, this));

        p1.setPool(new DicePool(0).getPool());
        p2.setPool(new DicePool(0).getPool());

        ActionManager manager = new ActionManager();

        manager.ajouterAction(fin -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(
            Announcer.getAnnouncer(Announcer.END_PHASE, this, null)));
            pause.setOnFinished(e -> fin.run());
            pause.play();
        });

        manager.ajouterAction(fin -> {
            p1.finManche(this, () -> {
                p2.finManche(this, () -> {
                    board().updateSumm(this, p1);
                    board().updateSupp(this, p1);
                    board().updateSumm(this, p2);
                    board().updateSupp(this, p2);

                    if (p1 == nextPlayer) {
                        p1.playing = true; p1.skillState = 1;
                        p2.playing = false; p2.skillState = 0;
                    } else {
                        p1.playing = false; p1.skillState = 0;
                        p2.playing = true; p2.skillState = 1;
                    }

                    gameState = 1;
                    p1.setPool(new DicePool(0).getPool());
                    p2.setPool(new DicePool(0).getPool());
                    board().updatePool(p1, this);
                    board().updatePool(p2, this);
                    board().updateCharac(this, () -> {});
                    nbRound++;
                    fin.run();
                });
            });
        });

        manager.ajouterAction(fin -> {
            int[] nbPlayerFinit = {0};
            Runnable verifFin = () -> {
                if (nbPlayerFinit[0] == 0) nbPlayerFinit[0]++;
                else fin.run();
            };
            for (Player pl : board().listPlayers) {
                int i = Math.min(2, 10 - pl.getMain().size());
                if (i > 0) pl.piocherCard(i, this, verifFin);
                else verifFin.run();
            }
        });

        manager.ajouterAction(fin -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(
            Announcer.getAnnouncer(Announcer.START_ROUND, this, board().getPlayingPlayer())));
            pause.setOnFinished(end -> fin.run());
            pause.play();
        });

        // ✅ rollPhase en dernier avec setFinTour dans son callback
        manager.jouerProchaineAction(() -> {
            rollPhase(() -> {
                p1.setFinTour(false);
                p2.setFinTour(false);
            });
        });
    }

    public boolean testFin() {
        if (p1.teamIsAlive() && p2.teamIsAlive()) return false;
        display.lancerEcranFin();
        return true;
    }

    public void declencherStartBattle() {
        for (Character ca : p1.getCharac()) {
            if (ca != null) ca.onEvent(new GameEvent.StartBattle(p1, this, () -> {}));
        }
        for (Character ca : p2.getCharac()) {
            if (ca != null) ca.onEvent(new GameEvent.StartBattle(p2, this, () -> {}));
        }
    }

    // ---------------------------------------------------------------- réseau et recherches
    public void sendToNet(Command command) { network.send(CommandCodec.encode(command)); }
    public boolean isLocal(Player p) { return p == p2; }
    public Player opponentOf(Player p) { return p == p1 ? p2 : p1; }
    public int getStartPlayer() { return idStartPlayer; }
    public Network getNetwork() { return network; }
    public App getApp(){
        return app;
    }
    public List<Card> getCollectionCards() {
        return collectionCards;
    }
    public Card getCardById(int id){
        return app.getCardByID(id);
    }
    public Player[] getPlayers(){
        return app.getPlayers();
    }
    public Card getCardFrom(List<Card> cards, int id){
        for (Card c: cards) if (c.getId() == id) return c;
        return null;
    }
}

