package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.*;

/** Détail d'un personnage ou d'une carte dans la customisation. */
public class DetailsView extends VBox {
    public final Button change;

    private DetailsView(String buttonText) {
        super(20);
        change = new Button(buttonText);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #2c3e50;");
    }

    public static DetailsView of(CharacterInfo c) {
        DetailsView view = new DetailsView("Changer ce personnage");
        Label info = new Label(c.name + " - " + c.element);
        info.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        VBox description = new VBox(5, info);
        description.setAlignment(Pos.CENTER);
        for (Skill s : c.skills) description.getChildren().add(new SkillDescriptionView(s));
        ScrollPane stats = new ScrollPane(description);
        stats.setMaxHeight(javafx.stage.Screen.getPrimary().getBounds().getHeight() * 0.3);
        stats.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        stats.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        stats.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        view.change.setPrefWidth(200);
        view.getChildren().addAll(CharacterView.portrait(c.id, 100), stats, view.change);
        return view;
    }

    public static DetailsView of(CardInfo card) {
        DetailsView view = new DetailsView("Remplacer la carte");
        Label name = new Label(card.title);
        name.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        view.getChildren().addAll(Images.width("/images/cards/cards/" + card.id + "_Card.jpg", 300),
                new DescriptionView(card), view.change);
        return view;
    }
}
