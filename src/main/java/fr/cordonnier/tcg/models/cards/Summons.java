package fr.cordonnier.tcg.models.cards;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.Cost;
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
    public int damage;
    public DgtType element;
    @JsonIgnore
    public StackPane affichageZone;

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



    public void nouveauTour()
    {
        if (duration > 0){
            duration -= 1;
        }
    }

    public void onPlay(Player p, GameEngine engine, Card card, Character c)
    {
        nouveauTour();
        if (p.getSupportCard(4004) != null) {
            this.duration++;
            p.getSupportCard(4004).nouveauTour(p, engine, () -> {});
        }

        PauseTransition pause = new PauseTransition(Duration.millis(100));

        pause.setOnFinished(new fr.cordonnier.tcg.controller.SummonsFinishedController(engine, p, this));
        pause.play();
    }

    public void activation_hit(GameEngine engine, Player p, Character cible, double startX, double startY, double endX, double endY)
    {
        switch (getId()) {
            case 5000 -> engine.particles().explosion(startX, startY, Color.LIGHTGREEN, 100, 20);
            case 5001 -> engine.particles().shot(startX, startY, endX, endY, DgtType.getColor(element), 20);

            // ✅ Reflection — shot + dégâts + suppression
            case 5003 -> {
                engine.particles().shot(startX, startY, endX, endY, DgtType.getColor(DgtType.HYDRO), 20);
                int dmgRecu = cible.calculDmgReceived(damage, DgtType.HYDRO, p, engine);
                cible.pv -= dmgRecu;
                cible.apply(DgtType.HYDRO);
                setDuration(0); // se supprime après l'attaque de fin de phase
                engine.board().updateCharac(engine, () -> {});
                engine.testFin();
                return; // ✅ on sort pour ne pas appliquer le bloc default en dessous
            }

            default -> engine.particles().shot(startX, startY, endX, endY, DgtType.getColor(element), 20);
        }
    }

    public void onStartEndPhase(Player p, GameEngine engine)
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
