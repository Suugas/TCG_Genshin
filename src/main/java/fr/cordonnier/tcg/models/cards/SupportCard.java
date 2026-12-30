package fr.cordonnier.tcg.models.cards;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.effect.effects.Flower_Feather;

import fr.cordonnier.tcg.models.GameEvent;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.*;

public class SupportCard extends Card{
    @JsonIgnore
    public StackPane affichageZone;
    @JsonIgnore
    public int status = 0;
    public int duration;
    public TypeSupport type;
    @JsonIgnore
    public List<Dice> libenDices = new ArrayList<>();

    public SupportCard(int id, String name, String description, boolean drawable, List<Cost> cost, int status, int duration, TypeSupport type) throws Exception
    {
        super(
                id,
                name,
                description,
                drawable,
                cost
                );
        this.type=type;
        this.status=status;
        this.duration=duration;
    }

    // Constructeur vide pour Jackson (JSON)
    public SupportCard() throws Exception
    {
        super();
        switch (super.getId()){
            case 4003 -> this.status = 4;
            case 4005 -> this.status = 2;
            case 4006 -> this.status = 2;
            case 4007 -> this.status = 0;
            case 4008 -> this.status = 0;
            case 4009 -> this.status = 2;
            case 4010 -> this.status = 0;
        }
    }

    // 1. Le constructeur de copie spécifique à Summons
    public SupportCard(SupportCard s)
    {
        super(s); // Appelle Card(Card c) pour copier l'ID, le nom et le coût
        // On copie ensuite les attributs propres à l'invocation
        this.status = s.status;
        this.duration = s.duration;
        this.type = s.type;
    }

    // 2. On écrase la méthode copier()
    @Override
    public SupportCard copier()
    {
        // Renvoie un vrai objet Summons !
        return new SupportCard(this);
    }



    public void nouveauTour(Player p, GameEngine engine, Runnable actionFin)
    {
        if (duration > 0){
            duration -= 1;
        }
        switch (super.getId()){
            // Masters of the Night-Wind
            case 4003 -> {
                if (status != 0) {
                    status--;
                }
                else {
                    p.getSup().remove(this);
                    List<Card> aPioche = new ArrayList<>();
                    List<Card> res = new ArrayList<>();
                    for (Card c : engine.getApp().listCards[3]){
                        if (Cost.calculerQte(c.getCost()) == 2) aPioche.add(c);
                    }
                    for (int i=1; i<=3; i++) {
                        Random rand = new Random();
                        int random = (int)(rand.nextDouble()*aPioche.size());
                        res.add(aPioche.get(random));
                    }
                    engine.displayCardSelector(p, res, 1, "Choose a card");
                }
                actionFin.run();
            }
            // People of the Springs
            case 4004 -> {
                if (status != 0)
                    status -=1;
                else p.getSup().remove(this);
                actionFin.run();
            }
            // Paimon
            case 4005 -> {
                if (status > 0) {
                    status--;
                    p.getPool().getPool().add(new Dice(Element.OMNI));
                    p.getPool().getPool().add(new Dice(Element.OMNI));
                }
                if (status == 0) p.getSup().remove(this);
                actionFin.run();
            }
            // Liu Su
            case 4006 -> {
                if (status > 0) {
                    status--;
                    p.getPool().getPool().add(new Dice(Element.OMNI));
                    p.getPool().getPool().add(new Dice(Element.OMNI));
                }
                if (status == 0) p.getSup().remove(this);
                actionFin.run();
            }
            // Liben
            case 4007 -> {
                actionFin.run(); // ✅ toujours appeler actionFin
            }
            // Timmie
            case 4008 -> {
                status++;
                actionFin.run();
            }
            // Liyue Harbor Wharf
            case 4009 -> {
                if (status > 0) {
                    status--;
                    p.piocherCard(2, engine, () -> {
                        if (status == 0) {
                            p.removeSupportCard(this);
                            engine.board().updateSupp(engine, p);
                        }
                        actionFin.run();
                    });
                } else {
                    actionFin.run();
                }
            }
            // Dawn Winery
            case 4010 -> {
                actionFin.run();
            }
        }
    }

