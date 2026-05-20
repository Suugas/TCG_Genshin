package fr.cordonnier.tcg.models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterData;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.plateau.Plateau;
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

    public void piocherCard(int x, Jeu jeu, Runnable finAction){
        int cartesAPiocher = Math.min(x, pioche.size()); // Sécurité si le deck est presque vide
        if (cartesAPiocher == 0) return;

        Runnable actionApresPioche = ()->{
            finAction.run();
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

            // 🌟 On lance l'animation en lui donnant son "numéro" dans la file
            animePiocheCard(c, jeu, y, cartesAPiocher, validerNbCartesPioche);
        }
    }

    public void animePiocheCard(Card c, Jeu jeu, int index, int cartesAPiocher, Runnable finAction){
        // 1. Position de la pioche (Départ)
        Node piocheVisuelle = null;
        String idRecherche = (this == jeu.plt.listPlayers[0]) ? "PIOCHE_J1" : "PIOCHE_J2";
        for (Node n : jeu.plt.grid.getChildren()) {
            if (idRecherche.equals(n.getId())) {
                piocheVisuelle = n;
                break;
            }
        }
        if (piocheVisuelle == null) return;
        double[] posStart = jeu.plt.getPos(piocheVisuelle);

        // 2. Création de la fausse carte (Dos visible)
        ImageView fausseCarte = new ImageView(ImageCache.getImage("/images/cards/verso_card.png"));
        fausseCarte.setFitWidth(133);
        fausseCarte.setPreserveRatio(true);
        fausseCarte.setManaged(false); // Ignore la grille
        fausseCarte.setLayoutX(posStart[0] - 50);
        fausseCarte.setLayoutY(posStart[1] - 70);

        jeu.plt.grid.getChildren().add(fausseCarte);
        fausseCarte.setViewOrder(-10.0); // Toujours au-dessus

        // 3. Calculs des trajectoires
        double screenWidth = jeu.plt.grid.getWidth();
        double screenHeight = jeu.plt.grid.getHeight();

        // --- Le Centre du Joueur ---
        double spacing = 150; // Espace entre les cartes
        double startOffsetX = (screenWidth / 2) - ((cartesAPiocher - 1) * spacing / 2.0);
        double targetCenterX = startOffsetX + (index * spacing);

        // 🌟 NOUVEAU CALCUL DU CENTRE Y 🌟
        // Joueur 1 = 25% de l'écran (haut) / Joueur 2 = 75% de l'écran (bas)
        double targetCenterY = (this == jeu.plt.listPlayers[0]) ? screenHeight * 0.5 - 180 : screenHeight * 0.5 + 180;

        // --- La Main (Arrivée) ---
        double endX = screenWidth / 2;
        double endY = (this == jeu.plt.listPlayers[0]) ? 100 : screenHeight - 100;

        // 4. LES ANIMATIONS
        PauseTransition delay = new PauseTransition(Duration.millis(index * 100)); // INTERVALE entre les pioches

        TranslateTransition vol1 = new TranslateTransition(Duration.millis(300), fausseCarte);
        vol1.setToX(targetCenterX - posStart[0]);
        vol1.setToY(targetCenterY - posStart[1]);

        ScaleTransition flipOut = new ScaleTransition(Duration.millis(150), fausseCarte);
        flipOut.setToX(0);
        flipOut.setOnFinished(e -> {
            fausseCarte.setImage(ImageCache.getImage("/images/cards/cards/" + c.getId() + "_Card.jpg"));

            // Si c'est le Joueur 1, on s'assure que la carte est tournée pour lui faire face
            if (this == jeu.plt.listPlayers[0]) fausseCarte.setRotate(180);
        });

        ScaleTransition flipIn = new ScaleTransition(Duration.millis(150), fausseCarte);
        flipIn.setToX(1);

        PauseTransition pauseLecture = new PauseTransition(Duration.millis(800));

        TranslateTransition vol2 = new TranslateTransition(Duration.millis(300), fausseCarte);
        vol2.setToX(endX - posStart[0]);
        vol2.setToY(endY - posStart[1]);

        SequentialTransition sequence = new SequentialTransition(
                delay, vol1, flipOut, flipIn, pauseLecture, vol2
        );

        sequence.setOnFinished(e -> {
            jeu.plt.grid.getChildren().remove(fausseCarte);
            if (index == cartesAPiocher - 1) {
                jeu.plt.updateMainP(jeu, this);
            }
            finAction.run();
        });

        sequence.play();
    }

    public void defausser(List<Card> cards, Jeu jeu){
        for(int i = 0; i < cards.size(); i++){
            Card c = cards.get(i);
            if (main.contains(c)) main.remove(c);
            pioche.add(c); // On la remet sous le deck

            animeDefausseCard(c, jeu, i, cards.size());
        }
        // On met à jour la main IMMÉDIATEMENT pour que les cartes disparaissent de l'UI
        // pendant que leurs "fantômes" s'envolent vers le deck
        jeu.plt.updateMainP(jeu, this);
    }

    public void animeDefausseCard(Card c, Jeu jeu, int index, int total){
        // 1. Position de la pioche (Arrivée)
        Node piocheVisuelle = null;
        String idRecherche = (this == jeu.plt.listPlayers[0]) ? "PIOCHE_J1" : "PIOCHE_J2";
        for (Node n : jeu.plt.grid.getChildren()) {
            if (idRecherche.equals(n.getId())) {
                piocheVisuelle = n;
                break;
            }
        }
        if (piocheVisuelle == null) return;
        double[] posDeck = jeu.plt.getPos(piocheVisuelle);

        // 2. Création de la fausse carte
        ImageView fausseCarte = new ImageView(ImageCache.getImage("/images/cards/cards/" + c.getId() + "_Card.jpg"));
        fausseCarte.setFitWidth(165.3);
        fausseCarte.setPreserveRatio(true);
        fausseCarte.setManaged(false);

        // On retourne la carte visuellement dès le début si c'est le J1
        if (this == jeu.plt.listPlayers[0]) fausseCarte.setRotate(180);

        // Position de départ (Centre approximatif de la main)
        double screenWidth = jeu.plt.grid.getWidth();
        double screenHeight = jeu.plt.grid.getHeight();
        double startX = screenWidth / 2;
        double startY = (this == jeu.plt.listPlayers[0]) ? 100 : screenHeight - 100;

        fausseCarte.setLayoutX(startX - 50);
        fausseCarte.setLayoutY(startY - 70);

        jeu.plt.grid.getChildren().add(fausseCarte);
        fausseCarte.setViewOrder(-10.0);

        // 3. Calculs des trajectoires
        double spacing = 180;
        double centerOffsetX = (screenWidth / 2) - ((total - 1) * spacing / 2.0);
        double targetCenterX = centerOffsetX + (index * spacing);

        // 🌟 NOUVEAU CALCUL DU CENTRE Y 🌟
        double targetCenterY = (this == jeu.plt.listPlayers[0]) ? screenHeight * 0.25 : screenHeight * 0.75;

        // 4. LES ANIMATIONS
        javafx.animation.PauseTransition delay = new javafx.animation.PauseTransition(Duration.millis(index * 100)); // INTERVALE entre les pioches

        TranslateTransition vol1 = new TranslateTransition(Duration.millis(250), fausseCarte);
        vol1.setToX(targetCenterX - startX);
        vol1.setToY(targetCenterY - startY);

        javafx.animation.PauseTransition pauseLecture = new javafx.animation.PauseTransition(Duration.millis(400));

        javafx.animation.ScaleTransition flipOut = new javafx.animation.ScaleTransition(Duration.millis(150), fausseCarte);
        flipOut.setToX(0);
        flipOut.setOnFinished(e -> {
            fausseCarte.setImage(ImageCache.getImage("/images/cards/verso_card.png"));
        });
        javafx.animation.ScaleTransition flipIn = new javafx.animation.ScaleTransition(Duration.millis(150), fausseCarte);
        flipIn.setToX(1);

        TranslateTransition vol2 = new TranslateTransition(Duration.millis(300), fausseCarte);
        vol2.setToX(posDeck[0] - startX);
        vol2.setToY(posDeck[1] - startY);

        javafx.animation.SequentialTransition sequence = new javafx.animation.SequentialTransition(
                delay, vol1, pauseLecture, flipOut, flipIn, vol2
        );

        sequence.setOnFinished(e -> jeu.plt.grid.getChildren().remove(fausseCarte));
        sequence.play();
    }

    public void useCard(Card c, Jeu jeu, Character charac){
        // SUMMONS
        if(c instanceof Summons){
            useSummons((Summons)c, jeu);
        }
        // SUPPORT
        else if (c instanceof SupportCard){
            useSupportCard((SupportCard)c, jeu);
        }
        // ÉQUIPEMENT
        else if (c instanceof EquipementCard){
            EquipementCard equipementCard = (EquipementCard)c;
            switch (equipementCard.getType()) {
                case ARTEFACT -> {
                    charac.getData().arte = (EquipementCard) c;
                    c.activation(this, jeu, null, charac);
                }
                case WEAPON -> {
                    charac.getData().weapon = (EquipementCard) c;
                    c.activation(this, jeu, null, charac);
                }
                case TALENT -> {
                    charac.getData().talent = (EquipementCard) c;
                    c.activation(this, jeu, null, charac);
                }
            }
            main.remove(c);
            jeu.plt.updateSumm(jeu, this);
        }
        // EVENT
        else if (c instanceof EventCard){
            main.remove(c);
        }
        jeu.plt.updateMain(jeu);
    }

    public void useSummons(Summons c, Jeu jeu){
        this.sum.add(c);
        main.remove(c);
        jeu.plt.updateSumm(jeu, this);
    }

    public void useSupportCard(SupportCard c, Jeu jeu){
        this.sup.add(c);
        main.remove(c);
        jeu.plt.updateSupp(jeu, this);
    }

    public void switchNextCarac(Jeu jeu){
        int id = 0;
        for (Character c: getCharac()){
            if (c.getFront()){
                break;
            }
            id++;
        }
        id++;
        if (id > 2) id = 0;
        switchFront(getCharac()[id], jeu);
        System.out.println("Le perso " + getCharac()[id] + " est désormais en front");
    }

    public void switchFront(Character c, Jeu jeu) {
        Character ancienFront = getFront();
        if (ancienFront != null) {
            ancienFront.setFront(false);

            // ✅ Passif Mona — Illusory Torrent (Once per Round)
            if (ancienFront.getId() == CharacterList.MONA
                    && !conditions.getOrDefault(Condition.MONA_PASSIVE_USED, false)) {
                conditions.put(Condition.LEAVE_IT_TO_ME, true);
                conditions.put(Condition.MONA_PASSIVE_USED, true);
            }
        }

        c.setFront(true);

        // ✅ Passif Ayaka — Kamisato Art: Senho
        if (c.getId() == CharacterList.KAMISATO_AYAKA) {
            if (c.getData().getEffect(EffectType.Kamisato_Art_Senho) == null) {
                c.getData().listEffect.add(
                        new Effect(EffectType.Kamisato_Art_Senho, 1, 1, 0, EffectTag.BUFF)
                );
            }
        }

        jeu.plt.updateCharac(jeu, () -> {});
    }

    public void effectuerSwitch(Jeu jeu, Character charac, Runnable resetMenu) {
        // WORKOUT
        if (this.getSupportCard(4001) != null) {
            if (charac.getData().getEffect(EffectType.WORKOUT) != null && charac.getData().getEffect(EffectType.WORKOUT).status != 2)
                charac.getData().getEffect(EffectType.WORKOUT).setValue(charac.getData().getEffect(EffectType.WORKOUT).getValue() + 2);
            else charac.getData().listEffect.add(new Effect(EffectType.WORKOUT, 2, -1, 0, EffectTag.BUFF));

            switch (charac.getData().getEffect(EffectType.WORKOUT).status){
                case 0 -> {
                    if (charac.getData().getEffect(EffectType.WORKOUT).getValue() >= 3){
                        CharacterData.heal(charac, 1);
                        charac.getData().getEffect(EffectType.WORKOUT).status = 1;
                    }
                }
                case 1 -> {
                    if (charac.getData().getEffect(EffectType.WORKOUT).getValue() >= 5){
                        charac.getData().getEffect(EffectType.WORKOUT).status = 2;
                        charac.getData().getEffect(EffectType.WORKOUT).setValue(5);
                    }
                }
            }
        }

        // Flower_Feather
        if (this.getSupportCard(4002) != null && charac.getData().getEffect(EffectType.Flower_Feather) != null) {
            if (charac.getData().getEffect(EffectType.Flower_Feather).getValue() == 1)
                charac.getData().listEffect.removeIf(effect -> effect.getValue() == 1 && effect.getType() == EffectType.Flower_Feather);
            else charac.getData().getEffect(EffectType.Flower_Feather).setValue(charac.getData().getEffect(EffectType.Flower_Feather).getValue() - 1);
            this.getPool().getPool().add(new Dice(charac.getElement()));
            jeu.plt.updatePool(this, jeu);
        }

        if (resetMenu != null) resetMenu.run();

        if (this.conditions.getOrDefault(Condition.LEAVE_IT_TO_ME, false)) {
            this.conditions.put(Condition.LEAVE_IT_TO_ME, false);
        } else if (jeu.gameState == 1){
            jeu.plt.finTour(jeu);
        }
    }

    /**
     * Appelé quand ce joueur déclare la fin de son tour (clic sur le sablier).
     * Contient toute la logique qui était dans le setOnMouseClicked du sablier.
     */
    public void endRound(Jeu jeu, Plateau plt) {
        if (jeu.gameState != 1 || jeu.entre2Tour) return;
        jeu.entre2Tour = true;

        plt.resetActionVariables(jeu, this);
        plt.resetPlayer(jeu);

        ActionManager manager = new ActionManager();

        if (plt.isPlayer1(this)) {
            // --- C'est le joueur 1 qui passe ---
            manager.ajouterAction(fin -> {
                PauseTransition pause = new PauseTransition(
                        Duration.seconds(Announcer.getAnnouncer(Announcer.ENDING_ROUND, jeu, this))
                );
                pause.setOnFinished(e -> fin.run());
                pause.play();
            });
            manager.jouerProchaineAction(() -> {
                plt.sablier.getChildren().stream()
                        .filter(n -> "action".equals(n.getId()))
                        .findFirst()
                        .ifPresent(fleche -> ((ImageView) fleche).setRotate(180));
                plt.finTour(jeu);
                if (jeu.nextPlayer == null) {
                    jeu.nextPlayer = plt.listPlayers[0];
                } else {
                    jeu.gameState = 2;
                    jeu.lancerPhaseFin();
                }
            });
        } else {
            // --- C'est le joueur 2 qui passe ---
            manager.ajouterAction(fin -> {
                PauseTransition pause = new PauseTransition(
                        Duration.seconds(Announcer.getAnnouncer(Announcer.ENDING_ROUND, jeu, this))
                );
                pause.setOnFinished(e -> fin.run());
                pause.play();
            });
            manager.jouerProchaineAction(() -> {
                plt.finTour(jeu);
                if (jeu.nextPlayer == null) {
                    jeu.nextPlayer = plt.listPlayers[1];
                } else {
                    jeu.gameState = 2;
                    jeu.lancerPhaseFin();
                }
            });
        }
    }

    public void finTour(Jeu jeu){
        for (Character c: getCharac()){
            if (c != null && c.getData() != null) {
                for (Effect e: c.getData().listEffect) if (e.getTag() == EffectTag.DOT) e.triggerEffect();
                c.getData().listEffect.removeIf(effect -> effect.getDuration() == 0);
            }
        }
    }

    public void finManche(Jeu jeu, Runnable onFinished){
        ActionManager manager = new ActionManager();

        // 1. Les DOTs (Poison, Brûlure, etc.)
        for (Character c : getCharac()) {
            if (c != null && c.getData() != null) {
                // On copie la liste pour éviter les crashs si on supprime un effet
                List<Effect> effets = new ArrayList<>(c.getData().listEffect);
                for (Effect e : effets) {
                    if (e.getTag() == EffectTag.DOT) {
                        manager.ajouterAction(fin -> {
                            if (e.getType() != EffectType.FROZEN) {
                                e.triggerEffect(); // Applique les dégâts
                                jeu.plt.updateCharac(jeu, () -> {
                                }); // Met à jour les PV à l'écran

                                // On fait une pause de 500ms pour laisser le joueur voir les dégâts !
                                javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(Duration.millis(500));
                                pause.setOnFinished(ev -> fin.run()); // "Au suivant !"
                                pause.play();
                            }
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
                s.activation(this, jeu, null, null); // Lance le missile ou l'explosion

                // On simule le temps de vol du missile (ex: 800ms) avant de passer à l'invocation suivante
                javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(Duration.millis(1500));
                pause.setOnFinished(ev -> {
                    if (!jeu.plt.getOtherPlayer(this).getFront().isAlive()){
                        jeu.displayCharacterSelector(jeu.plt.getOtherPlayer(this), fin);
                    }else fin.run();
                });
                pause.play();
            });
        }

        // On supprime les invocations dont la durée est à 0 et on met à jour le visuel
        manager.ajouterAction(fin -> {
            this.sum.removeIf(c -> c instanceof Summons && ((Summons)c).getDuration() == 0);
            jeu.plt.updateSumm(jeu, this);
            fin.run();
        });

        // 3. Les Supports
        List<SupportCard> supportsCopie = new ArrayList<>(getSup());
        for (SupportCard supCard : supportsCopie) {
            if (supCard.getId() == 4007) continue; // Liben géré séparément
            final SupportCard carte = supCard; // ✅ capture correcte
            manager.ajouterAction(fin -> {
                carte.nouveauTour(this, jeu, fin); // ✅ appelle nouveauTour avec fin comme actionFin
            });
        }

        manager.ajouterAction(fin -> {
            this.sup.removeIf(c -> c instanceof SupportCard && ((SupportCard)c).getDuration() == 0);
            jeu.plt.updateSupp(jeu, this);
            fin.run();
        });

        // 4. Recharge des réductions de coût pour la prochaine manche
        manager.ajouterAction(fin -> {
            for (Character c : getCharac()) {
                if (c != null && c.getData() != null) {
                    for (CostReduction cr : c.getData().costReductions) {
                        cr.nouveauRound();
                    }
                    if (c.getData().arte != null && c.getData().arte.getId() == 2006) {
                        guaranteedDices.add(new Dice(Element.CRYO));
                        guaranteedDices.add(new Dice(Element.CRYO));
                    }
                    if (c.getData().arte != null && c.getData().arte.getId() == 2007) {
                        guaranteedDices.add(new Dice(Element.HYDRO));
                        guaranteedDices.add(new Dice(Element.HYDRO));
                    }
                    // ✅ Sacrificial Sword — recharge le dé pour la prochaine manche
                    Effect sacrificial = c.getData().getEffect(EffectType.Sacrificial_Sword);
                    if (sacrificial != null) sacrificial.status = 0;
                }
            }
            for (CostReduction cr : switchReductions) {
                cr.nouveauRound();
            }
            fin.run();
        });

        // 🌟 Lancement de la machine !
        manager.jouerProchaineAction(() -> {
            // Quand la file est totalement vide, on met à jour le personnage actif et on rend la main
            if (getFront() != null) {
                getFront().displaySkillCharac(this, jeu);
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
    public void convertirDiceVoulu(List<Dice> dices, Jeu jeu){
        for (Dice d: dices){
            d.changerFace(getFront().getElement());
        }
    }

    public void hideSkills(Jeu jeu){
            if (skillState == 0) return;
            else if (skillsBox != null) {
                Timeline transition = new Timeline(new KeyFrame(Duration.millis(50),
                        new KeyValue(skillsBox.opacityProperty(), 0.0),
                        new KeyValue(skillsBox.translateXProperty(), 200)
                ));
                transition.setOnFinished(ev -> {
                    getFront().disableDisplaySkillCharac(this, jeu);
                });
                transition.play();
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

    public void removeSupportCard(SupportCard c) {
        sup.remove(c); // ✅ modifie directement la vraie liste
    }

    public Character getNextCharacter() {
        for (int i = 0; i < getCharac().length; i++) {
            if (getCharac()[i].getFront()) {
                // On cherche le prochain personnage vivant
                for (int j = 1; j < getCharac().length; j++) {
                    Character next = getCharac()[(i + j) % getCharac().length];
                    if (next.isAlive()) return next; // ✅ uniquement vivant
                }
            }
        }
        return getFront();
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

    public List<Card> getPioche() {
        return pioche;
    }

    public Character getCharacterById(CharacterList id){
        for (Character c: getCharac()){
            if (c.getId() == id) return c;
        }
        return null;
    }

    public Card getCardMainById(int id){
        for (Card c: getMain()) if (c.getId() == id) return c;
        return null;
    }

    public Card getCardSummById(int id){
        for (Card c: getSum()) if (c.getId() == id) return c;
        return null;
    }

    public Card getCardSuppById(int id){
        for (Card c: getSup()) if (c.getId() == id) return c;
        return null;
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

    @Override
    public String toString() {
        return "Player{" +
                "name='" + name + " - skillState=" + skillState +
                '}';
    }
}
