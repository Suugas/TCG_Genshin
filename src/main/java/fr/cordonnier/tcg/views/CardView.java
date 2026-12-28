package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.CardInfo;
import fr.cordonnier.tcg.modelsBis.state.Cost;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.util.List;

public class CardView extends StackPane {
    private final CardInfo card;
    private VBox menu;

    public CardView(CardInfo card, double width, List<Cost> cost) {
        this.card = card;
        CostListView costs = new CostListView(cost, card.cost);
        getChildren().addAll(Images.of("/images/cards/cards/" + card.id + "_Card.jpg", width, card.title), costs);
        setAlignment(costs, Pos.TOP_LEFT);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setStyle("-fx-cursor: hand;");
    }

    public CardInfo getCard() { return card; }
    public boolean hasMenu() { return menu != null; }

    public void showMenu(Button... buttons) {
        menu = new VBox(5, (Node[]) buttons);
        menu.setAlignment(Pos.CENTER);
        getChildren().add(menu);
    }

    public void hideMenu() {
        getChildren().remove(menu);
        menu = null;
    }

    public void select(boolean selected) {
        setTranslateY(selected ? -14 : 0);
        setOpacity(selected ? 0.75 : 1);
    }
}
