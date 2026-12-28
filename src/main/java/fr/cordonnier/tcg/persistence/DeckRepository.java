package fr.cordonnier.tcg.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.cordonnier.tcg.modelsBis.state.CharacterList;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DeckRepository {
    private final File file = new File("decks.json");
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private final List<DeckData> decks = new ArrayList<>();

    public DeckRepository() {
        try {
            if (file.exists()) decks.addAll(mapper.readValue(file, new TypeReference<List<DeckData>>() {}));
        } catch (IOException e) {
            System.err.println("decks.json illisible : " + e.getMessage());
        }
        if (decks.isEmpty()) decks.add(starter());
    }

    public List<DeckData> all() { return decks; }

    public DeckData create(String name) {
        DeckData d = starter();
        d.id = decks.stream().mapToInt(x -> x.id).max().orElse(0) + 1;
        d.name = name;
        decks.add(d);
        return d;
    }

    public void save() {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, decks);
        } catch (IOException e) {
            System.err.println("Impossible d'écrire decks.json : " + e.getMessage());
        }
    }

    private static DeckData starter() {
        DeckData d = new DeckData();
        d.name = "Deck de départ";
        d.characterIds = new ArrayList<>(List.of(CharacterList.GANYU, CharacterList.MONA, CharacterList.KAMISATO_AYAKA));
        int[] ids = {4005, 4006, 4007, 4008, 4009, 4010, 4001, 4002, 4004, 4003,
                3031, 3032, 3004, 3033, 3000, 3002, 3007, 3024, 3001, 3034,
                2004, 2005, 2006, 2007, 2008, 2009, 3031, 3032, 3004, 3002};
        for (int id : ids) d.cardIds.add(id);
        return d;
    }
}
