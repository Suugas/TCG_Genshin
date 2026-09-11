package fr.cordonnier.tcg.models.cards;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.animation.PauseTransition;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.List;

public class Summons extends Card{
    private int duration;
    private int damage;
    public DgtType element;
    @JsonIgnore
    private StackPane affichageZone;

    public Summons(int id, String name, String description, boolean drawable, List<Cost> cost, int duration, int damage, DgtType element) throws Exception
    {
        super(id, name, description, drawable, cost);
        this.duration = duration;
        this.damage = damage;
        this.element = element;
    }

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

    public StackPane affichageCardZone()
    {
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

    public void nouveauTour()
    {
        if (duration > 0){
            duration -= 1;
        }
    }

    public void activation(Player p, Jeu jeu, Card card, Character c)
    {
        nouveauTour();
        if (p.getSupportCard(4004) != null) {
            this.duration++;
            p.getSupportCard(4004).nouveauTour(p, jeu, () -> {});
        }

        PauseTransition pause = new PauseTransition(Duration.millis(100));

        pause.setOnFinished(e -> {
            jeu.plt.grid.applyCss();
            jeu.plt.grid.layout();

            Character cible = jeu.plt.getOtherPlayer(p).getFront();

            if (cible != null) {
                final double startX = this.getPos()[0];
                final double startY = this.getPos()[1];
                double endX = cible.getPos()[0];
                double endY = cible.getPos()[1];

                activation_hit(jeu, p, cible, startX, startY, endX, endY);

                // Dégâts standard (pour tous sauf 5003 qui a son propre calcul)
                int degatsFinaux = cible.calculDmgReceived(this.damage, this.element, p, jeu);
                cible.pv -= degatsFinaux;
                jeu.plt.updateCharac(jeu, () -> {});
                jeu.testFin();
            }
        });
        pause.play();
    }

    public void activation_hit(Jeu jeu, Player p, Character cible, double startX, double startY, double endX, double endY)
    {
        switch (getId()) {
            case 5000 -> jeu.particleSystem.explosion(startX, startY, Color.LIGHTGREEN, 100, 20);
            case 5001 -> jeu.particleSystem.shot(startX, startY, endX, endY, DgtType.getColor(element), 20);

            // ✅ Reflection — shot + dégâts + suppression
            case 5003 -> {
                jeu.particleSystem.shot(startX, startY, endX, endY, DgtType.getColor(DgtType.HYDRO), 20);
                int dmgRecu = cible.calculDmgReceived(damage, DgtType.HYDRO, p, jeu);
                cible.pv -= dmgRecu;
                cible.apply(DgtType.HYDRO);
                setDuration(0); // se supprime après l'attaque de fin de phase
                jeu.plt.updateCharac(jeu, () -> {});
                jeu.testFin();
                return; // ✅ on sort pour ne pas appliquer le bloc default en dessous
            }

            default -> jeu.particleSystem.shot(startX, startY, endX, endY, DgtType.getColor(element), 20);
        }
    }

    public void onStartEndPhase(Player p, Jeu jeu)
    {}

    //*****************************
    //          Get/Set
    //*****************************

    public double[] getPos()
    {
        Bounds positionGlobale = affichageZone.localToScene(affichageZone.getBoundsInLocal());

        double x = positionGlobale.getMinX();
        double y = positionGlobale.getMinY();

        double centreX = positionGlobale.getMinX() + (positionGlobale.getWidth() / 2);
        double centreY = positionGlobale.getMinY() + (positionGlobale.getHeight() / 2);
        double[] res = {centreX, centreY};

        return res;
    }

    @JsonIgnore
    public StackPane getDisplayDuration()
    {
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
    public StackPane getDisplayDamage()
    {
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
