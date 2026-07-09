package fr.cordonnier.tcg.loader;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

// 🌟 IMPORTS INDISPENSABLES POUR LE BOUCLIER JACKSON 🌟
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.Deck;
import fr.cordonnier.tcg.models.DeckData;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.Summons;

public class LoadCard {

    // --- 🌟 LA MÉTHODE MAGIQUE QUI CONFIGURE L'OUTIL POUR TOUTES LES CARTES 🌟 ---
    private ObjectMapper createConfiguredMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE);
        mapper.setVisibility(PropertyAccessor.SETTER, JsonAutoDetect.Visibility.NONE);
        mapper.setVisibility(PropertyAccessor.IS_GETTER, JsonAutoDetect.Visibility.NONE);
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        return mapper;
    }

    // ------------------- Equipement CARD -----------------------------
    public List<EquipementCard> loadEquipement(String cheminFichier) {
        ObjectMapper mapper = createConfiguredMapper(); // Utilisation de l'outil configuré !
        InputStream is = getClass().getResourceAsStream(cheminFichier);

        if (is == null) {
            System.err.println("ERREUR : Le fichier '" + cheminFichier + "' est introuvable.");
            return new ArrayList<>();
        }

        try {
            return mapper.readValue(is, new TypeReference<List<EquipementCard>>(){});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ------------------- Event CARD -----------------------------
    public List<EventCard> loadEvent(String cheminFichier) {
        ObjectMapper mapper = createConfiguredMapper(); // Utilisation de l'outil configuré !
        InputStream is = getClass().getResourceAsStream(cheminFichier);

        if (is == null) {
            System.err.println("ERREUR : Le fichier '" + cheminFichier + "' est introuvable.");
            return new ArrayList<>();
        }

        try {
            return mapper.readValue(is, new TypeReference<List<EventCard>>(){});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ------------------- Support CARD -----------------------------
    public List<SupportCard> loadSupport(String cheminFichier) {
        ObjectMapper mapper = createConfiguredMapper(); // Utilisation de l'outil configuré !
        InputStream is = getClass().getResourceAsStream(cheminFichier);

        if (is == null) {
            System.err.println("ERREUR : Le fichier '" + cheminFichier + "' est introuvable.");
            return new ArrayList<>();
        }

        try {
            return mapper.readValue(is, new TypeReference<List<SupportCard>>(){});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ------------------- SUMMONS -----------------------------
    public List<Summons> loadSummons(String cheminFichier) {
        ObjectMapper mapper = createConfiguredMapper(); // Utilisation de l'outil configuré !
        InputStream is = getClass().getResourceAsStream(cheminFichier);

        if (is == null) {
            System.err.println("ERREUR : Le fichier '" + cheminFichier + "' est introuvable.");
            return new ArrayList<>();
        }

        try {
            return mapper.readValue(is, new TypeReference<List<Summons>>(){});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ------------------- DECKS -----------------------------
    public List<Deck> loadDecks(List<Character> catalogueCarac, List<Card>[] catalogueCards) {
        ObjectMapper mapper = createConfiguredMapper(); // Utilisation de l'outil configuré !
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
                    Character original = d.trouverCharacter(data.characterIds.get(i), catalogueCarac);

                    if (original != null) {
                        Character clone = Character.getCharacter(original.id);
                        d.getCarac()[i] = clone;
                    } else {
                        System.out.println("!!! L'original est null !!!");
                    }
                }

                for (int i = 0; i < data.cardIds.size(); i++) {
                    d.ajouterCard(data.cardIds.get(i), i, catalogueCards);
                }
                decksFinaux.add(d);
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture du fichier JSON.");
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
        LoadCard loader = new LoadCard();
        LoadCharacter loaderCarac = new LoadCharacter();

        List<Card>[] listeDeCarte = loader.createCards();
        List<Character> catalogueCarac = loaderCarac.loadCharac();

        List<Deck> listDeck = loader.loadDecks(catalogueCarac, listeDeCarte);

        if (!listDeck.isEmpty()) {
            Deck d = listDeck.get(0);
            d.setName("test2");
            d.saveDeck();
        }

        loader.affichageC(listeDeCarte);
        loader.affichageD(listDeck);
    }
}