package fr.cordonnier.tcg.models.cards;

import fr.cordonnier.tcg.views.*;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.models.GameEvent;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.equipements.*;
import fr.cordonnier.tcg.models.cards.events.*;
import fr.cordonnier.tcg.models.cards.summons._5000;
import fr.cordonnier.tcg.models.cards.summons._5002;
import fr.cordonnier.tcg.models.cards.summons._5003;
import fr.cordonnier.tcg.models.cards.summons._5004;
import fr.cordonnier.tcg.models.cards.supports.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.plateau.Plateau;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.scene.Node;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.*;
import javafx.scene.image.ImageView;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public abstract class Card {
    private int id;
    private String name;
    public List<Cost> cost;
    public String description;
    public boolean drawable;
    @JsonIgnore
    public boolean activation;
    @JsonIgnore
    public StackPane affichageInGame;

    // -------------------- CONSTRUCTEUR ---------------------------
    public Card() throws Exception {}

    public Card(int id, String name) throws Exception {
        this.id = id;
        this.name = name;
    }

    public Card(int id, String name, String description, boolean drawable, List<Cost> cost) throws Exception {
        this.id = id;
        this.name = name;
        this.cost = cost;
        this.description = description;
        this.drawable = drawable;
    }

    // 1. Le constructeur de copie mis à jour
    public Card(Card c) {
        this.id = c.getId();
        this.name = c.getName();
        this.description = c.description;
        this.drawable = c.drawable;
        // TRÈS IMPORTANT : On crée une NOUVELLE liste pour la copie
        if (c.getCost() != null) {
            this.cost = c.getCost();
        } else {
            this.cost = List.of(new Cost(Element.UNALIGNED, 0));
        }
    }

    // ------------------- METHODES ------------------------

    // 2. La méthode magique qui sera écrasée par les enfants
    public abstract Card copier();

    public void executerCarte(Player p, Jeu jeu, Card card, Character charac)
    {
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        jeu.plt.cardClicked = false;
        jeu.plt.updateCharac(jeu, () -> {});

        // ✅ On calcule le coût effectif avec les réductions du personnage actif
        List<Cost> coutEffectif = Cost.appliquerReduction(this.getCost(), p.getFront().costReductions);

        Runnable action = () -> {
            jeu.sendToNet(CommandCodec.encode(CommandCodec.useCard(getId(), card, charac, jeu)));
            afterExec(p, jeu, card, charac).run();
        };

        if (Cost.calculerQte(coutEffectif) == 0) {
            action.run();
        } else if (DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) != null
                || coutEffectif.getFirst().getElement() == Element.MATCHING) {
            jeu.displayDiceSelector(p, coutEffectif, true, action, new CardDescriptionView(this));
        } else {
            System.out.println("Vous n'avez pas assez de dés pour jouer la carte " + this.getName());
        }
    }

    public Runnable afterExec(Player p, Jeu jeu, Card card, Character charac) {
        return () -> {
            jeu.plt.displayPlayingCard(this, p, jeu, () -> {
                p.getFront().costReductions.forEach(cr -> {
                    if (cr.estDisponible()) cr.consommer();
                });
                p.useCard(this, jeu, null);
                jeu.plt.updateMainP(jeu, p);
                if (!(this instanceof Summons)) onPlay(p, jeu, null, null);
            });
        };
    }









    // -------------------------------------------------------
    //                     HOOKS CARTE
    // -------------------------------------------------------

    /** Point d'entrée des passifs : redéfinir onEvent, ou l'une des méthodes ci-dessous. */
    public void onEvent(GameEvent event) {
        switch (event) {
            case GameEvent.SkillUsed e -> onSkillUsed(e.skillId(), e.user(), e.player(), e.jeu());
            case GameEvent.SwitchIn e -> onSwitchIn(e.character(), e.player(), e.jeu());
            case GameEvent.SwitchOut e -> onSwitchOut(e.character(), e.player(), e.jeu());
            case GameEvent.EndPhase e -> onStartEndPhase(e.player(), e.jeu());
            default -> {}
        }
    }

    /**
     * Appelé quand un personnage utilise une compétence (atk/skill/ult).
     * Déclenché pour toutes les cartes en zone de soutien du joueur propriétaire.
     */
    public void onSkillUsed(String skillId, Character user, Player p, Jeu jeu) {}

    /**
     * Appelé quand un personnage devient le personnage actif (switch in).
     */
    public void onSwitchIn(Character c, Player p, Jeu jeu) {}

    /**
     * Appelé quand un personnage cesse d'être le personnage actif (switch out).
     */
    public void onSwitchOut(Character c, Player p, Jeu jeu) {}

    public abstract void onStartEndPhase(Player p, Jeu jeu);

    public abstract void onPlay(Player p, Jeu jeu, Card card, Character c);

    //----------------------------------------------
    //             GETTER / SETTER
    //----------------------------------------------

    public static Card getCard(int id) throws Exception
    {
        switch (id){
            // EQUIPMENTS
            case 2004 -> {
                return new _2004();
            }
            case 2005 -> {
                return new _2005();
            }
            case 2006 -> {
                return new _2006();
            }
            case 2007 -> {
                return new _2007();
            }
            case 2008 -> {
                return new _2008();
            }
            case 2009 -> {
                return new _2009();
            }
            case 2010 -> {
                return new _2010();
            }
            // EVENTS
            case 3000 -> {
                return new _3000();
            }
            case 3001 -> {
                return new _3001();
            }
            case 3002 -> {
                return new _3002();
            }
            case 3003 -> {
                return new _3003_off();
            }
            case 3004 -> {
                return new _3004();
            }
            case 3007 -> {
                return new _3007();
            }
            case 3024 -> {
                return new _3024();
            }
            case 3031 -> {
                return new _3031();
            }
            case 3032 -> {
                return new _3032();
            }
            case 3033 -> {
                return new _3033();
            }
            case 3034 -> {
                return new _3034();
            }
            // SUMMONS
            case 5000 -> {
                return new _5000();
            }
            case 5002 -> {
                return new _5002();
            }
            case 5003 -> {
                return new _5003();
            }
            case 5004 -> {
                return new _5004();
            }
            // SUPPORTS
            case 4001 -> {
                return new _4001();
            }
            case 4002 -> {
                return new _4002();
            }
            case 4003 -> {
                return new _4003();
            }
            case 4004 -> {
                return new _4004();
            }
            case 4005 -> {
                return new _4005();
            }
            case 4006 -> {
                return new _4006();
            }
            case 4007 -> {
                return new _4007();
            }
            case 4008 -> {
                return new _4008();
            }
            case 4009 -> {
                return new _4009();
            }
            case 4010 -> {
                return new _4010();
            }
            // DEFAULT
            default -> {return null;}
        }
    }

    public void setName(String name){
        this.name = name;
    }

    public String getName(){
        return name;
    }

    public void setId(int id){
        this.id = id;
    }

    public int getId(){
        return id;
    }





    public List<Cost> getCost() {
        return cost;
    }

    public List<Dice> getCostDice(){
        List<Dice> res = new ArrayList<>();
        for (Cost c: getCost()){
            res.add(new Dice(c.getElement()));
        }
        return res;
    }

    //----------------------------------------------
    //                  toString
    //----------------------------------------------
    @Override
    public String toString(){
        return ("ID : " + id + " - Nom : " + name);
    }
}
