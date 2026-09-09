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
        // Renvoie un vrai objet Summons !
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
    {
        switch (super.getId()){
            // "A Blessing From 'M'""A Blessing From 'M'"
            case 3000 -> {
                Summons card = (Summons)ca;
                System.out.println("Carte 3000");
                int nbD = ((Summons)card).getDuration();

                // GAIN des DES
                Dice d1 = new Dice(Dice.lancer());
                if (nbD > 1) {
                    System.out.println("2 durée");
                    Dice d2 = new Dice(Dice.lancer());
                    while (d2.getFace() == d1.getFace()) d2 = new Dice(Dice.lancer());
                    p.getPool().getPool().add(d2);
                }
                p.getPool().getPool().add(d1);

                // HEAL
                if (nbD >= 3) {
                    System.out.println("heal");
                    Character persoAHeal = p.getFront();
                    for (Character c: p.getCharac()) if (c.pv < persoAHeal.pv) persoAHeal = c;
                    persoAHeal.pv += 2;
                }
                p.getSum().remove(card);
                jeu.plt.updateSumm(jeu, p);
                jeu.plt.updatePool(p, jeu);
                jeu.plt.updateCharac(jeu, () -> {});
            }
            // "An Adventure Through the Morning Mist"
            case 3001 -> {
                if (!p.getMain().isEmpty()) {
                    List<Card> mainTriee = Deck.trierParCoutCrois(new ArrayList<>(p.getMain()));
                    List<Card> listADefausse = new ArrayList<>();
                    listADefausse.add(mainTriee.getFirst());
                    if (mainTriee.size() >= 2) {
                        listADefausse.add(mainTriee.get(1));
                    }
                    ActionManager effet3001 = new ActionManager();
                    effet3001.ajouterAction(fin -> {
                        p.defausser(listADefausse, jeu);
                        PauseTransition attente = new PauseTransition(Duration.millis(1500));
                        attente.setOnFinished(e -> fin.run()); // "L'attente est finie, passe à la suite !"
                        attente.play();
                    });
                    effet3001.jouerProchaineAction(() -> {p.piocherCard(listADefausse.size(), jeu, ()->{});
                    });
                }
            }
            // Called In For Cleanup
            case 3002 -> {
                if (p.getFront().getEffect(EffectType.Called_In_For_Cleanup) == null)
                    p.getFront().applyEffect(new Effect(EffectType.Called_In_For_Cleanup, 1, -1, 1, EffectTag.BUFF));
                else p.getFront().getEffect(EffectType.Called_In_For_Cleanup).setValue(2);
                jeu.plt.updateCharacPlayer(p, jeu, () -> {});
            }
            // Yumemi Style Special Snacks
            case 3003 -> {}
            // Wooden Toy Sword
            case 3004 -> {
                // Le personnage cible est passé via le paramètre `ca`
                // (même principe que la carte 3000 qui reçoit une Summons)
                // Ici on cast en Character
                Character cible = charac;

                // 1. Heal de 2 PV (sans dépasser le max)
                int nouveauxHp = Math.min(
                        cible.pv + 2,
                        cible.pvMax
                );
                cible.pv = nouveauxHp;

                // 2. Générer 2 dés élémentaires aléatoires
                Dice d1 = new Dice(Dice.lancer());
                Dice d2 = new Dice(Dice.lancer());
                p.getPool().getPool().add(d1);
                p.getPool().getPool().add(d2);

                // 3. Mise à jour de l'affichage
                jeu.plt.updateCharac(jeu, () -> {});
                jeu.plt.updatePool(p, jeu);
            }
            // When The Crane Returned
            case 3007 -> {
                p.conditions.put(Condition.CRANE_EFFECT, true);
            }
            // Leave It to Me!
            case 3024 -> {
                p.conditions.put(Condition.LEAVE_IT_TO_ME, true);
            }
            // Strategize
            case 3031 -> {
                p.piocherCard(2, jeu, () -> {});
            }
            // The Bestest Travel Companion!
            case 3032 -> {
                p.getPool().getPool().add(new Dice(Element.OMNI));
                p.getPool().getPool().add(new Dice(Element.OMNI));
                jeu.plt.updatePool(p, jeu);
            }
            // Quick Knit
            case 3033 -> {
                Summons cible = (Summons) ca;
                cible.setDuration(cible.getDuration() + 1);
                jeu.plt.updateSumm(jeu, p);
            }
            // Elemental Resonance: Woven Ice
            case 3034 -> {
                p.getPool().getPool().add(new Dice(Element.CRYO));
                jeu.plt.updatePool(p, jeu);
            }
        }
    }

    public void onStartEndPhase(Player p)
    {}
}
