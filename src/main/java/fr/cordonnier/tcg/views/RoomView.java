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

/** Fenêtre « Connexion au serveur ». */
public class RoomView extends VBox {
    public final TextField pseudo = new TextField("");
    public final TextField room = new TextField("");
    public final Label error = new Label("");
    public final Button valid = new Button("Valider");

    public RoomView() {
        super(12);
        Label labelId = new Label("Pseudo");
        Label labelRoom = new Label("ID de la room :");
        labelId.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");
        labelRoom.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");
        pseudo.setPromptText("ex: XX_Wither57_XX");
        room.setPromptText("ex: 5000");
        error.setStyle("-fx-text-fill: red; -fx-font-size: 13px;");
        valid.setStyle("-fx-font-size: 16px; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        valid.setMaxWidth(Double.MAX_VALUE);
        getChildren().addAll(labelId, pseudo, labelRoom, room, error, valid);
        setPadding(new Insets(25));
        setAlignment(Pos.CENTER_LEFT);
        setPrefWidth(350);
        setStyle("-fx-background-color: #2c3e50;");
    }
}
