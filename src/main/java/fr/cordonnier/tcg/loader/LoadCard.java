package fr.cordonnier.tcg.loader;

import java.io.File;
import java.io.IOException; // L'outil de lecture
import java.io.InputStream; // Pour la liste de persos
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.cordonnier.tcg.models.Character;
import fr.cordonnier.tcg.models.Deck;
import fr.cordonnier.tcg.models.DeckData;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.Summons;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;


public class LoadCard {

    // ------------------- Equipement CARD -----------------------------
    public List<EquipementCard> loadEquipement(String cheminFichier) {
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = getClass().getResourceAsStream(cheminFichier);

        if (is == null) {
            System.err.println("ERREUR : Le fichier '" + cheminFichier + "' est introuvable dans les ressources.");
            return new ArrayList<>(); // On s'arrête là et on renvoie une liste vide
        }

        try {
            return mapper.readValue(
                    is,
                    new TypeReference<List<EquipementCard>>(){}
            );
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>(); // Retourne une liste vide en cas d'erreur
        }
    }

    // ------------------- Event CARD -----------------------------
    public List<EventCard> loadEvent(String cheminFichier) {
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = getClass().getResourceAsStream(cheminFichier);

        if (is == null) {
            System.err.println("ERREUR : Le fichier '" + cheminFichier + "' est introuvable dans les ressources.");
            return new ArrayList<>(); // On s'arrête là et on renvoie une liste vide
        }

        try {
            return mapper.readValue(
                    is,
                    new TypeReference<List<EventCard>>(){}
            );
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>(); // Retourne une liste vide en cas d'erreur
        }
    }

    // ------------------- Support CARD -----------------------------

    public List<SupportCard> loadSupport(String cheminFichier) {
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = getClass().getResourceAsStream(cheminFichier);

        if (is == null) {
            System.err.println("ERREUR : Le fichier '" + cheminFichier + "' est introuvable dans les ressources.");
            return new ArrayList<>(); // On s'arrête là et on renvoie une liste vide
        }

        try {
            return mapper.readValue(
                    is,
                    new TypeReference<List<SupportCard>>(){}
            );
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>(); // Retourne une liste vide en cas d'erreur
        }
    }

    // ------------------- SUMMONS -----------------------------
    public List<Summons> loadSummons(String cheminFichier) {
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = getClass().getResourceAsStream(cheminFichier);

        if (is == null) {
            System.err.println("ERREUR : Le fichier '" + cheminFichier + "' est introuvable dans les ressources.");
            return new ArrayList<>(); // On s'arrête là et on renvoie une liste vide
        }

        try {
            return mapper.readValue(
                    is,
                    new TypeReference<List<Summons>>(){}
            );
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>(); // Retourne une liste vide en cas d'erreur
        }
    }
    public List<Deck> loadDecks(List<Character> catalogueCarac, List<Card>[] catalogueCards) {

        ObjectMapper mapper = new ObjectMapper();
        List<Deck> decksFinaux = new ArrayList<>();
        File file = new File("decks.json");

        if (!file.exists()) {
            System.out.println("Info : Aucun fichier decks.json trouvé.");
            return decksFinaux;
        }

        try {
            List<DeckData> decksData = mapper.readValue(file, new TypeReference<List<DeckData>>(){});
            for (DeckData data : decksData) {
                Deck d = new Deck(data.name);

                for (int i = 0; i < data.characterIds.size(); i++) {
                    // 1. On trouve le personnage original dans le catalogue
                    Character original = d.trouverCharacter(data.characterIds.get(i), catalogueCarac);

                    if (original != null) {
                        System.out.println("!!!!! L'original n'est pas null !!!!!!");
                        // 2. CRUCIAL : On crée une NOUVELLE instance (un clone)
                        // via le constructeur de copie avant de l'ajouter au deck
                        Character clone = new Character(original);
                        d.getCarac()[i] = clone;
                    }else{
                        System.out.println("!!!!! L'original est null !!!!!!");
                    }
                }

                for (int i = 0; i < data.cardIds.size(); i++) {
                    d.ajouterCard(data.cardIds.get(i), i, catalogueCards);
                }
                decksFinaux.add(d);
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture du fichier JSON.");
            System.out.println("!!!!! FLOP !!!!!!");
            e.printStackTrace();
        }
        return decksFinaux;
    }

    public List<Card>[] createCards() throws Exception {
        List<EquipementCard> mesEquiments = loadEquipement("/cards/equipement.json");
        List<EventCard> mesEvents = loadEvent("/cards/event.json");
        List<Summons> mesSummons = loadSummons("/cards/summons.json");
        List<SupportCard> mesSupports = loadSupport("/cards/support.json");

        List<Card>[] res = (List<Card>[]) new List[4];

        res[0] = (List<Card>)(List) mesEquiments;
        res[1] = (List<Card>)(List) mesEvents;
        res[2] = (List<Card>)(List) mesSummons;
        res[3] = (List<Card>)(List) mesSupports;

        return res;
    }

    public void affichageC(List<Card>[] tab){
        for (int i = 0; i < tab.length; i++){
            for (Card p : tab[i]) {
                System.out.println(p);
            }
        }
    }

    public void affichageD(List<Deck> tab){
        for (Deck x : tab){
            System.out.println(x);
        }
    }

    public static void main(String[] args) throws Exception {
        // 1. On crée l'outil
        LoadCard loader = new LoadCard();
        LoadCharacter loaderCarac = new LoadCharacter();

        List<Card>[] listeDeCarte = loader.createCards();
        List<Character> catalogueCarac = loaderCarac.loadCharac();
        //
        List<Deck> listDeck = loader.loadDecks(catalogueCarac, listeDeCarte);
        Deck d = listDeck.get(0);
        d.setName("test2");
        d.saveDeck();

        // 3. On vérifie que ça marche
        loader.affichageC(listeDeCarte);
        loader.affichageD(listDeck);
    }
}
