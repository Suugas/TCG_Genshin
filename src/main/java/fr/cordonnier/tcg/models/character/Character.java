package fr.cordonnier.tcg.models.character;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.character.characters.*;
import fr.cordonnier.tcg.models.character.characters.ganyu.Ganyu;
import fr.cordonnier.tcg.models.character.characters.kamisato_ayaka.KamisatoAyaka;
import fr.cordonnier.tcg.models.character.characters.mona.Mona;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.jeu.JeuCoop;
import fr.cordonnier.tcg.models.jeu.JeuLocal;
import fr.cordonnier.tcg.models.plateau.PlateauCoop;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.animation.*;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.*;

public abstract class Character {
    public CharacterList id;
    public String name;
    public int pv;
    public int pvMax;
    public List<Skill> skills;
    public List<CostReduction> costReductions = new ArrayList<>();
    public Element element;
    public String arme;
    public EquipementCard weapon, arte, talent;
    public Set<Element> elementApplied = new HashSet<>();
    public List<Effect> listEffect = new ArrayList<>();
    public boolean front;
    public StackPane affichageInGame;
    public int stackUlt;

    public Character() {}

    public Character(CharacterList id, String name, int pv, int pvMax, List<Skill> skills, Element element, String arme)
    {
        this.id = id;
        this.name = name;
        this.pv = pv;
        this.pvMax = pvMax;
        this.skills = skills;
        this.element = element;
        this.arme = arme;
        this.stackUlt = 0;
    }

    // Dans Character.java
    public Character(Character other)
    {
        this.id = other.id;
        this.name = other.name;
        this.pv = other.pv;
        this.pvMax = other.pvMax;
        this.skills = other.skills;
        this.element = other.element;
        this.arme = other.arme;
    }

    // Dans Character.java
    public static Character cloner(Character original)
    {
        if (original == null) return null;
        Character clone = getCharacter(original.id);

        // Assure-toi que les skills sont bien recopiés
        clone.skills = original.skills;
        clone.name = original.name;
        clone.pv = original.pv;
        clone.pvMax = original.pvMax;
        clone.skills.addAll(original.skills);
        clone.arme = original.arme;
        clone.element = original.element;
        return clone;
    }

    public Node affichageCard()
    {
        String path = "/images/cards/characters/" + this.id.toString().toLowerCase() + "_character_card.png";

        Image img = ImageCache.getImage(path);
        ImageView iv = new ImageView(img);
        iv.setFitWidth(100);
        iv.setPreserveRatio(true);
        iv.setCursor(Cursor.HAND);

        return iv;
    }

