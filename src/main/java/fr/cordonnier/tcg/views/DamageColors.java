package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.DgtType;
import javafx.scene.paint.Color;

final class DamageColors {
    private DamageColors() {}

    static Color of(DgtType type) {
        return switch (type) {
            case PYRO -> Color.rgb(255, 51, 51, 1);
            case HYDRO -> Color.BLUE;
            case CRYO -> Color.LIGHTBLUE;
            case ELECTRO -> Color.PURPLE;
            case GEO -> Color.ORANGE;
            case ANEMO -> Color.LIGHTCYAN;
            case DENDRO -> Color.GREEN;
            case PHYSICAL, PIERCING -> Color.rgb(56, 56, 56);
        };
    }
}
