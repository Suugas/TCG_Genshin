package fr.cordonnier.tcg.models;

import java.util.ArrayList;
import java.util.List;

import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.utils.ActionManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

public class Player {
    private String name;
    private Deck deck;
    private DicePool pool;
    public List<Dice> selectedDices = new ArrayList<>();
    public boolean playing = false;
    private List<Card> pioche = new ArrayList<>();
    private List<Card> main = new ArrayList<>();
    private List<Card> sum = new ArrayList<>();
    private List<Card> sup = new ArrayList<>();
    private List<Card>[] plateau = (List<Card>[]) new List[2];
    private boolean finTour = false;
    public boolean boutonSwitchActive = false;
    public int skillState = 1;
    public Card carteSelected;


    public void creerPioche(){
        pioche.clear();
        for(Card c: deck.getCards()){
            if (c != null) {
                pioche.add(c);
            }
        }
    }

    /**
     * Constructeur de Player
     * @param name
     * @param i le nombre de dés à chaques tours
     */
    public Player(String name, int i, Deck d){
        this.name = name;
        pool = new DicePool(i);
        plateau[0] = sup;
        plateau[1] = sum;
        this.deck = d;
        creerPioche();
    }

    public void lancerPool(){
        pool.lancerDices();
    }

    public void piocherCard(int x, Plateau plt, App app){
        Timeline timeline = new Timeline();

        for(int y = 0; y < x; y++) {
            // 1. On crée un décalage de 200ms entre chaque tirage
            KeyFrame frame = new KeyFrame(Duration.millis(y * 200), e -> {
                if (!pioche.isEmpty()) {
                    int i = (int) (Math.random() * pioche.size());
                    Card c = pioche.get(i);
                    pioche.remove(c);
                    main.add(c);

                    // 2. On lance l'animation de vol visuelle (une fausse carte)
                    animePiocheCard(c, plt, app);
                } else {
                    System.out.println("!!! y'a plus de carte !!!");
                }
            });
            timeline.getKeyFrames().add(frame);
        }

        // 3. 🌟 QUAND TOUT LE TIRAGE EST FINI...
        timeline.setOnFinished(e -> {
            // On patiente 400ms pour laisser à la toute dernière carte le temps d'atterrir
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(Duration.millis(400));
            pause.setOnFinished(ev -> {
                // 4. On rafraîchit la vraie main du joueur d'un seul coup !
                plt.updateMainP(app, this);
            });
            pause.play();
        });

        timeline.play();
    }

    public void animePiocheCard(Card c, Plateau plt, App app){
        // 1. Trouver la position de départ (La Pioche sur l'écran)
        Node piocheVisuelle = null;
        String idRecherche = (this == plt.listPlayers[0]) ? "PIOCHE_J1" : "PIOCHE_J2";
        for (Node n : plt.grid.getChildren()) {
            if (idRecherche.equals(n.getId())) {
                piocheVisuelle = n;
                break;
            }
        }

        if (piocheVisuelle == null) return; // Sécurité
        double[] posStart = plt.getPos(piocheVisuelle); // Le centre de la pioche

        // 2. Créer une FAUSSE carte juste pour l'animation
        ImageView fausseCarte = new ImageView(new javafx.scene.image.Image(getClass().getResourceAsStream("/images/cards/verso_card.png")));
        fausseCarte.setFitWidth(100);
        fausseCarte.setPreserveRatio(true);

        // 🌟 L'ASTUCE MAGIQUE : On dit au GridPane "Ignore cette image, je gère ses coordonnées moi-même"
        fausseCarte.setManaged(false);

        // On la place sur la pioche (en ajustant pour que son centre colle au centre de la pioche)
        fausseCarte.setLayoutX(posStart[0] - 50);
        fausseCarte.setLayoutY(posStart[1] - 70);

        // On l'ajoute au jeu, tout au-dessus des autres cartes
        plt.grid.getChildren().add(fausseCarte);
        fausseCarte.setViewOrder(-10.0);

        // 3. Définir la cible (Le centre approximatif de la main du joueur)
        double endX = plt.grid.getWidth() / 2;
        // Si c'est J1 (en haut), on va vers Y=100. Si c'est J2, vers le bas (hauteur - 100).
        double endY = (this == plt.listPlayers[0]) ? 100 : plt.grid.getHeight() - 100;

        // 4. L'animation de vol
        TranslateTransition vol = new TranslateTransition(Duration.millis(400), fausseCarte);
        vol.setToX(endX - posStart[0]);
        vol.setToY(endY - posStart[1]);

        // Un petit effet de vrille en l'air pendant la distribution !
        javafx.animation.RotateTransition vrille = new javafx.animation.RotateTransition(Duration.millis(400), fausseCarte);
        vrille.setByAngle(360);

        javafx.animation.ParallelTransition animCombo = new javafx.animation.ParallelTransition(vol, vrille);

        // 5. À la fin du vol, la fausse carte "fond" dans la main et on la supprime
        animCombo.setOnFinished(e -> {
            plt.grid.getChildren().remove(fausseCarte);
        });

        animCombo.play();
    }

