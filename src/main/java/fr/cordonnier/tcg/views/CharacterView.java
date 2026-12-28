package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.List;

/** Personnage sur le plateau (ou petite carte dans les menus). */
public class CharacterView extends StackPane {
    private HealthView health;

    /** Carte simple de 100 px, utilisée dans les menus et pour un personnage K.O. */
    public static ImageView portrait(CharacterList id, double width) {
        ImageView iv = Images.width("/images/cards/characters/" + id.name().toLowerCase() + "_character_card.png", width);
        iv.setCursor(Cursor.HAND);
        return iv;
    }

    public CharacterView(Fighter f) {
        setCursor(Cursor.HAND);
        if (!f.isAlive()) {
            getChildren().add(portrait(f.id(), 100));
            return;
        }
        ImageView iv = Images.width("/images/cards/characters/" + f.id().name().toLowerCase() + "_character_card.png", 133);
        health = new HealthView();
        health.update(f.pv);
        VBox badge = new VBox(3, health, new EquipmentView(f.weapon, "Weapon"),
                new EquipmentView(f.artefact, "Artifact"), new EquipmentView(f.talent, "Talent"));
        badge.setAlignment(Pos.TOP_LEFT);
        badge.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        EnergyView energy = new EnergyView(f.energy, f.info.maxEnergy());
        setAlignment(energy, Pos.TOP_RIGHT);
        setMargin(energy, new Insets(15, -26, 0, 0));
        HBox elements = new HBox(3);
        for (Element e : f.applied) elements.getChildren().add(new ElementView(e));
        elements.setAlignment(Pos.TOP_CENTER);
        setAlignment(elements, Pos.TOP_CENTER);
        setMargin(elements, new Insets(-35, 0, 0, 0));
        FlowPane effects = new FlowPane(2, 2);
        effects.setPrefWrapLength(50);
        effects.setAlignment(Pos.BOTTOM_LEFT);
        setMargin(effects, new Insets(0, 0, -25, 0));
        for (Effect e : f.effects) effects.getChildren().add(new EffectView(e));
        getChildren().addAll(iv, badge, energy, elements, effects);
        if (f.effect(EffectType.FROZEN) != null) {
            VBox frost = new VBox();
            frost.setStyle("-fx-background-color: rgba(226,252,251,0.5); -fx-border-radius: 5%;");
            getChildren().add(frost);
        }
        setAlignment(badge, Pos.TOP_LEFT);
        setMargin(badge, new Insets(-10, 0, 0, -20));
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
    }

    public void updateHealth(int pv) {
        if (health != null) health.update(pv);
    }
}
