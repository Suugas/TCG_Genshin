package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import java.util.List;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopFinished3Controller implements EventHandler<javafx.event.ActionEvent> {
    public final fr.cordonnier.tcg.models.cards.Card c;
    private final fr.cordonnier.tcg.models.Player p;
    public final javafx.scene.image.ImageView fausseCarte;
    public final java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser;
    public final javafx.scene.text.Text title;
    public final javafx.scene.text.Text texte;
    public final javafx.scene.layout.VBox description;
    private final fr.cordonnier.tcg.views.CoopGameView owner;

    public JeuCoopFinished3Controller(fr.cordonnier.tcg.models.cards.Card c, fr.cordonnier.tcg.models.Player p, javafx.scene.image.ImageView fausseCarte, java.util.List<fr.cordonnier.tcg.models.cards.Card> cartesADefausser, javafx.scene.text.Text title, javafx.scene.text.Text texte, javafx.scene.layout.VBox description, fr.cordonnier.tcg.views.CoopGameView owner) {
        this.c = c;
        this.p = p;
        this.fausseCarte = fausseCarte;
        this.cartesADefausser = cartesADefausser;
        this.title = title;
        this.texte = texte;
        this.description = description;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                        StackPane vueCarte = new CardView(c.copier(), p, owner.engine);

                        // 🌟 SCÈNE FANTÔME TRANSPARENTE 🌟
                        javafx.scene.Scene dummyScene = new javafx.scene.Scene(vueCarte);
                        dummyScene.setFill(Color.TRANSPARENT);

                        vueCarte.applyCss();
                        vueCarte.layout();

                        SnapshotParameters params = new SnapshotParameters();
                        params.setFill(Color.TRANSPARENT);
                        fausseCarte.setImage(vueCarte.snapshot(params, null));

                        if (p == owner.plt.listPlayers[0]) fausseCarte.setRotate(180);

                        // --- 🌟 INTERACTION AU CLIC (Défausse + Description) ---
                        fausseCarte.setOnMouseClicked(new fr.cordonnier.tcg.controller.JeuCoopFinished3MouseClickedController(this));
    }
}
