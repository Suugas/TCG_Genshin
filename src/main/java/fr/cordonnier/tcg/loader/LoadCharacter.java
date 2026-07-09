package fr.cordonnier.tcg.loader;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

// Importations indispensables pour le bouclier Jackson
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;

public class LoadCharacter {

    public List<Character> loadCharac() {
        List<Character> res = new ArrayList<>();
        for (CharacterList ch: CharacterList.values()) res.add(Character.getCharacter(ch));

        return res;

        /*
        ObjectMapper mapper = new ObjectMapper();

        // --- 🌟 LE BOUCLIER ANTI-JAVAFX ABSOLU 🌟 ---
        // 1. On lui dit de ne pas planter s'il trouve un truc inconnu dans le JSON
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        // 2. On lui INTERDIT formellement de lire les méthodes "get...", "is..." et "set..."
        mapper.setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE);
        mapper.setVisibility(PropertyAccessor.SETTER, JsonAutoDetect.Visibility.NONE);
        mapper.setVisibility(PropertyAccessor.IS_GETTER, JsonAutoDetect.Visibility.NONE);

        // 3. On l'oblige à lire UNIQUEMENT les variables (attributs de classe) directement
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        // ----------------------------------------------

        InputStream is = getClass().getResourceAsStream("/characters.json");

        if (is == null) {
            System.err.println("ERREUR : Le fichier '/characters.json' est introuvable dans les ressources.");
            return new ArrayList<>();
        }

        try {
            List<Character> lCharac = mapper.readValue(
                    is,
                    new TypeReference<List<Character>>(){}
            );
            return lCharac;
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public void affichage(List<Character> liste){
        for (Character c : liste) {
            System.out.println(c);
        }
    }

    public static void main(String[] args) {
        LoadCharacter loader = new LoadCharacter();
        List<Character> mesPersos = loader.loadCharac();

        for (Character p : mesPersos) {
            System.out.println(p);
        }

         */
    }
}