package fr.cordonnier.tcg.models.cards;

import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.Character;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.GameAction;
import javafx.animation.PauseTransition;
import javafx.scene.control.skin.SliderSkin;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

public class EventCard extends Card{

    // Constructeur vide pour Jackson (JSON)
    public EventCard() throws Exception {
        super();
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
    public void executerCarte(Player p, Plateau plt, App app, Card card) {
        // 1. Nettoyage : On ferme le menu de la carte s'il est ouvert et on retire la zone
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        plt.cardClicked = false;

        // ACTION a éxécuté à la fin
        Runnable action = () -> {
            p.useCard(this, plt, app, null);
            plt.updateMainP(app, p);
            plt.updateCharac(app, () -> {});

            activation(p, plt, app, card);
        };

        // 2. La logique de coût et d'activation
        if (Cost.calculerQte(cost) == 0) {
            action.run();
        } else if (DicePool.rechercherDices(cost, p.getPool().getPool(), p) != null || cost.getFirst().getElement() == Element.MATCHING) {
            app.displayDiceSelector(p, this.getCost(), true, action);

        } else {
            System.out.println("Vous n'avez pas assez de dés pour jouer la carte " + this.getName());
        }
    }

    public void activation(Player p, Plateau plt, App app, Card ca) {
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
                    for (Character c: p.getCharac()) if (c.getCurrentHp() < persoAHeal.getCurrentHp()) persoAHeal = c;
                    persoAHeal.setCurrentHp(persoAHeal.getCurrentHp() + 2);
                }
                p.getSum().remove(card);
                plt.updateSumm(app, p);
                plt.updatePool(p, app);
                plt.updateCharac(app, () -> {});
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
                        p.defausser(listADefausse, plt, app);
                        PauseTransition attente = new PauseTransition(Duration.millis(1500));
                        attente.setOnFinished(e -> fin.run()); // "L'attente est finie, passe à la suite !"
                        attente.play();
                    });
                    effet3001.jouerProchaineAction(() -> {p.piocherCard(listADefausse.size(), plt, app, ()->{});
                    });
                }
            }
            // Called In For Cleanup
            case 3002 -> {
                if (p.getFront().getData().getEffect(EffectType.Called_In_For_Cleanup) == null)
                    p.getFront().applyEffect(new Effect(EffectType.Called_In_For_Cleanup, 1, -1, 1, EffectTag.BUFF));
                else p.getFront().getData().getEffect(EffectType.Called_In_For_Cleanup).setValue(2);
                app.plt.updateCharacPlayer(p, app, () -> {});
            }
            // Yumemi Style Special Snacks
            case 3003 -> {}
        }
    }
}
