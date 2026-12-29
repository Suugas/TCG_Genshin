package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import fr.cordonnier.tcg.utils.*;

public class CharacterPortraitView extends ImageView {
    public CharacterPortraitView(Character c) {
        super(ImageCache.getImage("/images/cards/characters/" + c.id.toString().toLowerCase() + "_character_card.png"));
        setFitWidth(100);
        setPreserveRatio(true);
        setCursor(Cursor.HAND);
    }
}