    public StackPane affichageCardJeu(Player p, Jeu jeu, Runnable actionSuivante)
    {
        if (this.pv <= 0){
            return new StackPane(affichageCard());
        }
        String path = "/images/cards/characters/" + this.id.toString() + "_character_card.png";

        // 1. L'image de fond
        Image img = ImageCache.getImage(path);
        ImageView iv = new ImageView(img);
        iv.setFitWidth(133);
        iv.setPreserveRatio(true);

        // Les badges de pv et d'indications de stuff
        VBox hpBox = getDisplayBadge();

        // Les stack d'Ult
        VBox stackUlt = getDisplayStackUlt();
        StackPane.setAlignment(stackUlt, Pos.TOP_RIGHT);
        StackPane.setMargin(stackUlt, new Insets(15, -26, 0, 0));

        StackPane cardLayout = new StackPane();

        // On force le StackPane à ne pas être plus grand que l'ImageView
        cardLayout.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        // On définit les ELEMENTS appliqué
        HBox hBEleAppl = this.affichageElementApplied();
        hBEleAppl.setAlignment(Pos.TOP_CENTER);
        StackPane.setAlignment(hBEleAppl, Pos.TOP_CENTER);
        StackPane.setMargin(hBEleAppl, new Insets(-35, 0, 0, 0));

        cardLayout.getChildren().addAll(iv, hpBox, stackUlt, hBEleAppl, affichageEffect());

        // On définit l'effet FROZEN
        if (isEffectApplied(EffectType.FROZEN)){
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
            if (jeu.plt.cardClicked && jeu.gameState == 1){
                jeu.plt.cardClicked = false;
                jeu.plt.updateMain(jeu);
            }
            if (p.getFront() == null && jeu.plt != null && (!jeu.plt.isPlayer1(p) || jeu instanceof JeuLocal)) {
                if (jeu.gameState == 0)
                {
                    System.out.println(p);

                    // ✅ 1. On définit le front IMMÉDIATEMENT (sans ActionManager pour le T0)
                    this.front = true;

                    // ✅ 2. On prévient l'adversaire
                    if (jeu instanceof JeuCoop) jeu.sendToNet("switch." + this.id.name());
                    System.out.println("Choix initial : " + this.name);

                    // ✅ 3. On met à jour l'image
                    jeu.plt.updateCharac(jeu, () -> {});
                    displaySkillCharac(p, jeu);

                    // ✅ 4. On demande à l'arbitre si on peut commencer
                    if (jeu instanceof JeuCoop) {
                        ((JeuCoop)jeu).checkBothPlayersReady();
                    } else if (jeu instanceof JeuLocal) {
                        // Ancien code conservé au cas où tu joues hors ligne
                        if (jeu.plt.getOtherPlayer(p).getFront() != null) {
                            ActionManager actionManager = new ActionManager();
                            actionManager.ajouterAction(fin -> {
                                PauseTransition pauseDemarrage = new PauseTransition(Duration.seconds(Announcer.getAnnouncer(Announcer.START_ROUND, jeu, jeu.plt.getPlayingPlayer())));
                                pauseDemarrage.setOnFinished(e -> fin.run());
                                pauseDemarrage.play();
                            });
                            actionManager.jouerProchaineAction(() -> jeu.rollPhase(() -> {}));
                        }
                    }
                }
                else if (jeu.gameState == 2 || jeu.gameState == 1)
                {
                    System.out.println(p);
                    p.switchFront(this, jeu);
                    System.out.println("Carte cliquée : " + this.name + " (ID: " + this.name + ")");
                    jeu.plt.updateCharac(jeu, () -> {});
                    displaySkillCharac(p, jeu);
                    actionSuivante.run();
                }
            }
            if (p.isPlaying()) {    //------------------Quand JOUE------------------------------
                if(jeu.gameState == 1) {
                    jeu.plt.resetActionVariables(jeu, p);
                    // CAS 1 : LE JOUEUR EST EN TRAIN D'ÉQUIPER UNE CARTE
                    if (p.carteSelected != null) {
                        if (p.carteSelected instanceof EquipementCard) {
                            switch (((EquipementCard) p.carteSelected).getType()){
                                case TALENT -> { if (this.talent != null) return; }
                                case WEAPON -> { if (this.weapon != null) return; }
                                case ARTEFACT -> { if (this.arte != null) return; }
                            }
                        }
                        return; // 🌟 On arrête ici, on ne veut SURTOUT PAS ouvrir le menu de switch
                    }

                    // CAS 2 : LE PERSONNAGE ACTIF EST MORT (Remplacement forcé)
                    if (p.getFront().pv <= 0) {
                        p.switchFront(this, jeu);
                        jeu.plt.updateCharac(jeu, () -> {});
                        displaySkillCharac(p, jeu);
                        return; // 🌟 On s'arrête ici
                    }

                    // CAS 3 : CHANGEMENT DE PERSONNAGE VOLONTAIRE (Le Switch)
                    if (!p.getFront().equals(this)) {

                        // Sécurité : On ignore le clic si l'indicateur doré est par-dessus
                        boolean aIndicateur = cardLayout.getChildren().stream()
                                .anyMatch(n -> "INDIC_EQUIPEMENT".equals(n.getId()));
                        if (aIndicateur) return;

                        jeu.plt.resetActionVariables(jeu, jeu.plt.getPlayingPlayer());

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
                            jeu.plt.updateMainP(jeu, p);
                            displaySwitchMenu(cardLayout, p, jeu);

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
        if (p.getFront() == null && jeu.plt != null && (!jeu.plt.isPlayer1(p) || jeu instanceof JeuLocal)) cardLayout.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(255, 255, 205, 1), 10, 0.8, 0, 0);");
        this.affichageInGame = cardLayout;
        return affichageInGame;
    }

    private void displaySwitchMenu(StackPane layout, Player p, Jeu jeu)
    {
        ImageView btnReload = new ImageView(ImageCache.getImage("/images/reload.png"));

        btnReload.setFitWidth(35);
        btnReload.setPreserveRatio(true);
        btnReload.setCursor(Cursor.HAND);

        VBox menu = new VBox(btnReload);
        menu.setId("MENU_SWITCH");
        menu.setAlignment(Pos.CENTER);
        menu.setStyle("-fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 5;");

        btnReload.setOnMouseClicked(e -> {
            // ✅ Coût de base avec réduction Dawn Winery
            List<Cost> coutBase = List.of(new Cost(Element.UNALIGNED, 1));
            List<Cost> coutEffectif = Cost.appliquerReduction(coutBase, p.switchReductions);

            if (Cost.calculerQte(coutEffectif) > 0 &&
                    DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) == null) {
                System.out.println("Pas assez de dés pour switcher !");
                e.consume();
                return;
            }

            Runnable effectuerSwitch = () -> {
                // ✅ Consommer la réduction si utilisée
                if (Cost.calculerQte(coutEffectif) < Cost.calculerQte(coutBase)) {
                    p.switchReductions.forEach(cr -> { if (cr.estDisponible()) cr.consommer(); });
                }
                jeu.sendToNet("switch." + this.id);
                p.effectuerSwitch(jeu, this, () -> {
                    p.boutonSwitchActive = false;
                    p.switchFront(this, jeu);
                    displaySkillCharac(p, jeu);
                    layout.getChildren().remove(menu);
                });
            };

            if (Cost.calculerQte(coutEffectif) == 0) {
                effectuerSwitch.run(); // ✅ Switch gratuit
            } else {
                jeu.displayDiceSelector(p, coutEffectif, true, effectuerSwitch, new Pane());
            }

            e.consume();
        });

        layout.getChildren().add(menu);
    }

    public void displaySkillCharac(Player p, Jeu jeu)
    {
        if (p == jeu.plt.listPlayers[0]) jeu.plt.viderCase(3, 0);
        else jeu.plt.viderCase(3, 3);

        if (p.getFront() == null || jeu.gameState != 1) return;

        switch (p.skillState){
            case 0 -> {
            }
            case 1 -> {
                HBox skillsBox = new HBox(5);
                if (!(jeu.plt instanceof PlateauCoop && jeu.plt.isPlayer1(p))) {
                    // Assemblage et affichage
                    for (Skill s : skills) skillsBox.getChildren().add(s.getDisplaySkill(jeu, p, this));
                }
                skillsBox.setAlignment(Pos.BOTTOM_CENTER);
                skillsBox.setId("skills_" + p.getName());

                if (p.skillsBox != null) {
                    jeu.plt.grid.getChildren().remove(p.skillsBox);
                }
                if (p == jeu.plt.listPlayers[0]) {
                    jeu.plt.viderCase(3, 0);
                    skillsBox.setRotate(180);
                    jeu.plt.grid.add(skillsBox, 3, 0);
                } else {
                    jeu.plt.viderCase(3, 3);
                    jeu.plt.grid.add(skillsBox, 3, 3);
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

    public void disableDisplaySkillCharac(Player p, Jeu jeu)
    {
        if(p == jeu.plt.listPlayers[0]) jeu.plt.viderCase(3, 0);
        else jeu.plt.viderCase(3, 3);
    }

    public void applyEffect(Effect e){
        listEffect.add(e);
    }

    public HBox affichageElementApplied()
    {
        HBox res = new HBox(3);
        if (elementApplied.contains(Element.PYRO)) res.getChildren().add(Element.PYRO.getVisul());
        if (elementApplied.contains(Element.HYDRO)) res.getChildren().add(Element.HYDRO.getVisul());
        if (elementApplied.contains(Element.ANEMO)) res.getChildren().add(Element.ANEMO.getVisul());
        if (elementApplied.contains(Element.ELECTRO)) res.getChildren().add(Element.ELECTRO.getVisul());
        if (elementApplied.contains(Element.DENDRO)) res.getChildren().add(Element.DENDRO.getVisul());
        if (elementApplied.contains(Element.CRYO)) res.getChildren().add(Element.CRYO.getVisul());
        if (elementApplied.contains(Element.GEO)) res.getChildren().add(Element.GEO.getVisul());
        return res;
    }

    public VBox getDisplayBadge()
    {

        // 1. Le badge des PV
        Label hpLabel = new Label(String.valueOf(this.pv));
        hpLabel.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 25px;" +
                        "-fx-effect: dropshadow(three-pass-box, black, 1, 1.0, 0, 0);"
        );
        ImageView hpIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Health.png"));
        hpLabel.setAlignment(Pos.CENTER);
        hpIv.setFitHeight(65);
        hpIv.setPreserveRatio(true);
        StackPane hpPane = new StackPane(hpIv, hpLabel);

        // 2. Le badge des Armes
        StackPane weaponPane = new StackPane();
        weaponPane.setAlignment(Pos.CENTER);
        if (this.weapon != null){
            ImageView fondArmesIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/icon_items.png"));
            fondArmesIv.setFitHeight(40);
            fondArmesIv.setPreserveRatio(true);
            ImageView weaponIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Weapon.png"));
            weaponIv.setFitHeight(26);
            weaponIv.setPreserveRatio(true);

            weaponPane.getChildren().addAll(fondArmesIv, weaponIv);
        }

        // 3. Le badge des Artéfacts
        StackPane artePane = new StackPane();
        artePane.setAlignment(Pos.CENTER);
        if (this.arte != null){
            ImageView fondArteIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/icon_items.png"));
            fondArteIv.setFitHeight(40);
            fondArteIv.setPreserveRatio(true);
            ImageView arteIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Artifact.png"));
            arteIv.setFitHeight(26);
            arteIv.setPreserveRatio(true);

            artePane.getChildren().addAll(fondArteIv, arteIv);
        }

        // 4. Le badge des Talent
        StackPane talentPane = new StackPane();
        talentPane.setAlignment(Pos.CENTER);
        if (this.talent != null){
            ImageView fondTalentIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/icon_items.png"));
            fondTalentIv.setFitHeight(40);
            fondTalentIv.setPreserveRatio(true);
            ImageView talentIv = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Talent.png"));
            talentIv.setFitHeight(26);
            talentIv.setPreserveRatio(true);

            talentPane.getChildren().addAll(fondTalentIv, talentIv);
        }

        VBox res = new VBox(5, hpPane, weaponPane, artePane, talentPane);
        res.setAlignment(Pos.TOP_LEFT);
        res.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        res.setSpacing(3);

        return res;
    }

    public VBox getDisplayStackUlt()
    {
        if (skills == null || skills.isEmpty()) {
            System.err.println("ERREUR : Skills vides pour " + this.name);
            return new VBox(); // Retourne une boîte vide au lieu de crasher
        }

        int nbStacks = skills.getLast().getCost().getLast().getQte();
        VBox res = new VBox();

        for (int i=1; i<=nbStacks; i++) {
            // On charge les images
            ImageView badge = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Energy_Cost.png"));
            ImageView star = new ImageView(ImageCache.getImage("/images/cards/characters/hud/Genius_Invokation_TCG_Star.png"));

            // On définit la taille
            badge.setFitHeight(25);
            badge.setPreserveRatio(true);
            star.setFitHeight(25);
            star.setPreserveRatio(true);

            StackPane stack = new StackPane(badge);
            if (stackUlt >= i) {
                stack.getChildren().add(star);
            }
            stack.setAlignment(Pos.CENTER);
            res.getChildren().add(stack);
        }
        res.setAlignment(Pos.TOP_LEFT);
        res.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        return res;
    }

    public FlowPane affichageEffect()
    {
        FlowPane boiteEffect = new FlowPane();
        boiteEffect.setHgap(2);
        boiteEffect.setVgap(2);
        boiteEffect.setPrefWrapLength(50);
        boiteEffect.setAlignment(Pos.BOTTOM_LEFT);
        StackPane.setMargin(boiteEffect, new Insets(0, 0, -25, 0));

        boiteEffect.getChildren().clear();

        for(Effect e: listEffect){
            boiteEffect.getChildren().add(e.affichage());
        }

        return boiteEffect;
    }

    //----------------------------------------------
    //                    EVENT
    //----------------------------------------------

    public void onSwitchIn(Player p, Runnable actionFin){
        actionFin.run();
    }

    public void onSwitchOut(Player p, Runnable actionFin){
        actionFin.run();
    }

    public void onAtk(Player p, Runnable actionFin){actionFin.run();}

    public void onSkill(Player p, Runnable actionFin){actionFin.run();}

    public void onUlt(Player p, Runnable actionFin){actionFin.run();}

    public void onEndTurn(Player p, Runnable actionFin){actionFin.run();}

    public void onEndRound(Player p, Runnable actionFin){actionFin.run();}

    public void onStartActionPhase(Player p, Runnable actionFin)
    {
        for (CostReduction cr : costReductions) {
            cr.nouveauRound();
        }
        if (arte != null && arte.getId() == 2006) {
            p.guaranteedDices.add(new Dice(Element.CRYO));
            p.guaranteedDices.add(new Dice(Element.CRYO));
        }
        if (arte != null && arte.getId() == 2007) {
            p.guaranteedDices.add(new Dice(Element.HYDRO));
            p.guaranteedDices.add(new Dice(Element.HYDRO));
        }

        // ✅ Sacrificial Sword — recharge le dé pour la prochaine manche
        Effect sacrificial = getEffect(EffectType.Sacrificial_Sword);
        if (sacrificial != null) sacrificial.status = 0;

        actionFin.run();
    }

    //----------------------------------------------
    //                  Reaction
    //----------------------------------------------

    public int calculerReaction(Player attaquant, Jeu jeu)
    {
        Player defenseur = jeu.plt.getOtherPlayer(attaquant);

        // ✅ Bonus Prophecy of Submersion — +2 aux réactions Hydro si Mona active avec artefact
        boolean prophecyActif = attaquant.getFront() != null
                && attaquant.getFront().id == CharacterList.MONA
                && attaquant.getFront().arte != null
                && attaquant.getFront().arte.getId() == 2008;

        int prophecyBonus = prophecyActif ? 2 : 0;

        // Melt
        if (elementApplied.contains(Element.CRYO) && elementApplied.contains(Element.PYRO)) {
            elementApplied.remove(Element.CRYO);
            elementApplied.remove(Element.PYRO);
            return 2;
        }
        // Vaporize ✅ Hydro impliqué
        if (elementApplied.contains(Element.HYDRO) && elementApplied.contains(Element.PYRO)) {
            elementApplied.remove(Element.HYDRO);
            elementApplied.remove(Element.PYRO);
            return 2 + prophecyBonus;
        }
        // Overload
        if (elementApplied.contains(Element.PYRO) && elementApplied.contains(Element.ELECTRO)) {
            elementApplied.remove(Element.ELECTRO);
            elementApplied.remove(Element.PYRO);
            if (this == defenseur.getFront()) defenseur.switchNextCarac(jeu);
            return 2;
        }
        // SuperConduct
        if (elementApplied.contains(Element.CRYO) && elementApplied.contains(Element.ELECTRO)) {
            for (Character c : defenseur.getCharac()) {
                if (c != this && c.pv > 0) c.pv -= 1;
            }
            elementApplied.remove(Element.ELECTRO);
            elementApplied.remove(Element.CRYO);
            return 1;
        }
        // Electro-Charged ✅ Hydro impliqué
        if (elementApplied.contains(Element.HYDRO) && elementApplied.contains(Element.ELECTRO)) {
            for (Character c : defenseur.getCharac()) {
                if (c != this && c.pv > 0) c.pv -= 1;
            }
            elementApplied.remove(Element.ELECTRO);
            elementApplied.remove(Element.HYDRO);
            return 1 + prophecyBonus;
        }
        // Frozen ✅ Hydro impliqué
        if (elementApplied.contains(Element.CRYO) && elementApplied.contains(Element.HYDRO)) {
            listEffect.add(new Effect(EffectType.FROZEN, 0, 1, 0, EffectTag.DOT));
            elementApplied.remove(Element.CRYO);
            elementApplied.remove(Element.HYDRO);
            return 1 + prophecyBonus;
        }
        // Swirl
        boolean conditionAnemo = elementApplied.contains(Element.ELECTRO)
                || elementApplied.contains(Element.PYRO)
                || elementApplied.contains(Element.HYDRO)
                || elementApplied.contains(Element.CRYO);
        if (conditionAnemo && elementApplied.contains(Element.ANEMO)) {
            Element ele;
            if (elementApplied.contains(Element.ELECTRO)) ele = Element.ELECTRO;
            else if (elementApplied.contains(Element.PYRO)) ele = Element.PYRO;
            else if (elementApplied.contains(Element.HYDRO)) ele = Element.HYDRO;
            else ele = Element.CRYO;
            for (Character c : defenseur.getCharac()) {
                if (c != this && c.pv > 0) {
                    c.elementApplied.add(ele);
                    c.pv -= 1;
                }
            }
            elementApplied.remove(ele);
            elementApplied.remove(Element.ANEMO);
            return 0;
        }
        // Crystallize
        boolean conditionGeo = elementApplied.contains(Element.ELECTRO)
                || elementApplied.contains(Element.PYRO)
                || elementApplied.contains(Element.HYDRO)
                || elementApplied.contains(Element.CRYO);
        if (conditionGeo && elementApplied.contains(Element.GEO)) {
            Element ele;
            if (elementApplied.contains(Element.ELECTRO)) ele = Element.ELECTRO;
            else if (elementApplied.contains(Element.PYRO)) ele = Element.PYRO;
            else if (elementApplied.contains(Element.HYDRO)) ele = Element.HYDRO;
            else ele = Element.CRYO;
            if (attaquant.getFront() != null) attaquant.getFront().addShieldCrystallize(attaquant);
            elementApplied.remove(ele);
            elementApplied.remove(Element.GEO);
            return 1;
        }
        // Burning
        if (elementApplied.contains(Element.PYRO) && elementApplied.contains(Element.DENDRO)) {
            if (attaquant.getSum().size() < 4)
                attaquant.useCard(new Summons(jeu.getApp().getCardByID(5001), 1, 1, DgtType.PYRO), jeu, null);
            elementApplied.remove(Element.PYRO);
            elementApplied.remove(Element.DENDRO);
            return 1;
        }
        // Bloom ✅ Hydro impliqué
        if (elementApplied.contains(Element.HYDRO) && elementApplied.contains(Element.DENDRO)) {
            if (!attaquant.checkEffect(EffectType.DENDRO_CORE_BUFF)) {
                for (Character c : attaquant.getCharac()) {
                    if (c != null)
                        c.listEffect.add(new Effect(EffectType.DENDRO_CORE_BUFF, 2, 1, 0, EffectTag.BUFF));
                }
                if (attaquant.getSum().size() < 4)
                    attaquant.useCard(new Summons(jeu.getApp().getCardByID(5000), 1, 2, DgtType.DENDRO), jeu, null);
            }
            elementApplied.remove(Element.HYDRO);
            elementApplied.remove(Element.DENDRO);
            return 1 + prophecyBonus;
        }
        // Quicken
        if (elementApplied.contains(Element.ELECTRO) && elementApplied.contains(Element.DENDRO)) {
            if (!attaquant.checkEffect(EffectType.Catalyzing_Field_Buff)) {
                for (Character c : attaquant.getCharac()) {
                    if (c != null)
                        c.listEffect.add(new Effect(EffectType.Catalyzing_Field_Buff, 1, 2, 0, EffectTag.BUFF));
                }
            }
            elementApplied.remove(Element.ELECTRO);
            elementApplied.remove(Element.DENDRO);
            return 1;
        }
        return 0;
    }

    public void addShieldCrystallize(Player p)
    {
        int nbShield = 0;
        for (Effect e: listEffect) if(e.getType() == EffectType.SHIELD_Crystallize) nbShield += 1;
        if (nbShield < 2) listEffect.add(new Effect(EffectType.SHIELD_Crystallize, 1, -1, 0, EffectTag.SHIELD));
    }

    public void apply(DgtType type)
    {
        if (EnumSet.of(DgtType.ELECTRO, DgtType.DENDRO, DgtType.ANEMO, DgtType.CRYO, DgtType.PYRO, DgtType.HYDRO, DgtType.GEO).contains(type)){
            switch (type){
                case GEO -> elementApplied.add(Element.GEO);
                case CRYO -> elementApplied.add(Element.CRYO);
                case PYRO -> elementApplied.add(Element.PYRO);
                case ANEMO -> elementApplied.add(Element.ANEMO);
                case HYDRO -> elementApplied.add(Element.HYDRO);
                case DENDRO -> elementApplied.add(Element.DENDRO);
                case ELECTRO -> elementApplied.add(Element.ELECTRO);
            }
        }
    }

    //----------------------------------------------
    //                  DEGATS
    //----------------------------------------------

    public int calculDmgBuff(DgtType dgtType, Player attaquant)
    {
        int dmgBuff = 0;

        boolean dendroCoreDeclenche = false;
        boolean quickenDeclenche = false;
        boolean Called_In_For_Cleanup = false;

        for (Effect e : listEffect) {
            // DendroCore
            if (e.getType() == EffectType.DENDRO_CORE_BUFF
                    && EnumSet.of(DgtType.ELECTRO, DgtType.PYRO).contains(dgtType)) {
                dmgBuff += 2;
                dendroCoreDeclenche = true;
            }
            // Quicken
            if (e.getType() == EffectType.Catalyzing_Field_Buff
                    && EnumSet.of(DgtType.ELECTRO, DgtType.DENDRO).contains(dgtType)) {
                dmgBuff += 1;
                quickenDeclenche = true;
            }
            // Workout
            if (e.getType() == EffectType.WORKOUT && e.getValue() == 1) {
                e.setValue(2);
                this.getEffect(EffectType.WORKOUT).status = 2;
                dmgBuff += 1;
            }
            // Called In For Cleanup
            if (e.getType() == EffectType.Called_In_For_Cleanup) {
                dmgBuff += e.getValue();
                Called_In_For_Cleanup = true;
            }
            // ✅ Sacrificial Sword — +1 DMG
            if (e.getType() == EffectType.Sacrificial_Sword) {
                dmgBuff += 1;
            }
        }

        if (dendroCoreDeclenche) {
            for (Character c : attaquant.getCharac()) {
                if (c != null)
                    c.listEffect.removeIf(effect -> effect.getType() == EffectType.DENDRO_CORE_BUFF);
            }
        }
        if (quickenDeclenche) {
            for (Character c : attaquant.getCharac()) {
                if (c != null) {
                    for (Effect ef : c.listEffect)
                        if (ef.getType() == EffectType.Catalyzing_Field_Buff) ef.triggerEffect();
                    c.listEffect.removeIf(effect -> effect.getDuration() <= 0);
                }
            }
        }
        if (Called_In_For_Cleanup) {
            attaquant.getFront().listEffect
                    .removeIf(effect -> effect.getType() == EffectType.Called_In_For_Cleanup);
        }

        return dmgBuff;
    }

    public int calculDmgReceived(int dmg, DgtType type, Player p, Jeu jeu)
    {
        int res = dmg;
        animationDgt(dmg, type, p, jeu);
        if (type == DgtType.PIERCING) return dmg;

        // Réduction SHIELD_CRYSTALLIZE
        int shieldValue = 0;
        for (Effect e : listEffect)
            if (e.getType() == EffectType.SHIELD_Crystallize) shieldValue += e.getValue();

        if (dmg >= shieldValue) {
            res -= shieldValue;
            listEffect.removeIf(e -> e.getType() == EffectType.SHIELD_Crystallize);
        } else {
            int dgtAReduire = dmg;
            Iterator<Effect> iterateur = listEffect.iterator();
            while (iterateur.hasNext()) {
                Effect e = iterateur.next();
                if (e.getType() == EffectType.SHIELD_Crystallize && dgtAReduire > 0) {
                    if (e.getValue() <= dgtAReduire) dgtAReduire -= e.getValue();
                    else {
                        e.setShield_Crystallize(shieldValue - dgtAReduire);
                        dgtAReduire = 0;
                    }
                    iterateur.remove();
                }
            }
            res = 0;
        }

        // ✅ Ice Lotus de Ganyu — shield 2 usages, réduit les dégâts de 1 par usage
        Effect iceLotus = getEffect(EffectType.Ice_Lotus);
        if (iceLotus != null && res > 0) {
            res = Math.max(0, res - 1);
            iceLotus.setValue(iceLotus.getValue() - 1);
            if (iceLotus.getValue() <= 0) {
                listEffect.removeIf(e -> e.getType() == EffectType.Ice_Lotus);
            }
            jeu.plt.updateCharac(jeu, () -> {});
        }

        // Reflection de Mona — réduit les dégâts reçus de 1
        for (Player pl : jeu.plt.listPlayers) {
            for (Character c : pl.getCharac()) {
                if (c == this) {
                    for (fr.cordonnier.tcg.models.cards.Summons s : pl.getSum()) {
                        if (s.getId() == 5003 && res > 0) {
                            res = Math.max(0, res - 1);
                            s.setDuration(0);
                            jeu.plt.updateSumm(jeu, pl);
                        }
                    }
                    break;
                }
            }
        }

        // Augmentation FROZEN
        if (isEffectApplied(EffectType.FROZEN) && EnumSet.of(DgtType.PHYSICAL, DgtType.PYRO).contains(type)) {
            res += 2;
            listEffect.removeIf(e -> e.getType() == EffectType.FROZEN);
        }

        res += calculerReaction(p, jeu);
        return res;
    }

    //----------------------------------------------
    //                  ANIMATION
    //----------------------------------------------

    public void subirAttaqueAnimation(Jeu jeu, Runnable actionDeFin)
    {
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

    public void animationDgt(int dmg, DgtType dgtType, Player p, Jeu jeu)
    {
        // Image de l'icon
        ImageView icon = new ImageView(ImageCache.getImage("/images/damage_icon.png"));
        icon.setFitHeight(170);
        icon.setPreserveRatio(true);

        // Text
        Label damage = new Label("-" + dmg);
        damage.setStyle(
                "-fx-font-size: 120px;" +
                        "-fx-effect: dropshadow(three-pass-box, white, 1, 2.0, 1, 1);" +
                        "-fx-font-weight: bold;"
        );
        damage.setTextFill(DgtType.getColor(dgtType));

        // Conteneur
        Pane root = new Pane();
        root.setPrefSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane indicateur = new StackPane(icon, damage);
        jeu.gameWindow.getChildren().add(root);
        Point2D pos = jeu.gameWindow.sceneToLocal(getPos()[0], getPos()[1]);
        indicateur.setLayoutX(pos.getX()-icon.getLayoutBounds().getWidth()/2);
        indicateur.setLayoutY(pos.getY()-icon.getLayoutBounds().getHeight()/2);
        indicateur.setViewOrder(-1);
        indicateur.setMaxSize(icon.getLayoutBounds().getHeight(), icon.getLayoutBounds().getWidth());

        if (jeu instanceof JeuLocal && !jeu.plt.isPlayer1(p)){
            indicateur.setRotate(180);
        }

        root.getChildren().add(indicateur);
        root.setManaged(false);

        // Animation
        Timeline animation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(icon.scaleXProperty(), 0),
                        new KeyValue(icon.scaleYProperty(), 0),
                        new KeyValue(damage.scaleXProperty(), 0),
                        new KeyValue(damage.scaleYProperty(), 0)
                ),
                new KeyFrame(Duration.millis(200),
                        new KeyValue(icon.scaleXProperty(), 1.2),
                        new KeyValue(icon.scaleYProperty(), 1.2)
                ),
                new KeyFrame(Duration.millis(300),
                        new KeyValue(damage.scaleXProperty(), 2),
                        new KeyValue(damage.scaleYProperty(), 2)
                ),
                new KeyFrame(Duration.millis(500),
                        new KeyValue(icon.scaleXProperty(), 1),
                        new KeyValue(icon.scaleYProperty(), 1),
                        new KeyValue(damage.scaleXProperty(), 1),
                        new KeyValue(damage.scaleYProperty(), 1)
                ),
                new KeyFrame(Duration.millis(1500),
                        new KeyValue(icon.scaleXProperty(), 1),
                        new KeyValue(icon.scaleYProperty(), 1),
                        new KeyValue(damage.scaleXProperty(), 1),
                        new KeyValue(damage.scaleYProperty(), 1)
                ),
                new KeyFrame(Duration.millis(1700),
                        new KeyValue(icon.scaleXProperty(), 0),
                        new KeyValue(icon.scaleYProperty(), 0),
                        new KeyValue(damage.scaleXProperty(), 0),
                        new KeyValue(damage.scaleYProperty(), 0)
                )
        );
        animation.setOnFinished(event -> {
            jeu.gameWindow.getChildren().remove(root);
        });
        animation.play();

    }

    //----------------------------------------------
    //                   EFFECT
    //----------------------------------------------

    public void declencherEffetsApresAction(Player p)
    {
        // WORKOUT (Collective of Plenty)
        if (p.getSupportCard(4001) != null) {
            Effect workout = this.getEffect(EffectType.WORKOUT);

            if (workout != null && workout.status != 2) {
                workout.setValue(workout.getValue() + 3); // Ou +2 selon l'action
            } else if (workout == null) {
                workout = new Effect(EffectType.WORKOUT, 3, -1, 0, EffectTag.BUFF);
                this.listEffect.add(workout);
            }

            // TRIGGER DU SOIN
            switch (workout.status) {
                case 0 -> {
                    if (workout.getValue() >= 3) {
                        pv += 1;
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
    //                   GETTER
    //----------------------------------------------

    public boolean isEffectApplied(EffectType type)
    {
        for (Effect e: listEffect) if (e.getType().equals(type)) return true;
        return false;
    }
    public HBox getCostDisplay(List<Cost> cost)
    {
        HBox res = new HBox(1);
        for(Cost c: cost){
            res.getChildren().add(c.getCostDisplay());
        }
        res.setAlignment(Pos.CENTER);
        return res;
    }
    public Effect getEffect(EffectType type)
    {
        for (Effect e: listEffect) if(e.getType().equals(type)) return e;
        return null;
    }
    public double[] getPos()
    {
        Bounds positionGlobale = affichageInGame.localToScene(affichageInGame.getBoundsInLocal());

        double x = positionGlobale.getMinX();
        double y = positionGlobale.getMinY();

        double centreX = positionGlobale.getMinX() + (positionGlobale.getWidth() / 2);
        double centreY = positionGlobale.getMinY() + (positionGlobale.getHeight() / 2);
        double[] res = {centreX, centreY};

        return res;
    }
    public Skill getSkillById(String skillId)
    {
        for (Skill skill : skills) if (skill.getId().equals(skillId)) return skill;
        return null;
    }
    public static Character getCharacter(CharacterList id)
    {
        Character res = null;
        switch (id){
            case GANYU -> res = new Ganyu();
            case ALHAITHAM ->  res = new Alhaitham();
            case BENNETT ->  res = new Bennett();
            case CYNO ->   res = new Cyno();
            case DILUC ->   res = new Diluc();
            case EXEMPLE ->   res = new Exemple();
            case KAEYA ->    res = new Kaeya();
            case KAMISATO_AYAKA ->   res = new KamisatoAyaka();
            case MONA ->     res = new Mona();
            case NOELLE ->    res = new Noelle();
            case SUCROSE ->     res = new Sucrose();
            case XINGQIU ->     res = new Xingqiu();
        }
        return res;
    }

}