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

import java.util.List;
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
            p.getSupportCard(4004).nouveauTour(p, app, () -> {});
        }

        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(100));

        pause.setOnFinished(e -> {
            plt.grid.applyCss();
            plt.grid.layout();

            Character cible = plt.getOtherPlayer(p).getFront();

            if (cible != null) {
                final double startX = this.getPos()[0];
                final double startY = this.getPos()[1];
                double endX = cible.getPos()[0];
                double endY = cible.getPos()[1];

                switch (getId()) {
                    case 5000 -> app.particleSystem.explosion(startX, startY, Color.LIGHTGREEN, 100, 20);
                    case 5001 -> app.particleSystem.shot(startX, startY, endX, endY, DgtType.getColor(element), 20);

                    // ✅ Reflection — shot + dégâts + suppression
                    case 5003 -> {
                        app.particleSystem.shot(startX, startY, endX, endY, DgtType.getColor(DgtType.HYDRO), 20);
                        int dmgRecu = cible.calculDmgReceived(damage, DgtType.HYDRO, p, plt, app);
                        cible.setCurrentHp(cible.getCurrentHp() - dmgRecu);
                        cible.getData().apply(DgtType.HYDRO);
                        setDuration(0); // se supprime après l'attaque de fin de phase
                        plt.updateCharac(app, () -> {});
                        app.testFin();
                        return; // ✅ on sort pour ne pas appliquer le bloc default en dessous
                    }

                    default -> app.particleSystem.shot(startX, startY, endX, endY, DgtType.getColor(element), 20);
                }

                // Dégâts standard (pour tous sauf 5003 qui a son propre calcul)
                int degatsFinaux = cible.calculDmgReceived(this.damage, this.element, p, plt, app);
                cible.setCurrentHp(cible.getCurrentHp() - degatsFinaux);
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
        List<Integer> shield = List.of(5003);
        ImageView iv;
        if (shield.contains(getId())) iv = new ImageView(ImageCache.getImage("/images/cards/cards/hud/shield.png"));
        else iv = new ImageView(ImageCache.getImage("/images/cards/cards/hud/sandglass.png"));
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
