package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.CardInfo;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;

public class EquipmentView extends StackPane {
    public EquipmentView(CardInfo card) {
        String kind = switch (card.kind) {
            case WEAPON -> "Weapon";
            case ARTEFACT -> "Artifact";
            default -> "Talent";
        };
        getChildren().add(Images.of("/images/cards/characters/hud/Genius_Invokation_TCG_" + kind + ".png", 26, kind.substring(0, 1)));
        Tooltip.install(this, new Tooltip(card.title));
    }
}
