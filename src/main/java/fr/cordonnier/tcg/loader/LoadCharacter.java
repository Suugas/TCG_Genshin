package fr.cordonnier.tcg.loader;

import java.io.IOException; // L'outil de lecture
import java.io.InputStream; // Pour la liste de persos
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.cordonnier.tcg.models.Character;

public class LoadCharacter{
    public List<Character> loadCharac() {
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = getClass().getResourceAsStream("/characters.json");

        if (is == null) {
            System.err.println("ERREUR : Le fichier '/characters.json' est introuvable dans les ressources.");
            return new ArrayList<>(); // On s'arrête là et on renvoie une liste vide
        }

        try {
            List<Character> lCharac = mapper.readValue(
                    is,
                    new TypeReference<List<Character>>(){}
            );
            return lCharac;
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>(); // Retourne une liste vide en cas d'erreur
        }
    }

    public void affichage(List<Character> liste){
        for (Character c : liste) {
            System.out.println(c);
        }
    }

    public static void main(String[] args) {
        // 1. On crée l'outil
        LoadCharacter loader = new LoadCharacter();

        // 2. On récupère les données
        List<Character> mesPersos = loader.loadCharac();

        // 3. On vérifie que ça marche
        for (Character p : mesPersos) {
            System.out.println(p);
        }
    }
}
