package fr.cordonnier.tcg.models.cards;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.Character;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SupportCard extends Card{
    @JsonIgnore
    public StackPane affichageZone;
    @JsonIgnore
    public int status = 0;
    private int duration;
    public TypeSupport type;

    // Constructeur vide pour Jackson (JSON)
    public SupportCard() throws Exception {
        super();
        switch (super.getId()){
            case 4003: this.status = 4;
            case 4005: this.status = 2; break;
        }
    }

    // 1. Le constructeur de copie spécifique à Summons
    public SupportCard(SupportCard s) {
        super(s); // Appelle Card(Card c) pour copier l'ID, le nom et le coût


        // On copie ensuite les attributs propres à l'invocation
        this.status = s.status;
        this.duration = s.duration;
        this.type = s.type;
    }

    // 2. On écrase la méthode copier()
    @Override
    public SupportCard copier() {
        // Renvoie un vrai objet Summons !
        return new SupportCard(this);
    }

    public StackPane affichageCardZone(Player p, Plateau plt, App app){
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

    @JsonIgnore
    public StackPane getDisplayDuration(){
        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/cards/hud/sandglass.png"));
        iv.setFitHeight(40);
        iv.setPreserveRatio(true);

        StackPane res = new StackPane();
        res.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        Label duree = new  Label("");
        List<Integer> listCartes = List.of(4002, 4003, 4004, 4005);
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

    public void nouveauTour(Player p, App app){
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
                    for (Card c : app.listCards[3]){
                        if (Cost.calculerQte(c.getCost()) == 2) aPioche.add(c);
                    }
                    for (int i=1; i<=3; i++) {
                        Random rand = new Random();
                        int random = (int)(rand.nextDouble()*aPioche.size());
                        res.add(aPioche.get(random));
                    }
                    app.displayCardSelector(p, res, 1, "Choose a card");
                }
            }
            // People of the Springs
            case 4004 -> {
                if (status != 0)
                    status -=1;
                else p.getSup().remove(this);
            }
            // Paimon
            case 4005 -> {
                if (status > 0) {
                    status--;
                    p.getPool().getPool().add(new Dice(Element.OMNI));
                    p.getPool().getPool().add(new Dice(Element.OMNI));
                }
                if (status == 0) p.getSup().remove(this);
            }
        }
    }

    public void activation(Player p, Plateau plt, App app, Card card, Character c) {
        Runnable reset =  () -> {
            plt.updateSupp(app, p);
            plt.updateCharac(app, () -> {});
        };
        switch (super.getId()) {
            case 4002 -> {
                if (status != 1) status++;
                else {
                    status = 0;
                    if (p.getNextCharacter().getData().getEffect(EffectType.Flower_Feather) == null)
                        p.getNextCharacter().getData().listEffect.add(new Effect(EffectType.Flower_Feather, 1, -1, 0, EffectTag.BUFF));
                    else
                        p.getNextCharacter().getData().getEffect(EffectType.Flower_Feather).setValue(p.getNextCharacter().getData().getEffect(EffectType.Flower_Feather).getValue() + 1);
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
        }
    }

    //*****************************
    //          Get/Set
    //*****************************

    public int getDuration() {
        return duration;
    }
}
