package fr.cordonnier.tcg.models;

import fr.cordonnier.tcg.models.effect.Infusion;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import java.util.*;

import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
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
    public List<Dice> guaranteedDices = new ArrayList<>();      // List de dés garantis
    private boolean finTour = false;
    public boolean boutonSwitchActive = false;
    public Map<Condition, Boolean> conditions = new HashMap<>();
    public int skillState = 1;
    public Card carteSelected;
    public boolean onAnimation = false;
    public HBox skillsBox;
    public List<CostReduction> switchReductions = new ArrayList<>();
    public boolean over = false;


    public void creerPioche()
    {
        pioche.clear();
        for(Card c: deck.getCards()){
            if (c != null && !(c instanceof PlaceholderCard)) {
                pioche.add(c);
            }
        }
    }

    /**
     * Constructeur de Player
     * @param name
     * @param i le nombre de dés à chaques tours
     */
    public Player(String name, int i, Deck d)
    {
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

    public void piocherCard(int x, GameEngine engine, Runnable finAction)
    {
        int cartesAPiocher = Math.min(x, pioche.size()); // Sécurité si le deck est presque vide

        if (cartesAPiocher == 0) {
            // S'il n'y a plus de cartes, on prévient quand même le engine qu'on a "fini" pour ne pas le figer
            if (finAction != null) finAction.run();
            return;
        }

        Runnable actionApresPioche = ()->{
            if (finAction != null) finAction.run();
        };

        int[] nbCartesPioche = {0};
        Runnable validerNbCartesPioche = () -> {
            nbCartesPioche[0]++;
            if (nbCartesPioche[0] == cartesAPiocher) actionApresPioche.run();
        };

        for(int y = 0; y < cartesAPiocher; y++) {

            int i = (int) (Math.random() * pioche.size());
            Card c = pioche.get(i);
            pioche.remove(c);
            main.add(c);

            // On a retiré le "if (this == engine.p2)" qui bloquait le Joueur 1
            animePiocheCard(c, engine, y, cartesAPiocher, validerNbCartesPioche);
        }
    }

    public void animePiocheCard(Card c, GameEngine engine, int index, int cartesAPiocher, Runnable finAction)
    {
        // 1. Position de la pioche (Départ)
        Node piocheVisuelle = null;
        String idRecherche = (this == engine.board().listPlayers[0]) ? "PIOCHE_J1" : "PIOCHE_J2";
        for (Node n : engine.board().grid.getChildren()) {
            if (idRecherche.equals(n.getId())) {
                piocheVisuelle = n;
                break;
            }
        }
        if (piocheVisuelle == null) return;
        double[] posStart = engine.board().getPos(piocheVisuelle);

        // 2. Création de la fausse carte (Dos visible)
        ImageView fausseCarte = new ImageView(ImageCache.getImage("/images/cards/verso_card.png"));
        fausseCarte.setFitWidth(133);
        fausseCarte.setPreserveRatio(true);
        fausseCarte.setManaged(false); // Ignore la grille
        fausseCarte.setLayoutX(posStart[0] - 50);
        fausseCarte.setLayoutY(posStart[1] - 70);

        engine.board().grid.getChildren().add(fausseCarte);
        fausseCarte.setViewOrder(-10.0); // Toujours au-dessus

        // 3. Calculs des trajectoires
        double screenWidth = engine.board().grid.getWidth();
        double screenHeight = engine.board().grid.getHeight();

        // --- Le Centre du Joueur ---
        double spacing = 150; // Espace entre les cartes
        double startOffsetX = (screenWidth / 2) - ((cartesAPiocher - 1) * spacing / 2.0);
        double targetCenterX = startOffsetX + (index * spacing);

        // 🌟 NOUVEAU CALCUL DU CENTRE Y 🌟
        // Joueur 1 = 25% de l'écran (haut) / Joueur 2 = 75% de l'écran (bas)
        double targetCenterY = (this == engine.board().listPlayers[0]) ? screenHeight * 0.5 - 180 : screenHeight * 0.5 + 180;

        // --- La Main (Arrivée) ---
        double endX = screenWidth / 2;
        double endY = (this == engine.board().listPlayers[0]) ? 100 : screenHeight - 100;

        // 4. LES ANIMATIONS
        PauseTransition delay = new PauseTransition(Duration.millis(index * 100)); // INTERVALE entre les pioches

        TranslateTransition vol1 = new TranslateTransition(Duration.millis(300), fausseCarte);
        vol1.setToX(targetCenterX - posStart[0]);
        vol1.setToY(targetCenterY - posStart[1]);

        ScaleTransition flipOut = new ScaleTransition(Duration.millis(150), fausseCarte);
        flipOut.setToX(0);
        flipOut.setOnFinished(new fr.cordonnier.tcg.controller.PlayerFinishedController(fausseCarte, c, engine, this));

        ScaleTransition flipIn = new ScaleTransition(Duration.millis(150), fausseCarte);
        flipIn.setToX(1);

        PauseTransition pauseLecture = new PauseTransition(Duration.millis(800));

        TranslateTransition vol2 = new TranslateTransition(Duration.millis(300), fausseCarte);
        vol2.setToX(endX - posStart[0]);
        vol2.setToY(endY - posStart[1]);

        SequentialTransition sequence = new SequentialTransition(
                delay, vol1, flipOut, flipIn, pauseLecture, vol2
        );

        sequence.setOnFinished(new fr.cordonnier.tcg.controller.PlayerFinished2Controller(engine, fausseCarte, index, cartesAPiocher, finAction, this));

        sequence.play();
    }

    public void defausser(List<Card> cards, GameEngine engine)
    {
        for(int i = 0; i < cards.size(); i++){
            Card c = cards.get(i);
            if (main.contains(c)) main.remove(c);
            pioche.add(c); // On la remet sous le deck

            animeDefausseCard(c, engine, i, cards.size());
        }
        // On met à jour la main IMMÉDIATEMENT pour que les cartes disparaissent de l'UI
        // pendant que leurs "fantômes" s'envolent vers le deck
        engine.board().updateMainP(engine, this);
    }

    public void animeDefausseCard(Card c, GameEngine engine, int index, int total)
    {
        // 1. Position de la pioche (Arrivée)
        Node piocheVisuelle = null;
        String idRecherche = (this == engine.board().listPlayers[0]) ? "PIOCHE_J1" : "PIOCHE_J2";
        for (Node n : engine.board().grid.getChildren()) {
            if (idRecherche.equals(n.getId())) {
                piocheVisuelle = n;
                break;
            }
        }
        if (piocheVisuelle == null) return;
        double[] posDeck = engine.board().getPos(piocheVisuelle);

        // 2. Création de la fausse carte
        ImageView fausseCarte = new ImageView(ImageCache.getImage("/images/cards/cards/" + c.getId() + "_Card.jpg"));
        fausseCarte.setFitWidth(165.3);
        fausseCarte.setPreserveRatio(true);
        fausseCarte.setManaged(false);

        // On retourne la carte visuellement dès le début si c'est le J1
        if (this == engine.board().listPlayers[0]) fausseCarte.setRotate(180);

        // Position de départ (Centre approximatif de la main)
        double screenWidth = engine.board().grid.getWidth();
        double screenHeight = engine.board().grid.getHeight();
        double startX = screenWidth / 2;
        double startY = (this == engine.board().listPlayers[0]) ? 100 : screenHeight - 100;

        fausseCarte.setLayoutX(startX - 50);
        fausseCarte.setLayoutY(startY - 70);

        engine.board().grid.getChildren().add(fausseCarte);
        fausseCarte.setViewOrder(-10.0);

        // 3. Calculs des trajectoires
        double spacing = 180;
        double centerOffsetX = (screenWidth / 2) - ((total - 1) * spacing / 2.0);
        double targetCenterX = centerOffsetX + (index * spacing);

        // 🌟 NOUVEAU CALCUL DU CENTRE Y 🌟
        double targetCenterY = (this == engine.board().listPlayers[0]) ? screenHeight * 0.25 : screenHeight * 0.75;

        // 4. LES ANIMATIONS
        PauseTransition delay = new PauseTransition(Duration.millis(index * 100)); // INTERVALE entre les pioches

        TranslateTransition vol1 = new TranslateTransition(Duration.millis(250), fausseCarte);
        vol1.setToX(targetCenterX - startX);
        vol1.setToY(targetCenterY - startY);

        PauseTransition pauseLecture = new PauseTransition(Duration.millis(400));

        ScaleTransition flipOut = new ScaleTransition(Duration.millis(150), fausseCarte);
        flipOut.setToX(0);
        flipOut.setOnFinished(new fr.cordonnier.tcg.controller.PlayerFinished3Controller(fausseCarte));
        ScaleTransition flipIn = new ScaleTransition(Duration.millis(150), fausseCarte);
        flipIn.setToX(1);

        TranslateTransition vol2 = new TranslateTransition(Duration.millis(300), fausseCarte);
        vol2.setToX(posDeck[0] - startX);
        vol2.setToY(posDeck[1] - startY);

        SequentialTransition sequence = new SequentialTransition(
                delay, vol1, pauseLecture, flipOut, flipIn, vol2
        );

        sequence.setOnFinished(e -> engine.board().grid.getChildren().remove(fausseCarte));
        sequence.play();
    }

    public void useCard(Card c, GameEngine engine, Character charac)
    {
        // SUMMONS
        if(c instanceof Summons){
            useSummons((Summons)c, engine);
        }
        // SUPPORT
        else if (c instanceof SupportCard){
            useSupportCard((SupportCard)c, engine);
        }
        // ÉQUIPEMENT
        else if (c instanceof EquipementCard){
            EquipementCard equipementCard = (EquipementCard)c;
            switch (equipementCard.getType()) {
                case ARTEFACT -> {
                    if (equipementCard.seFixe()) charac.arte = equipementCard;
                    c.onPlay(this, engine, null, charac);
                }
                case WEAPON -> {
                    if (equipementCard.seFixe()) charac.weapon = equipementCard;
                    c.onPlay(this, engine, null, charac);
                }
                case TALENT -> {
                    if (equipementCard.seFixe()) charac.talent = equipementCard;
                    c.onPlay(this, engine, null, charac);
                }
            }
            // Chez l'adversaire la carte reçue est une copie : on retire alors celle de même identifiant.
            if (!main.remove(c)) {
                main.stream().filter(x -> x.getId() == c.getId()).findFirst().ifPresent(main::remove);
            }
            engine.board().updateSumm(engine, this);
        }
        // EVENT
        else if (c instanceof EventCard){
            main.remove(c);
        }
        engine.board().updateMain(engine);
    }

    public void useSummons(Summons c, GameEngine engine)
    {
        this.sum.add(c);
        main.remove(c);
        engine.board().updateSumm(engine, this);
    }

    public void useSupportCard(SupportCard c, GameEngine engine)
    {
        this.sup.add(c);
        main.remove(c);
        engine.board().updateSupp(engine, this);
    }

    public void switchNextCarac(GameEngine engine)
    {
        int id = 0;
        for (Character c: getCharac()){
            if (c.front){
                break;
            }
            id++;
        }
        id++;
        if (id > 2) id = 0;
        switchFront(getCharac()[id], engine);
        System.out.println("Le perso " + getCharac()[id] + " est désormais en front");
    }

    public void switchFront(Character c, GameEngine engine)
    {
        Character ancienFront = getFront();
        ActionManager action = new ActionManager();

        if (ancienFront != null) {
            action.ajouterAction(fin -> {
                if (engine.gameState != 0) ancienFront.onEvent(new GameEvent.SwitchOut(ancienFront, this, engine, fin)); // ✅ +engine
                else fin.run();
            });
            action.ajouterAction(fin -> { ancienFront.front = false; fin.run(); });
        }

        action.ajouterAction(fin -> {
            c.front = true;
            if (engine.gameState != 0) c.onEvent(new GameEvent.SwitchIn(c, this, engine, fin)); // ✅ +engine
            else fin.run();
        });

        action.jouerProchaineAction(() -> engine.board().updateCharac(engine, () -> {}));
    }

    public void effectuerSwitch(GameEngine engine, Character charac, Runnable resetMenu)
    {
        if (resetMenu != null) resetMenu.run();

        if (this.conditions.getOrDefault(Condition.LEAVE_IT_TO_ME, false)) {
            this.conditions.put(Condition.LEAVE_IT_TO_ME, false);
        } else if (engine.gameState == 1){
            engine.endTurn();
        }
    }

    /**
     * Appelé quand ce joueur déclare la fin de son tour (clic sur le sablier).
     * Contient toute la logique qui était dans le setOnMouseClicked du sablier.
     */


    /**
     * Appelé quand ce joueur déclare la fin de son tour (clic sur le sablier).
     * Contient toute la logique qui était dans le setOnMouseClicked du sablier.
     */
    public void finTour(GameEngine engine, Runnable onFin)
    {
        List<Character> persos = Arrays.stream(getCharac()).filter(c -> c != null).toList();
        if (persos.isEmpty()) { onFin.run(); return; }
        int[] count = {0};
        for (Character c : persos) {
            c.onEvent(new GameEvent.EndTurn(this, engine, () -> {
                count[0]++;
                if (count[0] == persos.size()) onFin.run();
            }));
        }
    }

    public void finManche(GameEngine engine, Runnable onFinished)
    {
        ActionManager manager = new ActionManager();

        // 1. Les DOTs (Poison, Brûlure, etc.)
        for (Character c : getCharac()) {
            if (c != null) {
                // On copie la liste pour éviter les crashs si on supprime un effet
                List<Effect> effets = new ArrayList<>(c.listEffect);
                for (Effect e : effets) {
                    if (e.getTag() == EffectTag.DOT) {
                        manager.ajouterAction(fin -> {
                            if (e.getType() != EffectType.FROZEN) {
                                e.triggerEffect(); // Applique les dégâts
                                engine.board().updateCharac(engine, () -> {
                                }); // Met à jour les PV à l'écran

                                // On fait une pause de 500ms pour laisser le joueur voir les dégâts !
                                PauseTransition pause = new PauseTransition(Duration.millis(500));
                                pause.setOnFinished(ev -> fin.run()); // "Au suivant !"
                                pause.play();
                            } else {
                                c.listEffect.remove(e); // le gel prend fin avec la manche
                                fin.run();
                            }
                        });
                    }
                }
                // Nettoyer les effets expirés en silence
                manager.ajouterAction(fin -> {
                    // Les infusions durent un nombre de manches.
                c.listEffect.stream().filter(e -> e instanceof Infusion).forEach(Effect::triggerEffect);
                c.listEffect.removeIf(effect -> effect.getDuration() == 0);
                    fin.run();
                });
            }
        }

        // 2. Les Summons (Invocations)
        // On copie la liste pour pouvoir supprimer les invocations mortes sans faire planter la boucle
        List<Summons> summonsCopie = new ArrayList<>(getSum());
        for (Summons s : summonsCopie) {
            manager.ajouterAction(fin -> {
                s.onPlay(this, engine, null, null); // Lance le missile ou l'explosion

                // On simule le temps de vol du missile (ex: 800ms) avant de passer à l'invocation suivante
                PauseTransition pause = new PauseTransition(Duration.millis(1500));
                pause.setOnFinished(new fr.cordonnier.tcg.controller.PlayerFinished4Controller(engine, fin, this));
                pause.play();
            });
        }

        // On supprime les invocations dont la durée est à 0 et on met à jour le visuel
        manager.ajouterAction(fin -> {
            this.sum.removeIf(c -> c instanceof Summons && ((Summons)c).getDuration() == 0);
            engine.board().updateSumm(engine, this);
            fin.run();
        });

        // 3. Les Supports
        List<SupportCard> supportsCopie = new ArrayList<>(getSup());
        for (SupportCard supCard : supportsCopie) {
            final SupportCard carte = supCard; // ✅ capture correcte
            manager.ajouterAction(fin -> {
                carte.nouveauTour(this, engine, fin); // ✅ appelle nouveauTour avec fin comme actionFin
            });
        }

        manager.ajouterAction(fin -> {
            this.sup.removeIf(c -> c instanceof SupportCard && ((SupportCard)c).getDuration() == 0);
            engine.board().updateSupp(engine, this);
            fin.run();
        });

        // ✅ Ajouter onEndRound pour chaque personnage
        manager.ajouterAction(fin -> {
            int[] count = {0};
            List<Character> vivants = Arrays.stream(getCharac()).filter(c -> c != null).toList();
            if (vivants.isEmpty()) { fin.run(); return; }
            for (Character c : vivants) {
                c.onEvent(new GameEvent.EndRound(this, engine, () -> {
                    count[0]++;
                    if (count[0] == vivants.size()) fin.run();
                }));
            }
        });

        // 4. Recharge des réductions de coût pour la prochaine manche
        manager.ajouterAction(fin -> {
            List<Character> vivants = Arrays.stream(getCharac()).filter(c -> c != null).toList();
            if (vivants.isEmpty()) { fin.run(); return; }
            int[] count = {0};
            for (Character c : vivants) {
                c.onEvent(new GameEvent.ActionPhaseStart(this, engine, () -> {
                    count[0]++;
                    if (count[0] == vivants.size()) fin.run();
                }));
            }
        });
        manager.ajouterAction(fin -> {
            for (CostReduction cr : switchReductions) {
                cr.nouveauRound();
            }
            fin.run();
        });

        // 🌟 Lancement de la machine !
        manager.jouerProchaineAction(() -> {
            // Quand la file est totalement vide, on met à jour le personnage actif et on rend la main
            if (getFront() != null) {
                getFront().displaySkillCharac(this, engine);
            }
            if (onFinished != null) onFinished.run();
        });
    }

    public boolean teamIsAlive()
    {
        int persoVivant = 0;

        for (Character c : deck.getCarac()) {
            if (c != null) { // <--- LA PROTECTION EST ICI
                // On vérifie si le personnage est mort
                if (c.pv > 0) {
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
    public void convertirDiceVoulu(List<Dice> dices, GameEngine engine)
    {
        for (Dice d: dices){
            d.changerFace(getFront().element);
        }
    }

    public void hideSkills(GameEngine engine)
    {
        if (skillState == 0) return;
        else if (skillsBox != null) {
            Timeline transition = new Timeline(new KeyFrame(Duration.millis(50),
                    new KeyValue(skillsBox.opacityProperty(), 0.0),
                    new KeyValue(skillsBox.translateXProperty(), 200)
            ));
            transition.setOnFinished(new fr.cordonnier.tcg.controller.PlayerFinished5Controller(engine, this));
            transition.play();
        }
    }

    //----------------------------------------------
    //                  CHECK
    // ----------------------------------------------

    public boolean checkEffect(EffectType effect)
    {
        for(Effect e: getFront().listEffect){
            if(e.getType() == effect) return true;
        }
        return false;
    }

    //----------------------------------------------
    //             GETTER / SETTER
    //----------------------------------------------

    public void removeSupportCard(SupportCard c) {
        sup.remove(c); // ✅ modifie directement la vraie liste
    }

    public Character getNextCharacter()
    {
        for (int i = 0; i < getCharac().length; i++) {
            if (getCharac()[i].front) {
                // On cherche le prochain personnage vivant
                for (int j = 1; j < getCharac().length; j++) {
                    Character next = getCharac()[(i + j) % getCharac().length];
                    if (next.pv > 0) return next; // ✅ uniquement vivant
                }
            }
        }
        return getFront();
    }

    public SupportCard getSupportCard(int id)
    {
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

    public Character getFront()
    {
        for (Character c:getCharac()) if (c.front) return c;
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
    public List<Summons> getSum()
    {
        List<Summons> res = new ArrayList<Summons>();
        for (Card c: sum) res.add((Summons)c);
        return res;
    }
    public List<SupportCard> getSup()
    {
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

    public List<Card> getPioche() {
        return pioche;
    }

    public Character getCharacterById(CharacterList id)
    {
        for (Character c: getCharac()){
            if (c.id == id) return c;
        }
        return null;
    }

    public Card getCardMainById(int id)
    {
        for (Card c: getMain()) if (c.getId() == id) return c;
        return null;
    }

    public Card getCardSummById(int id)
    {
        for (Card c: getSum()) if (c.getId() == id) return c;
        return null;
    }

    public Card getCardSuppById(int id)
    {
        for (Card c: getSup()) if (c.getId() == id) return c;
        return null;
    }

    public boolean checkCost(List<Dice> cost)
    {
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

    public void desacCard()
    {
        for (Card c: main){
            c.activation = false;
        }
    }

    public void consommerCost(List<Dice> cost)
    {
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

    @Override
    public String toString()
    {
        return "Player{" +
                "name='" + name + " - skillState=" + skillState +
                '}';
    }
}