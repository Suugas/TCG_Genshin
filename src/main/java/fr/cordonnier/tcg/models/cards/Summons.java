package fr.cordonnier.tcg.models.cards;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.Character;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Plateau;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.Stack;

public class Summons extends Card{
    private int duration;
    private int damage;
    public DgtType element;
    @JsonIgnore
    private StackPane affichageZone;

    // Constructeur vide pour Jackson (JSON)
    public Summons() throws Exception {
        super();
    }

    // 1. Le constructeur de copie spécifique à Summons
    public Summons(Summons s) {
        super(s); // Appelle Card(Card c) pour copier l'ID, le nom et le coût

        // On copie ensuite les attributs propres à l'invocation
        this.duration = s.duration;
        this.damage = s.damage;
        this.element = s.element;
    }

    public Summons(Card c, int dur, int dmg, DgtType element) {
        super(c); // Appelle Card(Card c) pour copier l'ID, le nom et le coût

        // On copie ensuite les attributs propres à l'invocation
        this.duration = dur;
        this.damage = dmg;
        this.element = element;
    }

    // 2. On écrase la méthode copier()
    @Override
    public Summons copier() {
        // Renvoie un vrai objet Summons !
        return new Summons(this);
    }

    public StackPane affichageCardZone(Player p, Plateau plt, App app){
        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/cards/Summon/" + this.getId() + "_Card.png"));

        // 4. REDIMENSIONNEMENT FINAL
        // Maintenant que l'image est un carré parfait, on l'affiche en 50x50
        iv.setFitWidth(100);
        iv.setFitHeight(100);

        // 2. Le badge de la durée
        StackPane duree = getDisplayDuration();

        // Le badge des dégas
        StackPane dmg = getDisplayDamage();

        // 3. LE CONTENEUR (Modifié pour coller à l'image)
        StackPane cardLayout = new StackPane();

        // On force le StackPane à ne pas être plus grand que l'ImageView

        cardLayout.getChildren().addAll(iv, duree, dmg);

        // Alignement de la durée
        StackPane.setAlignment(duree, Pos.TOP_RIGHT);
        StackPane.setMargin(duree, new Insets(-10, -10, 0, 0));

        // Alignement des dégas
        StackPane.setAlignment(dmg, Pos.BOTTOM_LEFT);

        affichageZone = cardLayout;
        return affichageZone;
    }

    public void nouveauTour(){
        if (duration > 0){
            duration -= 1;
        }
    }

    public void activation(Player p, Plateau plt, App app, Card card, Character c) {
        nouveauTour();
        if (p.getSupportCard(4004) != null) {
            this.duration++;
            p.getSupportCard(4004).nouveauTour(p, app);
        }

        // 🌟 On laisse 100ms à JavaFX pour dessiner la carte avant de chercher ses coordonnées !
        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(100));

        pause.setOnFinished(e -> {

            plt.grid.applyCss();
            plt.grid.layout();

            Character cible = plt.getOtherPlayer(p).getFront();

            if (cible != null) {
                // 🌟 1. LES VRAIES COORDONNÉES SONT ICI (Terminé le tir depuis 0,0 !)
                final double startX = this.getPos()[0];
                final double startY = this.getPos()[1];
                double endX = cible.getPos()[0];
                double endY = cible.getPos()[1];

                // System.out.println("Tir de : " + startX + " - " + startY + " vers " + endX + " - " + endY);

                // 🌟 2. L'ANIMATION VISUELLE
                switch (getId()){
                    case 5000 -> app.particleSystem.explosion(startX, startY, Color.LIGHTGREEN, 100, 20);
                    case 5001 -> app.particleSystem.shot(startX, startY, endX, endY);
                    default -> app.particleSystem.shot(startX, startY, endX, endY); // Sécurité
                }

                // 🌟 3. LES VRAIS DÉGÂTS (C'est ça qui te manquait !)
                // 1. Calculate final damage (after buffs, shields, etc.)
                int degatsFinaux = cible.calculDmgReceived(this.damage, this.element, p, plt, app);

                // 2. Set new HP
                cible.setCurrentHp(cible.getCurrentHp() - degatsFinaux);

                // 🌟 4. Mise à jour de l'affichage des PV et vérification des morts
                plt.updateCharac(app, () -> {});
                app.testFin();
            }
        });
        pause.play();
    }

    //*****************************
    //          Get/Set
    //*****************************

    public double[] getPos(){
        Bounds positionGlobale = affichageZone.localToScene(affichageZone.getBoundsInLocal());

        double x = positionGlobale.getMinX();
        double y = positionGlobale.getMinY();

        double centreX = positionGlobale.getMinX() + (positionGlobale.getWidth() / 2);
        double centreY = positionGlobale.getMinY() + (positionGlobale.getHeight() / 2);
        double[] res = {centreX, centreY};

        return res;
    }

    @JsonIgnore
    public StackPane getDisplayDuration(){
        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/cards/hud/sandglass.png"));
        iv.setFitHeight(40);
        iv.setPreserveRatio(true);
        Label duree = new Label("" + this.duration);
        duree.setStyle("-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 25px;" +
                "-fx-effect: dropshadow(three-pass-box, black, 1, 1.0, 0, 0);"
        );
        StackPane res = new StackPane(iv, duree);
        res.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return res;
    }

    @JsonIgnore
    public StackPane getDisplayDamage(){
        ImageView iv = element.getVisul();
        iv.setFitHeight(40);
        iv.setPreserveRatio(true);
        Label dmg = new Label("" + damage);
        dmg.setStyle("-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 25px;" +
                "-fx-effect: dropshadow(three-pass-box, black, 1, 1.0, 0, 0);"
        );
        StackPane res = new StackPane(iv, dmg);
        res.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return res;
    }

    public int getDuration() {
        return duration;
    }

    public int getDamage() {
        return damage;
    }

    @JsonIgnore
    public StackPane getAffichageZone() {
        return affichageZone;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }
}
