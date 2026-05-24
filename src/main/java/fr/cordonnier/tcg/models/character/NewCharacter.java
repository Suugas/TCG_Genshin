package fr.cordonnier.tcg.models.character;

import fr.cordonnier.tcg.models.Element;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

public abstract class NewCharacter {
    private CharacterList id;
    private String name;
    private int pv;
    private int pvMax;
    private List<Skill> skills;
    private Element element;
    private String arme;

    public StackPane getDisplay(){
        return null;
    }

}
