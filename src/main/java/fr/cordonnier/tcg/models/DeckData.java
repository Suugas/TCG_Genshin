package fr.cordonnier.tcg.models;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cordonnier.tcg.models.character.CharacterList;

public class DeckData {
    public int id;
    public String name;
    @JsonProperty("characterIds")
    public List<CharacterList> characterIds; // Liste d'IDs (String)
    @JsonProperty("cardIds")
    public List<Integer> cardIds;      // Liste d'IDs (int) selon ta classe Card

    public DeckData() {} // Nécessaire pour Jackson

    public String toString(){
        String res = "";
        res += id + " | " + name + " :\n";
        for (CharacterList c: characterIds) res += c + " ";
        res += "\n";
        for (Integer c: cardIds) res += c + " ";
        return res;
    }
}
