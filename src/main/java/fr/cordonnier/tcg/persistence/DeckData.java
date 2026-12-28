package fr.cordonnier.tcg.persistence;

import fr.cordonnier.tcg.modelsBis.state.CharacterList;
import java.util.ArrayList;
import java.util.List;

/** Même format que l'ancien decks.json. */
public class DeckData {
    public static final int CHARACTERS = 3;
    public static final int CARDS = 30;

    public int id;
    public String name;
    public List<CharacterList> characterIds = new ArrayList<>();
    public List<Integer> cardIds = new ArrayList<>();
}
