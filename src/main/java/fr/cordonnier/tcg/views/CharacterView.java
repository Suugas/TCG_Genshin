package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.character.Character;
import javafx.scene.layout.StackPane;

public class CharacterView extends StackPane {
    private Character character;

    public CharacterView(Character character) {
        this.character = character;
    }
}
