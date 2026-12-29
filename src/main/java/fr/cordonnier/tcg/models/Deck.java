package fr.cordonnier.tcg.models;

import fr.cordonnier.tcg.models.cards.PlaceholderCard;

import fr.cordonnier.tcg.views.*;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.cordonnier.tcg.models.cards.Card;

public class Deck {
    private int id;
    private String name;
    private Character[] persos = new Character[3];
    private Card[] cartes = new Card[30];
    public static List<Integer> lastID = new ArrayList<>();

    public Deck(String name){
        this.name = name;
        if (lastID.size() == 0) {
            id = 0;
        }else {
            id = lastID.get(lastID.size()-1) + 1;
        }
        for (int i = 0; i<30; i++){
            cartes[i] = null;
        }


        lastID.add(id);
    }

    public Deck(App app, String name){
        this.name = name;
        if (lastID.size() == 0) {
            id = 0;
        }else {
            id = lastID.get(lastID.size()-1) + 1;
        }

        // 1. On utilise l'index 'i' pour insérer directement dans le tableau
        for (int i = 0; i < this.cartes.length; i++) {
            this.cartes[i] = app.getCardByID(0).copier();
        }

        // 2. Même chose pour les personnages
        for (int i = 0; i < this.persos.length; i++) {
            this.persos[i] = Character.getCharacter(CharacterList.EXEMPLE);
        }

        lastID.add(id);
    }

    public Deck(Character[] charac, Card[] cards){
        this.persos = charac;
        this.cartes = cards;
        this.name = "";
    }

    /**
     * Méthode pour ajouter un Personnage au deck
     *
     * @param id le personnage à ajouter
     * @param place où ajouter le personnage
     */
    public boolean ajouterCharacter(CharacterList id, int place, List<Character> listCarac){
        // Test si place est bien dans le deck
        if ((place < 0)||(place > 2)){
            System.err.println("ERROR : L'emplacement où ajouter le personnage n'existe pas.\nVous essayez de la mettre en dehors des 3 emplacement du deck");
            return false;
        }

        // Test si le perso a ajouter existe
        Character nPerso = trouverCharacter(id, listCarac);
        if (nPerso == null){
            return false;
        }

        persos[place] = nPerso;

        return true;
    }


    /**
     * Méthode pour retirer un Personnage au deck
     *
     * @param place du personnage a retirer
     * @return si OUI ou NON le personnage a était retirer
     */
    public boolean retirerCharacter(int place){
        // Test si place est bien dans le deck
        if ((place < 0)||(place > 2)){
            System.err.println("ERROR : L'emplacement où ajouter le personnage n'existe pas.\nVous essayez de la mettre en dehors des 3 emplacement du deck");
            return false;
        }

        if (persos[place] != null){
            persos[place] = null;
            return true;
        }
        return false;
    }

    /**
     * Méthode pour ajouter une Carte au deck
     * @param id l'id de la carte ajouter au deck
     * @param place la place où ajouter la carte
     * @param listCard le tableau de list dans lequel chercher la carte
     * @return si OUI ou NON la carte a était ajouté
     */
    public boolean ajouterCard(int id, int place, List<Card>[] listCard){
        // Test si place est bien dans le deck
        if ((place < 0)||(place > 30)){
            System.err.println("ERROR : L'emplacement où ajouter le personnage n'existe pas.\nVous essayez de la mettre en dehors des 3 emplacement du deck");
            return false;
        }

        // Test si le perso a ajouter existe
        Card nCarte = id == 0 ? new PlaceholderCard() : trouverCard(id, listCard);
        if (nCarte == null){
            return false;
        }

        cartes[place] = nCarte.copier();
        return true;
    }

    /**
     * Méthode pour retirer une Carte au deck
     * @param place l'id de la carte a retirer
     * @return si OUI ou NON la carte a été retirer
     */
    public boolean retirerCard(int place){
        // Test si place est bien dans le deck
        if ((place < 0)||(place > 30)){
            System.err.println("ERROR : L'emplacement où ajouter le personnage n'existe pas.\nVous essayez de la mettre en dehors des 3 emplacement du deck");
            return false;
        }

        if (cartes[place] != null){
            cartes[place] = null;
            return true;
        }
        return false;
    }

    /**
     * Méthode pour échanger 2 personnages de places
     * @param place1 la place du 1er perso
     * @param place2 la place de 2nd perso
     * @return si OUI ou NON les personnages on était échangé
     */
    public void echangerCharacters(int place1, int place2){
        Character temp = persos[place1];
        persos[place1] = persos[place2];
        persos[place2] = temp;
    }

    public static List<Card> trierParCoutCrois(List<Card> listCard){
        List<Card> cards = new ArrayList<>(listCard);
        cards.sort(Comparator.comparingInt(c -> Cost.calculerQte(c.getCost())));
        return cards;
    }


    //----------------------------------------------
    //                Getter/Setter
    //----------------------------------------------

    public int getId(){
        return id;
    }

    public String getName(){
        return name;
    }

    public Character[] getCarac(){
        return persos;
    }

    public Card[] getCards(){
        return cartes;
    }

    public void setId(int id){
        int i = 0;
        for(int x : lastID){
            if(x == id){
                i = 1;
            }
        }
        if (i == 0){
            this.id = id;
            lastID.add(id);
        }else{
            System.out.println("L'id rentrée existe déjà");
        }
    }

    public void setName(String n){
        this.name = n;
    }

    //----------------------------------------------
    //                  Finders
    //----------------------------------------------