    public void useCard(Card c, Plateau plt, App app, Character charac){
        // SUMMONS
        if(c instanceof Summons){
            useSummons((Summons)c, plt, app);
        }
        // SUPPORT
        else if (c instanceof SupportCard){
            useSupportCard((SupportCard)c, plt, app);
        }
        // ÉQUIPEMENT
        else if (c instanceof EquipementCard){
            EquipementCard equipementCard = (EquipementCard)c;
            switch (equipementCard.getType()) {
                case ARTEFACT -> charac.getData().arte = (EquipementCard) c;
                case WEAPON -> charac.getData().weapon = (EquipementCard) c;
                case TALENT -> charac.getData().talent = (EquipementCard) c;
            }
            main.remove(c);
            plt.updateSumm(app, this);
        }
        // EVENT
        else if (c instanceof EventCard){
            main.remove(c);
        }
        plt.updateMain(app);
    }

    public void useSummons(Summons c, Plateau plt, App app){
        this.sum.add(c);
        main.remove(c);
        plt.updateSumm(app, this);
    }

    public void useSupportCard(SupportCard c, Plateau plt, App app){
        this.sup.add(c);
        main.remove(c);
        plt.updateSupp(app, this);
    }

    public void switchNextCarac(Plateau plt, App app){
        int id = 0;
        for (Character c: getCharac()){
            if (c.getFront()){
                break;
            }
            id++;
        }
        id++;
        if (id > 2) id = 0;
        switchFront(getCharac()[id], plt, app);
        System.out.println("Le perso " + getCharac()[id] + " est désormais en front");
    }

    public void switchFront(Character c, Plateau plt, App app){
        getFront().setFront(false);
        c.setFront(true);
        plt.updateCharac(app);
    }

    public void finTour(Plateau plt, App app){
        for (Character c: getCharac()){
            if (c != null && c.getData() != null) {
                for (Effect e: c.getData().listEffect) if (e.getTag() == EffectTag.DOT) e.triggerEffect();
                c.getData().listEffect.removeIf(effect -> effect.getDuration() == 0);
            }
        }
        plt.updateCharac(app);
    }

    public void finManche(Plateau plt, App app, Runnable onFinished){
        ActionManager manager = new ActionManager();

        // 1. Les DOTs (Poison, Brûlure, etc.)
        for (Character c : getCharac()) {
            if (c != null && c.getData() != null) {
                // On copie la liste pour éviter les crashs si on supprime un effet
                List<Effect> effets = new ArrayList<>(c.getData().listEffect);
                for (Effect e : effets) {
                    if (e.getTag() == EffectTag.DOT) {
                        manager.ajouterAction(fin -> {
                            e.triggerEffect(); // Applique les dégâts
                            plt.updateCharac(app); // Met à jour les PV à l'écran

                            // On fait une pause de 500ms pour laisser le joueur voir les dégâts !
                            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(Duration.millis(500));
                            pause.setOnFinished(ev -> fin.run()); // "Au suivant !"
                            pause.play();
                        });
                    }
                }
                // Nettoyer les effets expirés en silence
                manager.ajouterAction(fin -> {
                    c.getData().listEffect.removeIf(effect -> effect.getDuration() == 0);
                    fin.run();
                });
            }
        }

        // 2. Les Summons (Invocations)
        // On copie la liste pour pouvoir supprimer les invocations mortes sans faire planter la boucle
        List<Summons> summonsCopie = new ArrayList<>(getSum());
        for (Summons s : summonsCopie) {
            manager.ajouterAction(fin -> {
                s.activation(this, plt, app, null); // Lance le missile ou l'explosion

                // On simule le temps de vol du missile (ex: 800ms) avant de passer à l'invocation suivante
                javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(Duration.millis(1500));
                pause.setOnFinished(ev -> fin.run());
                pause.play();
            });
        }

        // On supprime les invocations dont la durée est à 0 et on met à jour le visuel
        manager.ajouterAction(fin -> {
            this.sum.removeIf(c -> c instanceof Summons && ((Summons)c).getDuration() == 0);
            plt.updateSumm(app, this);
            fin.run();
        });

        // 3. Les Supports (Même logique)
        List<SupportCard> supportsCopie = new ArrayList<>(getSup());
        for (SupportCard supCard : supportsCopie) {
            manager.ajouterAction(fin -> {

                javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(Duration.millis(300));
                pause.setOnFinished(ev -> fin.run());
                pause.play();
            });
        }

        manager.ajouterAction(fin -> {
            this.sup.removeIf(c -> c instanceof SupportCard && ((SupportCard)c).getDuration() == 0);
            plt.updateSupp(app, this);
            fin.run();
        });

        // 🌟 Lancement de la machine !
        manager.jouerProchaineAction(() -> {
            // Quand la file est totalement vide, on met à jour le personnage actif et on rend la main
            if (getFront() != null) {
                getFront().displaySkillCharac(this, plt, app);
            }
            if (onFinished != null) onFinished.run();
        });
    }

