package fr.cordonnier.tcg.models;

import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import fr.cordonnier.tcg.utils.ImageCache;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.cards.Summons;
import javafx.animation.*;
import javafx.geometry.Bounds;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import fr.cordonnier.tcg.App;
import javafx.util.Duration;

import java.sql.DatabaseMetaData;
import java.util.*;

//@JsonIgnoreProperties(ignoreUnknown = true)
public class Character {

    private CharacterList id;
    private String name;
    private Element element;
    private String arme;
    private int maxHp;
    private CharacterData data;
    @JsonIgnore
    public StackPane affichageInGame;

    public Character(){}

    // Dans Character.java
    public Character(Character other) {
        this.id = other.id;
        this.name = other.name;
        this.element = other.element;
        this.arme = other.arme;
        this.maxHp = other.maxHp;
        this.data = new CharacterData(other.getData());
    }

    public Node affichageCard(){
        String path = "/images/cards/characters/" + this.getId() + "_character_card.png";

        Image img = ImageCache.getImage(path);
        ImageView iv = new ImageView(img);
        iv.setFitWidth(100);
        iv.setPreserveRatio(true);
        iv.setCursor(Cursor.HAND);

        return iv;
    }

    public StackPane affichageCardJeu(Player p, Plateau plt, App app, Runnable actionSuivante){
        if (getData().getCurrentHp() <= 0){
            return new StackPane(affichageCard());
        }
        data.affichageElementApplied();
        String path = "/images/cards/characters/" + this.getId() + "_character_card.png";

        // 1. L'image de fond
        Image img = ImageCache.getImage(path);
        ImageView iv = new ImageView(img);
        iv.setFitWidth(133);
        iv.setPreserveRatio(true);

        // Les badges de pv et d'indications de stuff
        VBox hpBox = data.getDisplayBadge();

        // Les stack d'Ult
        VBox stackUlt = data.getDisplayStackUlt();
        StackPane.setAlignment(stackUlt, Pos.TOP_RIGHT);
        StackPane.setMargin(stackUlt, new Insets(15, -26, 0, 0));

        StackPane cardLayout = new StackPane();

        // On force le StackPane à ne pas être plus grand que l'ImageView
        cardLayout.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        // On définit les ELEMENTS appliqué
        getData().hBEleAppl.setAlignment(Pos.TOP_CENTER);
        StackPane.setAlignment(getData().hBEleAppl, Pos.TOP_CENTER);
        StackPane.setMargin(getData().hBEleAppl, new Insets(-35, 0, 0, 0));

        cardLayout.getChildren().addAll(iv, hpBox, stackUlt, getData().hBEleAppl, getData().affichageEffect());

        // On définit l'effet FROZEN
        if (isFrozen()){
            VBox fr = new VBox();
            fr.setAlignment(Pos.CENTER);
            fr.setStyle("-fx-background-color: rgba(226,252,251,0.5); -fx-border-radius: 5%;");
            cardLayout.getChildren().add(fr);
        }

        // Alignement des PV
        StackPane.setAlignment(hpBox, Pos.TOP_LEFT);
        StackPane.setMargin(hpBox, new Insets(-10, 0, 0, -20));

        // --- RENDRE LA CARTE CLIQUABLE ---
        cardLayout.setOnMouseClicked(event -> {
            // On update les cartes si elles sont cliqués
            if (plt.cardClicked && app.gameState == 1){
                plt.cardClicked = false;
                plt.updateMain(app);
            }
            if (p.getFront() == null) {
                if (app.gameState == 0){
                    System.out.println(p);
                    this.data.setInFront(true);
                    System.out.println("Carte cliquée : " + this.getName() + " (ID: " + this.getId() + ")");
                    if (plt.getOtherPlayer(p).getFront() != null) {
                        ActionManager actionManager = new ActionManager();
                        actionManager.ajouterAction(fin -> {
                            PauseTransition pauseDemarrage = new PauseTransition(Duration.seconds(Announcer.getAnnouncer(Announcer.START_ROUND, app, null)));
                            pauseDemarrage.setOnFinished(e -> {
                                fin.run();
                            });
                            pauseDemarrage.play();
                        });
                        actionManager.jouerProchaineAction(() -> {
                            app.rollPhase(() -> {
                            });
                        });
                    };
                    plt.updateCharac(app, () -> {});
                    displaySkillCharac(p, plt, app);
                }else if (app.gameState == 2 || app.gameState == 1){
                    System.out.println(p);
                    this.data.setInFront(true);
                    System.out.println("Carte cliquée : " + this.getName() + " (ID: " + this.getId() + ")");
                    plt.updateCharac(app, () -> {});
                    displaySkillCharac(p, plt, app);
                    actionSuivante.run();
                }
            }
            if (p.isPlaying()) {    //------------------Quand JOUE------------------------------
                if(app.gameState == 1) {

                    // CAS 1 : LE JOUEUR EST EN TRAIN D'ÉQUIPER UNE CARTE
                    if (p.carteSelected != null) {
                        if (p.carteSelected instanceof EquipementCard) {
                            switch (((EquipementCard) p.carteSelected).getType()){
                                case TALENT -> { if (this.getData().talent != null) return; }
                                case WEAPON -> { if (this.getData().weapon != null) return; }
                                case ARTEFACT -> { if (this.getData().arte != null) return; }
                            }
                        }
                        return; // 🌟 On arrête ici, on ne veut SURTOUT PAS ouvrir le menu de switch
                    }

                    // CAS 2 : LE PERSONNAGE ACTIF EST MORT (Remplacement forcé)
                    if (!p.getFront().isAlive()) {
                        p.getFront().setFront(false);
                        setFront(true);
                        plt.updateCharac(app, () -> {});
                        displaySkillCharac(p, plt, app);
                        return; // 🌟 On s'arrête ici
                    }

                    // CAS 3 : CHANGEMENT DE PERSONNAGE VOLONTAIRE (Le Switch)
                    if (!p.getFront().equals(this)) {

                        // Sécurité : On ignore le clic si l'indicateur doré est par-dessus
                        boolean aIndicateur = cardLayout.getChildren().stream()
                                .anyMatch(n -> "INDIC_EQUIPEMENT".equals(n.getId()));
                        if (aIndicateur) return;

                        plt.resetActionVariables(app);

                        // On vérifie si CETTE carte a déjà le menu d'ouvert
                        boolean aDejaLeMenu = cardLayout.getChildren().stream()
                                .anyMatch(n -> "MENU_SWITCH".equals(n.getId()));

                        if (!aDejaLeMenu) {
                            // On ferme les autres menus de switch
                            for (Character c : p.getCharac()) {
                                if (c != this && c.affichageInGame != null) {
                                    c.affichageInGame.getChildren().removeIf(n -> "MENU_SWITCH".equals(n.getId()));
                                }
                            }

                            // On ouvre CE menu
                            p.boutonSwitchActive = true;
                            plt.updateMainP(app, p);
                            displaySwitchMenu(cardLayout, p, plt, app);

                        } else {
                            // On ferme CE menu si on reclique dessus
                            cardLayout.getChildren().removeIf(n -> "MENU_SWITCH".equals(n.getId()));
                            p.boutonSwitchActive = false;
                        }
                    }
                }
            }
        });

        cardLayout.setCursor(Cursor.HAND);
        if (p.getFront() == null) cardLayout.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(255, 255, 205, 1), 10, 0.8, 0, 0);");
        affichageInGame = cardLayout;
        return affichageInGame;
    }

    private void displaySwitchMenu(StackPane layout, Player p, Plateau plt, App app){
        ImageView btnReload = new ImageView(new Image("/images/reload.png"));

        btnReload.setFitWidth(35);
        btnReload.setPreserveRatio(true);
        btnReload.setCursor(Cursor.HAND);


        VBox menu = new VBox(btnReload);
        menu.setId("MENU_SWITCH");
        menu.setAlignment(Pos.CENTER);
        menu.setStyle("-fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 5;");

        // 1. BOUTON RELOAD : Fait juste disparaître les boutons
        btnReload.setOnMouseClicked(e -> {

            // WORKOUT
            if (p.getSupportCard(4001) != null) { //Collective of Plenty
                if (this.getData().getEffect(EffectType.WORKOUT) != null && this.getData().getEffect(EffectType.WORKOUT).status != 2)
                    this.getData().getEffect(EffectType.WORKOUT).setValue(this.getData().getEffect(EffectType.WORKOUT).getValue() + 2);
                else this.getData().listEffect.add(new Effect(EffectType.WORKOUT, 2, -1, EffectTag.BUFF));

                // TRIGGER
                switch (this.getData().getEffect(EffectType.WORKOUT).status){
                    case 0 -> {
                        if (this.getData().getEffect(EffectType.WORKOUT).getValue() >= 3){
                            CharacterData.heal(this, 1);
                            this.getData().getEffect(EffectType.WORKOUT).status = 1;
                        }
                    }
                    case 1 -> {
                        if (this.getData().getEffect(EffectType.WORKOUT).getValue() >= 5){
                            this.getData().getEffect(EffectType.WORKOUT).status = 2;
                            this.getData().getEffect(EffectType.WORKOUT).setValue(5);
                        }
                    }
                }
            }

            // Flower_Feather
            if (p.getSupportCard(4002) != null && getData().getEffect(EffectType.Flower_Feather) != null) {
                if (getData().getEffect(EffectType.Flower_Feather).getValue() == 1)
                    getData().listEffect.removeIf(effect -> effect.getValue() == 1 && effect.getType() ==  EffectType.Flower_Feather);
                else getData().getEffect(EffectType.Flower_Feather).setValue(getData().getEffect(EffectType.Flower_Feather).getValue() - 1);
                p.getPool().getPool().add(new Dice(this.getElement()));
                plt.updatePool(p, app);
            }

            p.boutonSwitchActive = false;
            p.switchFront(this, plt, app);

            displaySkillCharac(p, plt, app);
            displaySkillCharac(p, plt, app);
            layout.getChildren().remove(menu);
            e.consume();
        });

        layout.getChildren().add(menu);
    }

    public void displaySkillCharac(Player p, Plateau plt, App app){
        if (p == plt.listPlayers[0]) plt.viderCase(3, 0);
        else plt.viderCase(3, 3);

        if (p.getFront() == null) return;

        switch (p.skillState){
            case 0 -> {
                return;
            }
            case 1 -> {
                // CIBLE AUTOMATIQUE : Le personnage actif de l'adversaire
                Player adversaire = plt.getOtherPlayer(p);

                // 1. BOUTON ATTAQUE NORMALE
                VBox atkPane = getAtkDisplay(app);
                atkPane.setCursor(Cursor.HAND);
                atkPane.setOnMouseClicked(event -> {
                    if (p.playing && adversaire.getFront() != null) {
                        plt.resetActionVariables(app); // Nettoie l'interface

                        // On demande à payer les dés
                        app.displayDiceSelector(p, this.getData().getCostAtk(), true, () -> {
                            // 🌟 CORRECTION 1 (SYSTÉMIQUE) : On résout la cible ICI, juste avant de tirer !
                            Player targetPlayer = plt.getOtherPlayer(p);
                            Character targetCharacter = targetPlayer.getFront();
                            if (targetCharacter != null) {
                                // ⚔️ L'attaque part toute seule sur la cible !
                                this.lancerAttaque(targetCharacter, p, plt, app);
                            } else {
                                System.err.println("Error: No active character to attack.");
                            }
                        });
                    }
                });

                // 2. BOUTON COMPÉTENCE (SKILL)
                VBox skillPane = getSkillDisplay(app);
                skillPane.setCursor(Cursor.HAND);
                skillPane.setOnMouseClicked(event -> {
                    if (p.playing && adversaire.getFront() != null) {
                        plt.resetActionVariables(app);

                        app.displayDiceSelector(p, this.getData().getCostSkill(), true, () -> {
                            // 🌟 CORRECTION ICI AUSSI : Cible résolue au dernier moment !
                            Player targetPlayer = plt.getOtherPlayer(p);
                            Character targetCharacter = targetPlayer.getFront();
                            if (targetCharacter != null) {
                                this.lancerCompetence(targetCharacter, p, plt, app);
                            }
                        });
                    }
                });

                // 3. BOUTON DÉCHAÎNEMENT ÉLÉMENTAIRE (ULTIME)
                VBox ultPane = getUltDisplay(app);
                ultPane.setCursor(Cursor.HAND);
                ultPane.setOnMouseClicked(event -> {
                    if (p.playing && adversaire.getFront() != null) {
                        plt.resetActionVariables(app);

                        // On vérifie d'abord l'énergie
                        int energyRequise = 0;
                        for (Cost c : this.getData().getCostUlt()) {
                            if (c.getElement() == Element.ENERGY) energyRequise = c.getQte();
                        }

                        if (this.getData().getStackUlt() >= energyRequise) {
                            app.displayDiceSelector(p, this.getData().getCostUlt(), true, () -> {
                                // 🌟 CORRECTION ICI AUSSI : Cible résolue au dernier moment !
                                Player targetPlayer = plt.getOtherPlayer(p);
                                Character targetCharacter = targetPlayer.getFront();
                                if (targetCharacter != null) {
                                    this.lancerUltimate(targetCharacter, p, plt, app);
                                }
                            });
                        } else {
                            System.out.println("Pas assez d'énergie pour l'ultime !");
                        }
                    }
                });

                // Assemblage et affichage
                HBox skillsBox = new HBox(5);
                skillsBox.getChildren().addAll(atkPane, skillPane, ultPane);
                skillsBox.setAlignment(Pos.BOTTOM_CENTER);
                skillsBox.setId("skills_" + p.getName());

                if (p.skillsBox != null) {
                    plt.grid.getChildren().remove(p.skillsBox);
                }

                if (p == plt.listPlayers[0]) {
                    plt.viderCase(3, 0);
                    skillsBox.setRotate(180);
                    plt.grid.add(skillsBox, 3, 0);
                } else {
                    plt.viderCase(3, 3);
                    plt.grid.add(skillsBox, 3, 3);
                }
                p.skillsBox = skillsBox;
            }
            case 2 -> {
                VBox switchPan = new VBox(5);

                ImageView switchIcon = new ImageView(ImageCache.getImage("/images/switch_charac.png"));
                getCostDisplay(new ArrayList<>());
            }
        }
    }

    public void disableDisplaySkillCharac(Player p, Plateau plt, App app){
        if(p == plt.listPlayers[0]) plt.viderCase(3, 0);
        else plt.viderCase(3, 3);
    }

    public void applyEffect(Effect e){
        getData().listEffect.add(e);
    }

    //----------------------------------------------
    //                   SKILLS
    //----------------------------------------------

    public void lancerAttaque(Character c, Player p, Plateau plt, App app){
        int dmg = 1;
        dmg += calculDmgBuff(getData().getAtkDgtType(), p, plt, app);
        c.getData().apply(getData().getAtkDgtType());

        app.atk = false;
        plt.grid.applyCss();
        plt.grid.layout();
        this.atkAnimation(dmg, c, p, plt, app);
    }

    public void lancerCompetence(Character c, Player p, Plateau plt, App app){
        int dmg = 3;
        dmg += calculDmgBuff(getData().getSkillDgtType(), p, plt, app);
        c.getData().apply(getData().getSkillDgtType());
        this.getData().setStackUlt(this.getData().getStackUlt() + 1);

        app.skill = false;
        plt.grid.applyCss();
        plt.grid.layout();
        this.skillAnimation(dmg, c, p, plt, app);
    }

    public void lancerUltimate(Character c, Player p, Plateau plt, App app){
        int dmg = 6;
        dmg += calculDmgBuff(getData().getUltDgtType(), p, plt, app);
        c.getData().apply(getData().getUltDgtType());
        app.ult = false;
        plt.grid.applyCss();
        plt.grid.layout();
        this.ultAnimation(dmg, c, p, plt, app);
    }

    //----------------------------------------------
    //                  Reaction
    //----------------------------------------------

    public int calculerReaction(Player attaquant, Plateau plt, App app){
        // 🌟 On définit clairement qui est qui !
        Player defenseur = plt.getOtherPlayer(attaquant);

        // Melt
        if (data.elementApplied.contains(Element.CRYO) && data.elementApplied.contains(Element.PYRO)){
            data.retirerElement(Element.CRYO);
            data.retirerElement(Element.PYRO);
            return 2;
        }
        // Vaporize
        if (data.elementApplied.contains(Element.HYDRO) && data.elementApplied.contains(Element.PYRO)){
            data.retirerElement(Element.HYDRO);
            data.retirerElement(Element.PYRO);
            return 2;
        }
        // Overload
        if (data.elementApplied.contains(Element.PYRO) && data.elementApplied.contains(Element.ELECTRO)){
            data.retirerElement(Element.ELECTRO);
            data.retirerElement(Element.PYRO);
            // 🌟 C'est le DÉFENSEUR qui est forcé de changer de personnage
            if(this == defenseur.getFront()) defenseur.switchNextCarac(plt, app);
            return 2;
        }
        // SuperConduct
        if (data.elementApplied.contains(Element.CRYO) && data.elementApplied.contains(Element.ELECTRO)){
            // 🌟 Dégâts perforants sur le banc du DÉFENSEUR
            for(Character c: defenseur.getCharac()) {
                if (c != this && c.isAlive()) {
                    c.setCurrentHp(c.getCurrentHp() - 1);
                }
            }
            data.retirerElement(Element.ELECTRO);
            data.retirerElement(Element.CRYO);
            return 1;
        }
        // Electro-Charged
        if (data.elementApplied.contains(Element.HYDRO) && data.elementApplied.contains(Element.ELECTRO)){
            // 🌟 Dégâts perforants sur le banc du DÉFENSEUR
            for(Character c: defenseur.getCharac()) {
                if (c != this && c.isAlive()) {
                    c.setCurrentHp(c.getCurrentHp() - 1);
                }
            }
            data.retirerElement(Element.ELECTRO);
            data.retirerElement(Element.HYDRO);
            return 1;
        }
        // Frozen
        if (data.elementApplied.contains(Element.CRYO) && data.elementApplied.contains(Element.HYDRO)){
            getData().listEffect.add(new Effect(EffectType.FROZEN, 0, 1, EffectTag.DOT));
            data.retirerElement(Element.CRYO);
            data.retirerElement(Element.HYDRO);
            return 1;
        }
        // Swirl
        boolean conditionAnemo = data.elementApplied.contains(Element.ELECTRO) || data.elementApplied.contains(Element.PYRO) || data.elementApplied.contains(Element.HYDRO) || data.elementApplied.contains(Element.CRYO);
        if (conditionAnemo && data.elementApplied.contains(Element.ANEMO)){
            Element ele;
            if(data.elementApplied.contains(Element.ELECTRO)) ele = Element.ELECTRO;
            else if(data.elementApplied.contains(Element.PYRO)) ele = Element.PYRO;
            else if(data.elementApplied.contains(Element.HYDRO)) ele = Element.HYDRO;
            else ele = Element.CRYO;

            // 🌟 Applique l'élément et 1 dégât au banc du DÉFENSEUR
            for(Character c: defenseur.getCharac()) {
                if(c != this && c.isAlive()) {
                    c.getData().elementApplied.add(ele);
                    c.setCurrentHp(c.getCurrentHp() - 1);
                }
            }
            data.retirerElement(ele);
            data.retirerElement(Element.ANEMO);
            return 0;
        }
        // Crystallize
        boolean conditionGeo = data.elementApplied.contains(Element.ELECTRO) || data.elementApplied.contains(Element.PYRO) || data.elementApplied.contains(Element.HYDRO) || data.elementApplied.contains(Element.CRYO);
        if (conditionGeo && data.elementApplied.contains(Element.GEO)){
            Element ele;
            if(data.elementApplied.contains(Element.ELECTRO)) ele = Element.ELECTRO;
            else if(data.elementApplied.contains(Element.PYRO)) ele = Element.PYRO;
            else if(data.elementApplied.contains(Element.HYDRO)) ele = Element.HYDRO;
            else ele = Element.CRYO;

            // 🌟 C'est l'ATTAQUANT qui gagne le bouclier
            if (attaquant.getFront() != null) {
                attaquant.getFront().addShieldCrystallize(attaquant);
            }

            data.retirerElement(ele);
            data.retirerElement(Element.GEO);
            return 1;
        }
        // Burning
        if (data.elementApplied.contains(Element.PYRO) && data.elementApplied.contains(Element.DENDRO)){
            // 🌟 C'est l'ATTAQUANT qui reçoit l'invocation
            if (attaquant.getSum().size() < 4){
                attaquant.useCard(new Summons(app.getCardByID(5001), 1, 1, DgtType.PYRO), plt, app, null);
            }
            data.retirerElement(Element.PYRO);
            data.retirerElement(Element.DENDRO);
            return 1;
        }
        // Bloom
        if (data.elementApplied.contains(Element.HYDRO) && data.elementApplied.contains(Element.DENDRO)){
            // 🌟 C'est l'ATTAQUANT qui reçoit le buff et l'invocation
            if (!attaquant.checkEffect(EffectType.DENDRO_CORE_BUFF)) {
                for (Character c : attaquant.getCharac()) {
                    if (c != null && c.getData() != null) {
                        c.getData().listEffect.add(new Effect(EffectType.DENDRO_CORE_BUFF, 2, 1, EffectTag.BUFF));
                    }
                }
                if (attaquant.getSum().size() < 4) {
                    attaquant.useCard(new Summons(app.getCardByID(5000), 1, 2, DgtType.DENDRO), plt, app, null);
                }
            }
            data.retirerElement(Element.HYDRO);
            data.retirerElement(Element.DENDRO);
            return 1;
        }
        // Quicken
        if (data.elementApplied.contains(Element.ELECTRO) && data.elementApplied.contains(Element.DENDRO)){
            // 🌟 C'est l'ATTAQUANT qui gagne le buff
            if (!attaquant.checkEffect(EffectType.Catalyzing_Field_Buff)) {
                for (Character c : attaquant.getCharac()) {
                    if (c != null && c.getData() != null) {
                        c.getData().listEffect.add(new Effect(EffectType.Catalyzing_Field_Buff, 1, 2, EffectTag.BUFF));
                    }
                }
            }
            data.retirerElement(Element.ELECTRO);
            data.retirerElement(Element.DENDRO);
            return 1;
        }
        return 0;
    }

    public void addShieldCrystallize(Player p){
        int nbShield = 0;
        for (Effect e: getData().listEffect) if(e.getType() == EffectType.SHIELD_Crystallize) nbShield += 1;
        if (nbShield < 2) getData().listEffect.add(new Effect(EffectType.SHIELD_Crystallize, 1, -1, EffectTag.SHIELD));
    }

    //----------------------------------------------
    //                  DEGATS
    //----------------------------------------------

    public int calculDmgBuff(DgtType dgtType, Player attaquant, Plateau plt, App app){
        int dmgBuff = 0;

        boolean dendroCoreDeclenche = false;
        boolean quickenDeclenche = false;

        // 1. LECTURE (Sécurisée)
        for (Effect e: getData().listEffect){
            // DendroCore
            if(e.getType() == EffectType.DENDRO_CORE_BUFF && EnumSet.of(DgtType.ELECTRO, DgtType.PYRO).contains(dgtType)){
                dmgBuff += 2;
                dendroCoreDeclenche = true;
            }
            // Quicken
            if (e.getType() == EffectType.Catalyzing_Field_Buff && EnumSet.of(DgtType.ELECTRO, DgtType.DENDRO).contains(dgtType)){
                dmgBuff += 1;
                quickenDeclenche = true;
            }
            // Workout
            if (e.getType() == EffectType.WORKOUT && e.getValue() == 1){
                e.setValue(2);
                this.getData().getEffect(EffectType.WORKOUT).status = 2;
                dmgBuff += 1;
            }
        }

        // 2. NETTOYAGE : C'est sur l'ATTAQUANT qu'on enlève les buffs, pas sur le défenseur !
        if (dendroCoreDeclenche) {
            for (Character c: attaquant.getCharac()) {
                if (c != null && c.getData() != null) {
                    c.getData().listEffect.removeIf(effect -> effect.getType() == EffectType.DENDRO_CORE_BUFF);
                }
            }
        }

        if (quickenDeclenche) {
            for (Character c: attaquant.getCharac()){
                if (c != null && c.getData() != null) {
                    for (Effect ef: c.getData().listEffect) {
                        if (ef.getType() == EffectType.Catalyzing_Field_Buff) ef.triggerEffect();
                    }
                    c.getData().listEffect.removeIf(effect -> effect.getDuration() <= 0);
                }
            }
        }

        return dmgBuff;
    }

    public int calculDmgReceived(int dmg, DgtType type, Player p,Plateau plt, App app){
        int res = dmg;
        // si les dgt percent retourner directement les dgt reçu, AUCUNE REDUCTION
        if (type == DgtType.PIERCING) return dmg;

        // Réduction SHIELD_CRYSTALLIZE
        int shieldValue = 0;
        for(Effect e: getData().listEffect) if (e.getType() == EffectType.SHIELD_Crystallize) shieldValue += e.getValue();

        if (dmg >= shieldValue){
            res -= shieldValue;
            // On supprime les shields
            getData().listEffect.removeIf(e -> e.getType() == EffectType.SHIELD_Crystallize);
        }else {
            int dgtAReduire = dmg;
            Iterator<Effect> iterateur = getData().listEffect.iterator();
            while (iterateur.hasNext()) {
                Effect e = iterateur.next();
                if (e.getType() == EffectType.SHIELD_Crystallize && dgtAReduire > 0) {
                    if (e.getValue() <= dgtAReduire) dgtAReduire -= e.getValue();
                    else {
                        e.setShield_Crystallize(shieldValue - dgtAReduire);
                        dgtAReduire = 0;
                    }
                    iterateur.remove(); // Supprime proprement sans décaler la lecture
                }
            }
            res = 0;
        }

        // Augmentation DENDRO_CORE
        if (isFrozen() && EnumSet.of(DgtType.PHYSICAL, DgtType.PYRO).contains(type)){
            res += 2;
            getData().listEffect.removeIf(e -> e.getType() == EffectType.FROZEN);
        }

        res += calculerReaction(p, plt, app);
        return res;
    }

    //----------------------------------------------
    //                  ANIMATION
    //----------------------------------------------

    public void atkAnimation(int dmg, Character c,Player p, Plateau plt, App app){
        final double[] posStart = this.getPos();
        final double[] posEnd = c.getPos();
        double dX = posEnd[0] - getPos()[0];
        double dY = posEnd[1] - getPos()[1];

        this.affichageInGame.setViewOrder(-1);
        this.affichageInGame.getParent().setViewOrder(-1);
        PauseTransition pause = new PauseTransition(Duration.millis(500));
        // 1er Partie
        ScaleTransition scale1 = new ScaleTransition(Duration.millis(500), affichageInGame);
        TranslateTransition translate1 = new TranslateTransition(Duration.millis(500), affichageInGame);
        RotateTransition rotate1 = new RotateTransition(Duration.millis(300), affichageInGame);
        ParallelTransition parallel1 = new ParallelTransition(scale1, rotate1, translate1, pause);
        // 2e Partie
        ScaleTransition scale2 = new ScaleTransition(Duration.millis(200), affichageInGame);
        TranslateTransition translate2 = new TranslateTransition(Duration.millis(200), affichageInGame);
        ParallelTransition parallel2 = new ParallelTransition(scale2, translate2);
        // 3e Partie
        RotateTransition rotate3 = new RotateTransition(Duration.millis(100), affichageInGame);
        TranslateTransition translate3 = new TranslateTransition(Duration.millis(100), affichageInGame);
        ParallelTransition parallel3 = new ParallelTransition(translate3, rotate3);

        scale1.setToX(1.5);
        scale1.setToY(1.5);

        if (plt.isPlayer1(p)){
            translate1.setToY(dY/4);
            translate1.setToX(dX/4);
            rotate1.setByAngle(Math.toDegrees(Math.atan2(dY, dX)) - 90);
        }else {
            translate1.setToY(-dY/4);
            translate1.setToX(-dX/4);
            rotate1.setByAngle(Math.toDegrees(Math.atan2(dY, dX)) + 90);
        }

        scale2.setToY(1);
        scale2.setToX(1);
        if (plt.isPlayer1(p)){
            translate2.setToY(-dY*(5/4));
            translate2.setToX(-dX*(5/4));
        }else {
            translate2.setToY(dY*(5/4));
            translate2.setToX(dX*(5/4));
        }

        translate3.setToX(0);
        translate3.setToY(-15);
        rotate3.setByAngle(0);

        parallel1.setOnFinished(actionEvent -> {
            parallel2.play();
        });
        parallel2.setOnFinished(actionEvent -> {
            parallel3.play();
            app.particleSystem.eteincel(c.getPos()[0], c.getPos()[1], DgtType.getColor(data.getSkillDgtType()), 100, 10);
            c.setCurrentHp(c.getCurrentHp() - c.calculDmgReceived(dmg, getData().getAtkDgtType(), p, plt, app)); // Change le DgtType selon atk/skill/ult
            declencherEffetsApresAction(p, plt);
            plt.updateCharacPlayer(plt.getOtherPlayer(p), app, () -> {});
            c.subirAttaqueAnimation(app, () -> {
                plt.finTour(app);
            });
        });
        parallel3.setOnFinished(actionEvent -> {
        });
        parallel1.play();
    }

    public void skillAnimation(int dmg, Character c,Player p, Plateau plt, App app){
        final double[] posStart = this.getPos();
        final double[] posEnd = c.getPos();
        double dX = posEnd[0] - getPos()[0];
        double dY = posEnd[1] - getPos()[1];

        this.affichageInGame.setViewOrder(-1);
        this.affichageInGame.getParent().setViewOrder(-1);
        PauseTransition pause = new PauseTransition(Duration.millis(500));
        // 1er Partie
        ScaleTransition scale1 = new ScaleTransition(Duration.millis(500), affichageInGame);
        TranslateTransition translate1 = new TranslateTransition(Duration.millis(500), affichageInGame);
        RotateTransition rotate1 = new RotateTransition(Duration.millis(300), affichageInGame);
        ParallelTransition parallel1 = new ParallelTransition(scale1, rotate1, translate1, pause);
        // 2e Partie
        ScaleTransition scale2 = new ScaleTransition(Duration.millis(200), affichageInGame);
        TranslateTransition translate2 = new TranslateTransition(Duration.millis(200), affichageInGame);
        ParallelTransition parallel2 = new ParallelTransition(scale2, translate2);
        // 3e Partie
        RotateTransition rotate3 = new RotateTransition(Duration.millis(100), affichageInGame);
        TranslateTransition translate3 = new TranslateTransition(Duration.millis(100), affichageInGame);
        ParallelTransition parallel3 = new ParallelTransition(translate3, rotate3);

        scale1.setToX(1.5);
        scale1.setToY(1.5);

        if (plt.isPlayer1(p)){
            translate1.setToY(dY/4);
            translate1.setToX(dX/4);
            rotate1.setByAngle(Math.toDegrees(Math.atan2(dY, dX)) - 90);
        }else {
            translate1.setToY(-dY/4);
            translate1.setToX(-dX/4);
            rotate1.setByAngle(Math.toDegrees(Math.atan2(dY, dX)) + 90);
        }

        scale2.setToY(1);
        scale2.setToX(1);
        if (plt.isPlayer1(p)){
            translate2.setToY(-dY*(5/4));
            translate2.setToX(-dX*(5/4));
        }else {
            translate2.setToY(dY*(5/4));
            translate2.setToX(dX*(5/4));
        }

        translate3.setToX(0);
        translate3.setToY(-15);
        rotate3.setByAngle(0);

        parallel1.setOnFinished(actionEvent -> parallel2.play());
        parallel2.setOnFinished(actionEvent -> {
            parallel3.play();
            app.particleSystem.eteincel(c.getPos()[0], c.getPos()[1], DgtType.getColor(data.getSkillDgtType()), 100, 10);
        });

        parallel3.setOnFinished(event -> {
            // 2. Et ON PASSE LE TOUR seulement maintenant !
            c.setCurrentHp(c.getCurrentHp() - c.calculDmgReceived(dmg, getData().getSkillDgtType(), p, plt, app));

            declencherEffetsApresAction(p, plt);

            plt.updateCharac(app, () -> {});
            plt.finTour(app);
        });
        parallel1.play();
    }

    public void ultAnimation(int dmg, Character c,Player p, Plateau plt, App app){
        final double[] posStart = this.getPos();
        final double[] posEnd = c.getPos();
        double dX = posEnd[0] - getPos()[0];
        double dY = posEnd[1] - getPos()[1];

        this.affichageInGame.setViewOrder(-1);
        this.affichageInGame.getParent().setViewOrder(-1);
        PauseTransition pause = new PauseTransition(Duration.millis(500));
        // 1er Partie
        ScaleTransition scale1 = new ScaleTransition(Duration.millis(500), affichageInGame);
        TranslateTransition translate1 = new TranslateTransition(Duration.millis(500), affichageInGame);
        RotateTransition rotate1 = new RotateTransition(Duration.millis(300), affichageInGame);
        ParallelTransition parallel1 = new ParallelTransition(scale1, rotate1, translate1, pause);
        // 2e Partie
        ScaleTransition scale2 = new ScaleTransition(Duration.millis(200), affichageInGame);
        TranslateTransition translate2 = new TranslateTransition(Duration.millis(200), affichageInGame);
        ParallelTransition parallel2 = new ParallelTransition(scale2, translate2);
        // 3e Partie
        RotateTransition rotate3 = new RotateTransition(Duration.millis(100), affichageInGame);
        TranslateTransition translate3 = new TranslateTransition(Duration.millis(100), affichageInGame);
        ParallelTransition parallel3 = new ParallelTransition(translate3, rotate3);

        scale1.setToX(1.5);
        scale1.setToY(1.5);

        if (plt.isPlayer1(p)){
            translate1.setToY(dY/4);
            translate1.setToX(dX/4);
            rotate1.setByAngle(Math.toDegrees(Math.atan2(dY, dX)) - 90);
        }else {
            translate1.setToY(-dY/4);
            translate1.setToX(-dX/4);
            rotate1.setByAngle(Math.toDegrees(Math.atan2(dY, dX)) + 90);
        }

        scale2.setToY(1);
        scale2.setToX(1);
        if (plt.isPlayer1(p)){
            translate2.setToY(-dY*(5/4));
            translate2.setToX(-dX*(5/4));
        }else {
            translate2.setToY(dY*(5/4));
            translate2.setToX(dX*(5/4));
        }

        translate3.setToX(0);
        translate3.setToY(-15);
        rotate3.setByAngle(0);

        parallel1.setOnFinished(actionEvent -> parallel2.play());
        parallel2.setOnFinished(actionEvent -> {
            parallel3.play();
            app.particleSystem.eteincel(c.getPos()[0], c.getPos()[1], DgtType.getColor(data.getUltDgtType()), 100, 10);
        });

        parallel3.setOnFinished(event -> {
            // 2. Et ON PASSE LE TOUR seulement maintenant !
            c.setCurrentHp(c.getCurrentHp() - c.calculDmgReceived(dmg, getData().getUltDgtType(), p, plt, app));

            declencherEffetsApresAction(p, plt);

            plt.updateCharac(app, () -> {});
            plt.finTour(app);
        });
        parallel1.play();
    }

    public void subirAttaqueAnimation(App app, Runnable actionDeFin) {
        if (this.affichageInGame != null) {

            final double distanceRecul = 40;
            final double elevationMax = 1.2;

            // 🌟 CRÉATION DE LA TIMELINE (La ligne du temps de l'animation)
            Timeline hitAnimation = new Timeline(

                    // 🎬 IMAGE CLÉ 1 (T = 0 ms) : Départ normal
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(this.affichageInGame.translateYProperty(), 0),
                            new KeyValue(this.affichageInGame.scaleXProperty(), 1.0),
                            new KeyValue(this.affichageInGame.scaleYProperty(), 1.0)
                    ),

                    // 🎬 IMAGE CLÉ 2 (T = 100 ms) : Fin du recul
                    // À ce moment précis, la carte a reculé de 80px, mais sa taille est toujours à 1.0
                    new KeyFrame(Duration.millis(50),
                            new KeyValue(this.affichageInGame.translateYProperty(), distanceRecul, Interpolator.EASE_OUT),
                            new KeyValue(this.affichageInGame.scaleXProperty(), 1.0),
                            new KeyValue(this.affichageInGame.scaleYProperty(), 1.0)
                    ),

                    // 🎬 IMAGE CLÉ 3 (T = 200 ms) : La surélévation ("Pop" vers l'avant)
                    // De 100ms à 200ms, la carte reste au fond (Y=80) mais s'agrandit à 1.2
                    new KeyFrame(Duration.millis(100),
                            new KeyValue(this.affichageInGame.translateYProperty(), distanceRecul),
                            new KeyValue(this.affichageInGame.scaleXProperty(), elevationMax, Interpolator.EASE_OUT),
                            new KeyValue(this.affichageInGame.scaleYProperty(), elevationMax, Interpolator.EASE_OUT)
                    ),

                    // 🎬 IMAGE CLÉ 4 (T = 450 ms) : Atterrissage et retour à la case départ
                    // De 200ms à 450ms, la carte glisse vers l'avant tout en reprenant sa taille normale
                    new KeyFrame(Duration.millis(225),
                            new KeyValue(this.affichageInGame.translateYProperty(), 0, Interpolator.EASE_BOTH),
                            new KeyValue(this.affichageInGame.scaleXProperty(), 1.0, Interpolator.EASE_BOTH),
                            new KeyValue(this.affichageInGame.scaleYProperty(), 1.0, Interpolator.EASE_BOTH)
                    )
            );

            // Que faire à la fin du film ?
            hitAnimation.setOnFinished(event -> {
                if (actionDeFin != null) {
                    actionDeFin.run();
                }
            });

            // Moteur... Action !
            hitAnimation.play();

        } else {
            if (actionDeFin != null) actionDeFin.run();
        }
    }

    //----------------------------------------------
    //                   EFFECT
    //----------------------------------------------

    public void declencherEffetsApresAction(Player p, Plateau plt) {
        // WORKOUT (Collective of Plenty)
        if (p.getSupportCard(4001) != null) {
            Effect workout = this.getData().getEffect(EffectType.WORKOUT);

            if (workout != null && workout.status != 2) {
                workout.setValue(workout.getValue() + 3); // Ou +2 selon l'action
            } else if (workout == null) {
                workout = new Effect(EffectType.WORKOUT, 3, -1, EffectTag.BUFF);
                this.getData().listEffect.add(workout);
            }

            // TRIGGER DU SOIN
            switch (workout.status) {
                case 0 -> {
                    if (workout.getValue() >= 3) {
                        CharacterData.heal(this, 1);
                        workout.status = 1;
                    }
                }
                case 1 -> {
                    if (workout.getValue() >= 5) {
                        workout.setValue(5);
                    }
                }
            }
        }
    }

    //----------------------------------------------
    //             GETTER / SETTER
    //----------------------------------------------

    @JsonIgnore
    public VBox getAtkDisplay(App app){
        String atkBorderColor = app.atk ? "#ffe235" : "#c88c56";
        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/characters/atk/" + this.getId() + "_atk_1.png"));
        iv.setFitWidth(70);
        iv.setPreserveRatio(true);
        StackPane atkPane = new StackPane(iv);
        atkPane.setStyle(
                "-fx-border-color: " + atkBorderColor + ";" +
                        "-fx-border-radius: 50%;" +
                        "-fx-border-width: 5px;"
        );
        atkPane.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        HBox cost = getCostDisplay(data.getCostAtk());
        VBox res = new VBox(1, atkPane, cost);
        res.setAlignment(Pos.BOTTOM_CENTER);
        return res;
    }
    @JsonIgnore
    public VBox getSkillDisplay(App app){
        String BorderColor = app.skill ? "#ffe235" : "#c88c56";
        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/characters/skill/" + this.getId() + "_skill_1.png"));
        iv.setFitWidth(70);
        iv.setPreserveRatio(true);
        StackPane skillPane = new StackPane(iv);
        skillPane.setStyle(
                "-fx-border-color: " + BorderColor + ";" +
                        "-fx-border-radius: 50%;" +
                        "-fx-border-width: 5px;"
        );
        skillPane.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        HBox cost = getCostDisplay(data.getCostSkill());
        VBox res = new VBox(1, skillPane, cost);
        res.setAlignment(Pos.BOTTOM_CENTER);
        return res;
    }
    @JsonIgnore
    public VBox getUltDisplay(App app){
        String BorderColor = app.ult ? "#ffe235" : "#c88c56";
        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/characters/ult/" + this.getId() + "_ult_1.png"));
        iv.setFitWidth(70);
        iv.setPreserveRatio(true);
        StackPane atkPane = new StackPane(iv);
        atkPane.setStyle(
                "-fx-border-color: " + BorderColor + ";" +
                        "-fx-border-radius: 50%;" +
                        "-fx-border-width: 5px;"
        );
        atkPane.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        HBox cost = getCostDisplay(data.getCostUlt());
        VBox res = new VBox(1, atkPane, cost);
        res.setAlignment(Pos.BOTTOM_CENTER);
        return res;
    }
    @JsonIgnore
    public HBox getCostDisplay(List<Cost> cost){
        HBox res = new HBox(1);
        for(Cost c: cost){
            res.getChildren().add(c.getCostDisplay());
        }
        res.setAlignment(Pos.CENTER);
        return res;
    }
    @JsonIgnore
    public double[] getPos(){
        Bounds positionGlobale = affichageInGame.localToScene(affichageInGame.getBoundsInLocal());

        double x = positionGlobale.getMinX();
        double y = positionGlobale.getMinY();

        double centreX = positionGlobale.getMinX() + (positionGlobale.getWidth() / 2);
        double centreY = positionGlobale.getMinY() + (positionGlobale.getHeight() / 2);
        double[] res = {centreX, centreY};

        return res;
    }
    public CharacterList getId(){
        return id;
    }
    public String getName(){
        return name;
    }
    public Element getElement(){
        return element;
    }
    public String getArme(){
        return arme;
    }
    public int getMaxHp(){
        return maxHp;
    }
    public int getCurrentHp(){
        return data.getCurrentHp();
    }
    public void setCurrentHp(int hp){
        data.setCurrentHp(hp);
    }
    public boolean isAlive(){
        return getCurrentHp() > 0;
    }
    public void setId(CharacterList idN){
        id = idN;
    }
    public void setName(String nameN){
        name = nameN;
    }
    public CharacterData getData(){
        return data;
    }
    public void setElement(String i){
        element = Element.getElement(i);
    }
    public void setArme(String arme){
        this.arme = arme;
    }
    public void setMaxHp(int n){
        maxHp = n;
    }
    public boolean getFront(){
        return data.getFront();
    }
    public void setFront(boolean b){
        data.setInFront(b);
    }
    public boolean isFrozen() {
        for (Effect e: getData().listEffect) if (e.getType() == EffectType.FROZEN) return true;
        return false;
    }
    public List<Dice> getAtkCost(){
        List<Dice> res = new ArrayList<>();
        for (Cost c: getData().getCostAtk()){
            for (int i=0; i<c.getQte(); i++) {
                res.add(new Dice(c.getElement()));
            }
        }
        return res;
    }
    public List<Dice> getSkillCost(){
        List<Dice> res = new ArrayList<>();
        for (Cost c: getData().getCostSkill()){
            for (int i=0; i<c.getQte(); i++) {
                res.add(new Dice(c.getElement()));
            }
        }
        return res;
    }
    public List<Dice> getUltCost(){
        List<Dice> res = new ArrayList<>();
        for (Cost c: getData().getCostUlt()){
            if (c.getElement() != Element.ENERGY) {
                for (int i = 0; i < c.getQte(); i++) {
                    res.add(new Dice(c.getElement()));
                }
            }
        }
        return res;
    }
    //----------------------------------------------
    //                  toString
    //----------------------------------------------
    @Override
    public String toString(){
        String res = "\nid : " + id + " Personnage : " + name + "\nElément " + element + " avec " + maxHp + " PV maximum - Arme : " + arme + "\n";
        return (res + data.toString());
    }
}