    /**
     * Méthode pour rechercher un personnage dans une list de personnage
     * @param listCarac la liste dans laquel chercher
     * @param id l'id du personnage a trouver
     * @return le personnge si il est trouvé sinon null
     */
    public static Character trouverCharacter(CharacterList id, List<Character> listCarac){
        for (int i = 0; i<listCarac.size(); i++){
            if (listCarac.get(i).id == id){
                return listCarac.get(i);
            }
        }
        System.err.println("ERROR : Le personnage que vous essayer de chercher n'existe pas :" + id);
        return null;
    }

    /**
     * Crée une copie unique du deck pour un joueur spécifique.
     * Cela garantit que les personnages ont leurs propres instances de data[].
     * @return Un nouveau Deck identique mais avec des instances de personnages uniques.
     */
    public Deck clonerPourJoueur() {
        Deck copie = new Deck(this.name);
        copie.id = this.id; // On garde le même ID de deck

        // Clonage profond des personnages
        for (int i = 0; i < this.persos.length; i++) {
            if (this.persos[i] != null) {
                copie.persos[i] = Character.getCharacter(this.persos[i].id);
            }
        }

        // 🌟 LA CORRECTION EST ICI : Clonage profond des cartes !
        // On n'utilise plus System.arraycopy. On copie chaque carte individuellement.
        for (int i = 0; i < this.cartes.length; i++) {
            if (this.cartes[i] != null) {
                copie.cartes[i] = this.cartes[i].copier(); // Grâce au polymorphisme !
            }
        }

        return copie;
    }
    /**
     * Méthode pour rechercher une carte a partir de son id dans une liste de cartes
     *
     * @param id l'id de la carte a trouver
     * @param listCard la list de cartes dans laquel chercher
     * @return la carte si elle est trouvé et null sinon
     */
    public Card trouverCard(int id, List<Card>[] listCard){
        for (int i = 0; i<listCard.length; i++){
            for (int j = 0; j<listCard[i].size(); j++){
                if (listCard[i].get(j).getId() == id){
                    return listCard[i].get(j);
                }
            }
        }
        System.err.println("ERROR : La carte que vous essayer de charcher n'existe pas");
        return null;
    }
    //----------------------------------------------
    //                  Writer
    //----------------------------------------------
    public DeckData convertToData(Deck deck) {
        DeckData data = new DeckData();
        data.id = deck.getId();
        data.name = deck.getName();

        // On extrait les IDs des personnages
        data.characterIds = new ArrayList<>();
        for (Character c : deck.getCarac()) {
            if (c != null) data.characterIds.add(c.id);
        }

        // On extrait les IDs des cartes
        data.cardIds = new ArrayList<>();
        for (Card c : deck.getCards()) {
            if (c != null) data.cardIds.add(c.getId());
        }

        return data;
    }

    public void saveDeck() {
        ObjectMapper mapper = new ObjectMapper();
        File file = new File("decks.json");
        List<DeckData> decksExistants = new ArrayList<>();

        // 1. Charger les decks déjà présents dans le fichier
        if (file.exists()) {
            try {
                // On lit le fichier actuel pour obtenir la liste complète
                decksExistants = mapper.readValue(file, mapper.getTypeFactory().constructCollectionType(List.class, DeckData.class));
            } catch (IOException e) {
                System.err.println("Erreur lors de la lecture des decks existants.");
                // Si le fichier est corrompu ou vide, on commence avec une liste vide
            }
        }

        // 2. Convertir le deck actuel (this) en format "léger"
        DeckData nouveauData = convertToData(this);

        // 3. Vérifier si l'ID existe déjà pour mettre à jour ou ajouter
        boolean existeDeja = false;
        for (int i = 0; i < decksExistants.size(); i++) {
            if (decksExistants.get(i).id == nouveauData.id) {
                // Si l'ID est trouvé, on remplace l'ancienne version par celle-ci
                decksExistants.set(i, nouveauData);
                existeDeja = true;
                break;
            }
        }

        if (!existeDeja) {
            // Si l'ID n'a pas été trouvé, on l'ajoute simplement à la liste
            decksExistants.add(nouveauData);
        }

        // 4. Écriture du fichier JSON avec la liste mise à jour
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, decksExistants);
            System.out.println("Sauvegarde réussie (Mise à jour/Ajout) dans : " + file.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Erreur lors de l'écriture du fichier JSON.");
            e.printStackTrace();
        }
    }
    //----------------------------------------------
    //                  toString
    //----------------------------------------------
    @Override
    public String toString(){
        String res = "deck.";
        for (int i = 0; i<3; i++){
            if (getCarac()[i] != null) res += getCarac()[i].id.name();
            else res += "null";
            if (i!=2) res += ":";
        }
        res+=".";
        for (int i = 0; i<30; i++){
            if (getCards()[i] != null) res += getCards()[i].getId();
            else res += "null";
            if (i != 29) res += ":";
        }
        return res;
    }

    public Node affichageDeck(){
        StackPane stack = new StackPane();
        stack.setAlignment(Pos.CENTER);

        Character[] persos = this.getCarac();

        // Paramètres d'ajustement
        double[] rotations = {-15, 0, 15}; // Gauche, Centre, Droite
        double[] decalagesX = {-60, 0, 60}; // Pour la superposition

        for (int i = 0; i < persos.length; i++) {
            if (persos[i] != null) {
                Node vue = new CharacterPortraitView(persos[i]);

                // On applique l'orientation
                vue.setRotate(rotations[i]);

                // On applique le décalage pour la superposition
                vue.setTranslateX(decalagesX[i]);

                // Optionnel : décalage vertical pour un effet courbe
                if (i != 1) vue.setTranslateY(10);

                stack.getChildren().add(vue);
            }
        }

        return stack;
    }

    public static void main(String[] args) {
        Deck deck = new Deck("test");

        System.out.println(deck);

    }
}