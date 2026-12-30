package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.views.*;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.utils.ParticleSystem;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.List;

/** Ce que le modèle demande à l'écran. */
public interface GameDisplay {
    CoopBoardView board();
    StackPane window();
    Region fog();
    ParticleSystem particles();
    void launch();
    void rollPhase(Runnable then);
    void displayDiceSelector(Player p, List<Cost> costs, boolean consume, Runnable action, Node description);
    void displayCardSelector(Player p, List<Card> cards, int count, String title);
    void lancerEcranFin();
}