    public boolean teamIsAlive() {
        int persoVivant = 0;

        for (Character c : deck.getCarac()) {
            if (c != null) { // <--- LA PROTECTION EST ICI
                // On vérifie si le personnage est mort
                if (c.getCurrentHp() > 0) {
                    persoVivant++;
                }
            }
        }

        // Une équipe est en vie s'il reste au moins un perso non mort
        return !(persoVivant== 0);
    }

    /**
     * Méthode pour convertir un dé en dé voulu
     */
    public void convertirDiceVoulu(Plateau plt, List<Dice> dices, App app){
        for (Dice d: dices){
            d.changerFace(getFront().getElement());
        }
    }

    //----------------------------------------------
    //                  CHECK
    // ----------------------------------------------

    public boolean checkEffect(EffectType effect){
        for(Effect e: getFront().getData().listEffect){
            if(e.getType() == effect) return true;
        }
        return false;
    }

    //----------------------------------------------
    //             GETTER / SETTER
    //----------------------------------------------

    public Character getNextCharacter(){
        int id = 0;
        for (Character c: getCharac()){
            if (c.getFront()){
                break;
            }
            id++;
        }
        id++;
        if (id > 2) id = 0;
        return getCharac()[id];
    }

    public SupportCard getSupportCard(int id){
        for(SupportCard s: getSup()) if(s.getId() == id) return s;
        return null;
    }

    public Deck getDeck(){
        return this.deck;
    }

    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    public boolean isPlaying(){
        return playing;
    }

    public DicePool getPool(){
        return pool;
    }

    public void setPool(List<Dice> p){
        pool.setPool(p);
    }

    public String getName(){
        return name;
    }

    public void setName(String n){
        name = n;
    }

    public Character getFront(){
        for (Character c:getCharac()){
            if (c.getFront()){
                return c;
            }
        }
        return null;
    }

    public boolean getFinTour(){
        return finTour;
    }

    public void setFinTour(boolean b){
        finTour = b;
    }

    public List<Card> getMain(){
        return main;
    }
    public List<Summons> getSum(){
        List<Summons> res = new ArrayList<Summons>();
        for (Card c: sum) res.add((Summons)c);
        return res;
    }
    public List<SupportCard> getSup(){
        List<SupportCard> res = new ArrayList<SupportCard>();
        for (Card c: sup) res.add((SupportCard) c);
        return res;
    }

    public List<Card>[] getPlateau(){
        return plateau;
    }

    public Character[] getCharac(){
        return deck.getCarac();
    }

    public String toString(){
        return (name);
    }

    public boolean checkCost(List<Dice> cost) {
        // 1. Création de la liste temporaire (copie profonde des dés actuels)
        List<Dice> tempPool = new ArrayList<>(this.pool.getPool());
        // 3. Parcours du coût demandé
        for (Dice dRequired : cost) {
            // On cherche le dé dans notre liste temporaire
            Dice trouve = DicePool.rechercherDice(dRequired.getFace(), tempPool);
            if (trouve != null) {
                tempPool.remove(trouve);
            } else {
                // Si rechercherDice renvoie null, le dé manque -> échec
                return false;
            }
        }
        return true;
    }

    public void desacCard(){
        for (Card c: main){
            c.activation = false;
        }
    }

    public void consommerCost(List<Dice> cost) {
        System.out.println("Consommation du coût en cours...");

        // TRÈS IMPORTANT : Trier pour consommer les dés spécifiques AVANT les OMNI
        List<Dice> sortedCost = new ArrayList<>(cost);

        for (Dice d : sortedCost) {
            Dice trouve = DicePool.rechercherDice(d.getFace(), pool.getPool());
            if (trouve != null) {
                // On retire le dé trouvé de la VRAIE pool
                pool.getPool().remove(trouve);
            }
        }
    }

}
