package fr.cordonnier.tcg.models.character;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.jeu.JeuLocal;
import fr.cordonnier.tcg.models.plateau.Plateau;
import fr.cordonnier.tcg.models.plateau.PlateauCoop;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import fr.cordonnier.tcg.utils.ImageCache;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.cards.Summons;
import javafx.animation.*;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import fr.cordonnier.tcg.App;
import javafx.scene.text.Text;
import javafx.util.Duration;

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
        String path = "/images/cards/characters/" + this.getId().toString() + "_character_card.png";

        Image img = ImageCache.getImage(path);
        ImageView iv = new ImageView(img);
        iv.setFitWidth(100);
        iv.setPreserveRatio(true);
        iv.setCursor(Cursor.HAND);

        return iv;
    }

    public StackPane affichageCardJeu(Player p, Jeu jeu, Runnable actionSuivante){
        if (getData().getCurrentHp() <= 0){
            return new StackPane(affichageCard());
        }
        data.affichageElementApplied();
        String path = "/images/cards/characters/" + this.getId().toString() + "_character_card.png";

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
            if (jeu.plt.cardClicked && jeu.gameState == 1){
                jeu.plt.cardClicked = false;
                jeu.plt.updateMain(jeu);
            }
            if (p.getFront() == null && jeu.plt != null && (!jeu.plt.isPlayer1(p) || jeu instanceof JeuLocal)) {
                if (jeu.gameState == 0){
                    System.out.println(p);
                    this.data.setInFront(true);
                    jeu.sendToNet("switch." + this.getId());
                    System.out.println("Carte cliquée : " + this.getName() + " (ID: " + this.getId() + ")");
                    if (jeu.plt.getOtherPlayer(p).getFront() != null) {
                        ActionManager actionManager = new ActionManager();
                        actionManager.ajouterAction(fin -> {
                            PauseTransition pauseDemarrage = new PauseTransition(Duration.seconds(Announcer.getAnnouncer(Announcer.START_ROUND, jeu, jeu.plt.getPlayingPlayer())));
                            pauseDemarrage.setOnFinished(e -> {
                                fin.run();
                            });
                            pauseDemarrage.play();
                        });
                        actionManager.jouerProchaineAction(() -> {
                            jeu.rollPhase(() -> {
                            });
                        });
                    };
                    jeu.plt.updateCharac(jeu, () -> {});
                    displaySkillCharac(p, jeu);
                }else if (jeu.gameState == 2 || jeu.gameState == 1){
                    System.out.println(p);
                    this.data.setInFront(true);
                    System.out.println("Carte cliquée : " + this.getName() + " (ID: " + this.getId() + ")");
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
        affichageInGame = cardLayout;
        return affichageInGame;
    }

    private void displaySwitchMenu(StackPane layout, Player p, Jeu jeu){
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
                jeu.sendToNet("switch." + getId());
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

    public void displaySkillCharac(Player p, Jeu jeu){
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
                    for (Skill s : getData().getSkills()) skillsBox.getChildren().add(s.getDisplaySkill(jeu, p, this));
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

    public void disableDisplaySkillCharac(Player p, Jeu jeu){
        if(p == jeu.plt.listPlayers[0]) jeu.plt.viderCase(3, 0);
        else jeu.plt.viderCase(3, 3);
    }

    public void applyEffect(Effect e){
        getData().listEffect.add(e);
    }

    //----------------------------------------------
    //                  Reaction
    //----------------------------------------------

    public int calculerReaction(Player attaquant, Jeu jeu) {
        Player defenseur = jeu.plt.getOtherPlayer(attaquant);

        // ✅ Bonus Prophecy of Submersion — +2 aux réactions Hydro si Mona active avec artefact
        boolean prophecyActif = attaquant.getFront() != null
                && attaquant.getFront().getId() == CharacterList.MONA
                && attaquant.getFront().getData().arte != null
                && attaquant.getFront().getData().arte.getId() == 2008;

        int prophecyBonus = prophecyActif ? 2 : 0;

        // Melt
        if (data.elementApplied.contains(Element.CRYO) && data.elementApplied.contains(Element.PYRO)) {
            data.retirerElement(Element.CRYO);
            data.retirerElement(Element.PYRO);
            return 2;
        }
        // Vaporize ✅ Hydro impliqué
        if (data.elementApplied.contains(Element.HYDRO) && data.elementApplied.contains(Element.PYRO)) {
            data.retirerElement(Element.HYDRO);
            data.retirerElement(Element.PYRO);
            return 2 + prophecyBonus;
        }
        // Overload
        if (data.elementApplied.contains(Element.PYRO) && data.elementApplied.contains(Element.ELECTRO)) {
            data.retirerElement(Element.ELECTRO);
            data.retirerElement(Element.PYRO);
            if (this == defenseur.getFront()) defenseur.switchNextCarac(jeu);
            return 2;
        }
        // SuperConduct
        if (data.elementApplied.contains(Element.CRYO) && data.elementApplied.contains(Element.ELECTRO)) {
            for (Character c : defenseur.getCharac()) {
                if (c != this && c.isAlive()) c.setCurrentHp(c.getCurrentHp() - 1);
            }
            data.retirerElement(Element.ELECTRO);
            data.retirerElement(Element.CRYO);
            return 1;
        }
        // Electro-Charged ✅ Hydro impliqué
        if (data.elementApplied.contains(Element.HYDRO) && data.elementApplied.contains(Element.ELECTRO)) {
            for (Character c : defenseur.getCharac()) {
                if (c != this && c.isAlive()) c.setCurrentHp(c.getCurrentHp() - 1);
            }
            data.retirerElement(Element.ELECTRO);
            data.retirerElement(Element.HYDRO);
            return 1 + prophecyBonus;
        }
        // Frozen ✅ Hydro impliqué
        if (data.elementApplied.contains(Element.CRYO) && data.elementApplied.contains(Element.HYDRO)) {
            getData().listEffect.add(new Effect(EffectType.FROZEN, 0, 1, 0, EffectTag.DOT));
            data.retirerElement(Element.CRYO);
            data.retirerElement(Element.HYDRO);
            return 1 + prophecyBonus;
        }
        // Swirl
        boolean conditionAnemo = data.elementApplied.contains(Element.ELECTRO)
                || data.elementApplied.contains(Element.PYRO)
                || data.elementApplied.contains(Element.HYDRO)
                || data.elementApplied.contains(Element.CRYO);
        if (conditionAnemo && data.elementApplied.contains(Element.ANEMO)) {
            Element ele;
            if (data.elementApplied.contains(Element.ELECTRO)) ele = Element.ELECTRO;
            else if (data.elementApplied.contains(Element.PYRO)) ele = Element.PYRO;
            else if (data.elementApplied.contains(Element.HYDRO)) ele = Element.HYDRO;
            else ele = Element.CRYO;
            for (Character c : defenseur.getCharac()) {
                if (c != this && c.isAlive()) {
                    c.getData().elementApplied.add(ele);
                    c.setCurrentHp(c.getCurrentHp() - 1);
                }
            }
            data.retirerElement(ele);
            data.retirerElement(Element.ANEMO);
            return 0;
        }
        // Crystallize
        boolean conditionGeo = data.elementApplied.contains(Element.ELECTRO)
                || data.elementApplied.contains(Element.PYRO)
                || data.elementApplied.contains(Element.HYDRO)
                || data.elementApplied.contains(Element.CRYO);
        if (conditionGeo && data.elementApplied.contains(Element.GEO)) {
            Element ele;
            if (data.elementApplied.contains(Element.ELECTRO)) ele = Element.ELECTRO;
            else if (data.elementApplied.contains(Element.PYRO)) ele = Element.PYRO;
            else if (data.elementApplied.contains(Element.HYDRO)) ele = Element.HYDRO;
            else ele = Element.CRYO;
            if (attaquant.getFront() != null) attaquant.getFront().addShieldCrystallize(attaquant);
            data.retirerElement(ele);
            data.retirerElement(Element.GEO);
            return 1;
        }
        // Burning
        if (data.elementApplied.contains(Element.PYRO) && data.elementApplied.contains(Element.DENDRO)) {
            if (attaquant.getSum().size() < 4)
                attaquant.useCard(new Summons(jeu.getApp().getCardByID(5001), 1, 1, DgtType.PYRO), jeu, null);
            data.retirerElement(Element.PYRO);
            data.retirerElement(Element.DENDRO);
            return 1;
        }
        // Bloom ✅ Hydro impliqué
        if (data.elementApplied.contains(Element.HYDRO) && data.elementApplied.contains(Element.DENDRO)) {
            if (!attaquant.checkEffect(EffectType.DENDRO_CORE_BUFF)) {
                for (Character c : attaquant.getCharac()) {
                    if (c != null && c.getData() != null)
                        c.getData().listEffect.add(new Effect(EffectType.DENDRO_CORE_BUFF, 2, 1, 0, EffectTag.BUFF));
                }
                if (attaquant.getSum().size() < 4)
                    attaquant.useCard(new Summons(jeu.getApp().getCardByID(5000), 1, 2, DgtType.DENDRO), jeu, null);
            }
            data.retirerElement(Element.HYDRO);
            data.retirerElement(Element.DENDRO);
            return 1 + prophecyBonus;
        }
        // Quicken
        if (data.elementApplied.contains(Element.ELECTRO) && data.elementApplied.contains(Element.DENDRO)) {
            if (!attaquant.checkEffect(EffectType.Catalyzing_Field_Buff)) {
                for (Character c : attaquant.getCharac()) {
                    if (c != null && c.getData() != null)
                        c.getData().listEffect.add(new Effect(EffectType.Catalyzing_Field_Buff, 1, 2, 0, EffectTag.BUFF));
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
        if (nbShield < 2) getData().listEffect.add(new Effect(EffectType.SHIELD_Crystallize, 1, -1, 0, EffectTag.SHIELD));
    }

    //----------------------------------------------
    //                  DEGATS
    //----------------------------------------------

    public int calculDmgBuff(DgtType dgtType, Player attaquant) {
        int dmgBuff = 0;

        boolean dendroCoreDeclenche = false;
        boolean quickenDeclenche = false;
        boolean Called_In_For_Cleanup = false;

        for (Effect e : getData().listEffect) {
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
                this.getData().getEffect(EffectType.WORKOUT).status = 2;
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
                if (c != null && c.getData() != null)
                    c.getData().listEffect.removeIf(effect -> effect.getType() == EffectType.DENDRO_CORE_BUFF);
            }
        }
        if (quickenDeclenche) {
            for (Character c : attaquant.getCharac()) {
                if (c != null && c.getData() != null) {
                    for (Effect ef : c.getData().listEffect)
                        if (ef.getType() == EffectType.Catalyzing_Field_Buff) ef.triggerEffect();
                    c.getData().listEffect.removeIf(effect -> effect.getDuration() <= 0);
                }
            }
        }
        if (Called_In_For_Cleanup) {
            attaquant.getFront().getData().listEffect
                    .removeIf(effect -> effect.getType() == EffectType.Called_In_For_Cleanup);
        }

        return dmgBuff;
    }

    public int calculDmgReceived(int dmg, DgtType type, Player p, Jeu jeu) {
        int res = dmg;
        animationDgt(dmg, type, p, jeu);
        if (type == DgtType.PIERCING) return dmg;

        // Réduction SHIELD_CRYSTALLIZE
        int shieldValue = 0;
        for (Effect e : getData().listEffect)
            if (e.getType() == EffectType.SHIELD_Crystallize) shieldValue += e.getValue();

        if (dmg >= shieldValue) {
            res -= shieldValue;
            getData().listEffect.removeIf(e -> e.getType() == EffectType.SHIELD_Crystallize);
        } else {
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
                    iterateur.remove();
                }
            }
            res = 0;
        }

        // ✅ Ice Lotus de Ganyu — shield 2 usages, réduit les dégâts de 1 par usage
        Effect iceLotus = getData().getEffect(EffectType.Ice_Lotus);
        if (iceLotus != null && res > 0) {
            res = Math.max(0, res - 1);
            iceLotus.setValue(iceLotus.getValue() - 1);
            if (iceLotus.getValue() <= 0) {
                getData().listEffect.removeIf(e -> e.getType() == EffectType.Ice_Lotus);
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
        if (isFrozen() && EnumSet.of(DgtType.PHYSICAL, DgtType.PYRO).contains(type)) {
            res += 2;
            getData().listEffect.removeIf(e -> e.getType() == EffectType.FROZEN);
        }

        res += calculerReaction(p, jeu);
        return res;
    }

    //----------------------------------------------
    //                  ANIMATION
    //----------------------------------------------

    public void subirAttaqueAnimation(Jeu jeu, Runnable actionDeFin) {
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

    public void animationDgt(int dmg, DgtType dgtType, Player p, Jeu jeu){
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

    public void declencherEffetsApresAction(Player p) {
        // WORKOUT (Collective of Plenty)
        if (p.getSupportCard(4001) != null) {
            Effect workout = this.getData().getEffect(EffectType.WORKOUT);

            if (workout != null && workout.status != 2) {
                workout.setValue(workout.getValue() + 3); // Ou +2 selon l'action
            } else if (workout == null) {
                workout = new Effect(EffectType.WORKOUT, 3, -1, 0, EffectTag.BUFF);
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
    //----------------------------------------------
    //                  toString
    //----------------------------------------------
    @Override
    public String toString(){
        String res = "\nid : " + id + " Personnage : " + name + "\nElément " + element + " avec " + maxHp + " PV maximum - Arme : " + arme + "\n";
        return (res + data.toString());
    }
}