    public void onPlay(Player p, GameEngine engine, Card card, Character c)
    {
        Runnable reset =  () -> {
            engine.board().updateSupp(engine, p);
            engine.board().updateCharac(engine, () -> {});
        };
        switch (super.getId()) {
            case 4002 -> {
                if (status != 1) status++;
                else {
                    status = 0;
                    if (p.getNextCharacter().getEffect(EffectType.Flower_Feather) == null)
                        p.getNextCharacter().listEffect.add(new Flower_Feather().configure(1, -1, EffectTag.BUFF));
                    else
                        p.getNextCharacter().getEffect(EffectType.Flower_Feather).setValue(p.getNextCharacter().getEffect(EffectType.Flower_Feather).getValue() + 1);
                }
                reset.run();
            }
            case 4003 -> {
                this.status = 4;
            }
            case 4004 -> {
                this.status = 3;
                reset.run();
            }
            case 4006 -> {
                this.status = 2;
                engine.board().updateSupp(engine, p);
            }
            case 4007 -> {
            }
            case 4009 -> {
                this.status = 2;
                engine.board().updateSupp(engine, p);
            }
            case 4010 -> {
                // 2 utilisations par manche, recharge chaque manche
                p.switchReductions.add(new CostReduction(
                        List.of(new Cost(Element.UNALIGNED, 1)),
                        2,
                        2
                ));
                reset.run();
            }
        }
    }

    // -------------------------------------------------------
    //                        HOOKS
    // -------------------------------------------------------

    @Override
    public void onEvent(GameEvent event) {
        switch (event) {
            case GameEvent.ActionPhaseStart e -> onActionPhaseBegin(e.player(), e.engine(), e.done());
            case GameEvent.CardDiscarded e -> onCardDiscarded(e.player(), e.engine());
            default -> super.onEvent(event);
        }
    }

    public void onStartEndPhase(Player p, GameEngine engine)
    {}

    /**
     * Appelé au début de la phase d'action (après rollPhase).
     * Déclenche les effets de type "When Action Phase begins".
     */
    public void onActionPhaseBegin(Player p, GameEngine engine, Runnable actionFin) {
        actionFin.run(); // Par défaut : rien à faire
    }

    /**
     * Appelé quand le joueur défausse une carte depuis sa main (bouton poubelle).
     */
    public void onCardDiscarded(Player p, GameEngine engine) {}

    //*****************************
    //          Get/Set
    //*****************************

    @JsonIgnore
    public StackPane getDisplayDuration()
    {
        if (getId() == 4010) return new StackPane();
        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/cards/hud/sandglass.png"));
        iv.setFitHeight(40);
        iv.setPreserveRatio(true);

        StackPane res = new StackPane();
        res.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        Label duree = new  Label("");
        List<Integer> listCartes = List.of(4002, 4003, 4004, 4005, 4006, 4007, 4008, 4009);
        boolean conditionCard = listCartes.contains(super.getId());
        if (conditionCard) {
            duree = new Label("" + status);
            iv = new ImageView(ImageCache.getImage("/images/cards/cards/hud/chronometre.png"));
            iv.setFitHeight(40);
            iv.setPreserveRatio(true);
            res.getChildren().addAll(iv, duree);
        }
        else if (getDuration() != -1) {
            duree = new Label(String.valueOf(getDuration()));
            res.getChildren().addAll(iv, duree);
        }
        duree.setStyle("-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 25px;" +
                "-fx-effect: dropshadow(three-pass-box, black, 1, 1.0, 0, 0);"
        );

        return res;
    }

    public int getDuration() {
        return duration;
    }

    // ✅ Nouvelle méthode — appelée en fin de manche avant vidage des pools
    public void collecterDes(Player p) {
        Set<Element> dejaCollectes = new HashSet<>();
        for (Dice d : libenDices) dejaCollectes.add(d.getFace());

        for (Dice d : new ArrayList<>(p.getPool().getPool())) {
            if (status >= 3) break;
            Element face = d.getFace();
            if (face == Element.OMNI || face == Element.UNALIGNED
                    || face == Element.MATCHING || face == Element.ENERGY) continue;
            if (!dejaCollectes.contains(face)) {
                p.getPool().getPool().remove(d);
                libenDices.add(new Dice(face));
                dejaCollectes.add(face);
                status++;
            }
        }
        System.out.println("Liben après collecte : status=" + status + " dés=" +
                libenDices.stream().map(d -> d.getFace().toString())
                        .collect(java.util.stream.Collectors.joining(", ")));
    }
}
