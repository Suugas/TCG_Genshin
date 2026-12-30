package fr.cordonnier.tcg.loader;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// 🌟 IMPORTS INDISPENSABLES POUR LE BOUCLIER JACKSON (utilisés pour les decks) 🌟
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

    // --- 🌟 LA MÉTHODE MAGIQUE QUI CONFIGURE L'OUTIL 🌟 ---
    // Conservée uniquement pour le chargement des Decks (decks.json)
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
    public List<EquipementCard> loadEquipement() {
        List<EquipementCard> mesEquipements = new ArrayList<>();
        int[] ids = {2001, 2002, 2003, 2004, 2005, 2006, 2007, 2008, 2009, 2010, 2011};

        for (int id : ids) {
            try {
                Card c = Card.getCard(id);
                if (c instanceof EquipementCard) {
                    mesEquipements.add((EquipementCard) c);
                }
            } catch (Exception e) {
                System.err.println("⚠️ Impossible de charger l'équipement ID " + id + " : " + e.getMessage());
            }
        }
        return mesEquipements;
    }

    // ------------------- Event CARD -----------------------------
    public List<EventCard> loadEvent() {
        List<EventCard> mesEvents = new ArrayList<>();
        int[] ids = {
                3000, 3001, 3002, 3003, 3004, 3005, 3006, 3007, 3008, 3009,
                3010, 3011, 3012, 3013, 3014, 3015, 3016, 3017, 3018, 3019,
                3020, 3021, 3022, 3023, 3024, 3025, 3026, 3027, 3028, 3029,
                3030, 3031, 3032, 3033, 3034
        };

        for (int id : ids) {
            try {
                Card c = Card.getCard(id);
                if (c instanceof EventCard) {
                    mesEvents.add((EventCard) c);
                }
            } catch (Exception e) {
                System.err.println("⚠️ Impossible de charger l'événement ID " + id + " : " + e.getMessage());
            }
        }
        return mesEvents;
    }

    // ------------------- Support CARD -----------------------------
    public List<SupportCard> loadSupport() {
        List<SupportCard> mesSupports = new ArrayList<>();
        int[] ids = {4001, 4002, 4003, 4004, 4005, 4006, 4007, 4008, 4009, 4010};

        for (int id : ids) {
            try {
                Card c = Card.getCard(id);
                if (c instanceof SupportCard) {
                    mesSupports.add((SupportCard) c);
                }
            } catch (Exception e) {
                System.err.println("⚠️ Impossible de charger le soutien ID " + id + " : " + e.getMessage());
            }
        }
        return mesSupports;
    }

    // ------------------- SUMMONS -----------------------------
    public List<Summons> loadSummons() {
        List<Summons> mesSummons = new ArrayList<>();
        int[] ids = {5000, 5001, 5002, 5003, 5004};

        for (int id : ids) {
            try {
                Card c = Card.getCard(id);
                if (c instanceof Summons) {
                    mesSummons.add((Summons) c);
                }
            } catch (Exception e) {
                System.err.println("⚠️ Impossible de charger l'invocation ID " + id + " : " + e.getMessage());
            }
        }
        return mesSummons;
    }

    // ------------------- DECKS -----------------------------
    // Cette méthode reste inchangée et continue d'utiliser Jackson pour lire decks.json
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

    @SuppressWarnings("unchecked")
    public List<Card>[] createCards() throws Exception {
        // Les paramètres de chemins ont été retirés car on utilise désormais les classes Java
        List<EquipementCard> mesEquiments = loadEquipement();
        List<EventCard> mesEvents = loadEvent();
        List<Summons> mesSummons = loadSummons();
        List<SupportCard> mesSupports = loadSupport();

        List<Card>[] res = (List<Card>[]) new List[4];

        res[0] = (List<Card>)(List) mesEquiments;
        res[1] = (List<Card>)(List) mesEvents;
        res[2] = (List<Card>)(List) mesSummons;
        res[3] = (List<Card>)(List) mesSupports;

        return res;
    }
}