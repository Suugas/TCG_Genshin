package fr.cordonnier.tcg.views;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class PlayerView extends VBox {
    public final HandView hand = new HandView();
    public final SupportZoneView supports = new SupportZoneView();
    public final CharacterZoneView characters = new CharacterZoneView();
    public final SummonZoneView summons = new SummonZoneView();
    public final DicePoolView dice = new DicePoolView();
    public final DeckPileView pile = new DeckPileView();
    public final Label name = new Label();

    public PlayerView(boolean top) {
        name.setStyle(Images.OUTLINED + "-fx-font-size: 18px;");
        VBox side = new VBox(8, name, pile, dice);
        side.setAlignment(Pos.CENTER);
        side.setMinWidth(170);
        HBox row = new HBox(30, supports, characters, summons, side);
        row.setAlignment(Pos.CENTER);
        if (top) getChildren().addAll(hand, row);
        else getChildren().addAll(row, hand);
        setAlignment(Pos.CENTER);
    }
}
