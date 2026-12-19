package fr.cordonnier.tcg.models.cards;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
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

    public StackPane affichageCardZone()
    {
        String path = "/images/cards/cards/Support/" + this.getId() + "_Card.png";
        ImageView iv = new ImageView(ImageCache.getImage(path));

        // 4. REDIMENSIONNEMENT FINAL
        // Maintenant que l'image est un carré parfait, on l'affiche en 50x50
        iv.setFitWidth(100);
        iv.setPreserveRatio(true);

        // 3. LE CONTENEUR (Modifié pour coller à l'image)
        StackPane cardLayout = new StackPane();

        // On force le StackPane à ne pas être plus grand que l'ImageView
        cardLayout.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        // 2. Le badge des PV

        StackPane durLabel = getDisplayDuration();
        // Alignement des PV
        StackPane.setAlignment(durLabel, Pos.TOP_RIGHT);
        StackPane.setMargin(durLabel, new Insets(-10, -10, 0, 0));

        cardLayout.getChildren().addAll(iv, durLabel);

        // Effet visuel au survol (facultatif mais recommandé pour le feedback)
        cardLayout.setOnMouseEntered(e -> cardLayout.setStyle("-fx-border-color: yellow; -fx-border-width: 3px;"));
        cardLayout.setOnMouseExited(e -> cardLayout.setStyle("-fx-border-color: transparent;"));

        cardLayout.setCursor(Cursor.HAND);
        affichageZone = cardLayout;
        return affichageZone;
    }

    public void nouveauTour(Player p, Jeu jeu, Runnable actionFin)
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
                    for (Card c : jeu.getApp().listCards[3]){
                        if (Cost.calculerQte(c.getCost()) == 2) aPioche.add(c);
                    }
                    for (int i=1; i<=3; i++) {
                        Random rand = new Random();
                        int random = (int)(rand.nextDouble()*aPioche.size());
                        res.add(aPioche.get(random));
                    }
                    jeu.displayCardSelector(p, res, 1, "Choose a card");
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
                    p.piocherCard(2, jeu, () -> {
                        if (status == 0) {
                            p.removeSupportCard(this);
                            jeu.plt.updateSupp(jeu, p);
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

    public void activation(Player p, Jeu jeu, Card card, Character c)
    {
        Runnable reset =  () -> {
            jeu.plt.updateSupp(jeu, p);
            jeu.plt.updateCharac(jeu, () -> {});
        };
        switch (super.getId()) {
            case 4002 -> {
                if (status != 1) status++;
                else {
                    status = 0;
                    if (p.getNextCharacter().getEffect(EffectType.Flower_Feather) == null)
                        p.getNextCharacter().listEffect.add(new Effect(EffectType.Flower_Feather, 1, -1, 0, EffectTag.BUFF));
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
                jeu.plt.updateSupp(jeu, p);
            }
            case 4007 -> {
            }
            case 4009 -> {
                this.status = 2;
                jeu.plt.updateSupp(jeu, p);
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

    public void onStartEndPhase(Player p, Jeu jeu)
    {}

    /**
     * Appelé au début de la phase d'action (après rollPhase).
     * Déclenche les effets de type "When Action Phase begins".
     */
    public void onActionPhaseBegin(Player p, Jeu jeu, Runnable actionFin) {
        actionFin.run(); // Par défaut : rien à faire
    }

    /**
     * Appelé quand le joueur défausse une carte depuis sa main (bouton poubelle).
     */
    public void onCardDiscarded(Player p, Jeu jeu) {}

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
