package fr.cordonnier.tcg.models.character;

import fr.cordonnier.tcg.models.effect.effects.Catalyzing_Field_Buff;

import fr.cordonnier.tcg.models.effect.effects.Shield_Crystallize;

import fr.cordonnier.tcg.models.effect.effects.Frozen;

import fr.cordonnier.tcg.models.effect.effects.Dendro_core_buff;

import fr.cordonnier.tcg.views.*;

import fr.cordonnier.tcg.models.GameEvent;

import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.character.characters.*;
import fr.cordonnier.tcg.models.character.characters.ganyu.Ganyu;
import fr.cordonnier.tcg.models.character.characters.kamisato_ayaka.KamisatoAyaka;
import fr.cordonnier.tcg.models.character.characters.mona.Mona;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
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
                    for (Skill s : skills) skillsBox.getChildren().add(new SkillView(s, jeu, p));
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
        }
    }

    public void disableDisplaySkillCharac(Player p, Jeu jeu){
        if(p == jeu.plt.listPlayers[0]) jeu.plt.viderCase(3, 0);
        else jeu.plt.viderCase(3, 3);
    }

    public void applyEffect(Effect e){
        listEffect.add(e);
    }









    // ------------------------------------------------------------
    //   HOOKS — signatures mises à jour avec Jeu + appels effets
    // ------------------------------------------------------------

    /** Point d'entrée des passifs : redéfinir onEvent, ou l'une des méthodes ci-dessous. */
    public void onEvent(GameEvent event) {
        switch (event) {
            case GameEvent.SwitchIn e -> onSwitchIn(e.player(), e.jeu(), e.done());
            case GameEvent.SwitchOut e -> onSwitchOut(e.player(), e.jeu(), e.done());
            case GameEvent.Attack e -> onAtk(e.skillId(), e.player(), e.jeu(), e.done());
            case GameEvent.ElementalSkill e -> onSkill(e.skillId(), e.player(), e.jeu(), e.done());
            case GameEvent.Ultimate e -> onUlt(e.skillId(), e.player(), e.jeu(), e.done());
            case GameEvent.EndTurn e -> onEndTurn(e.player(), e.jeu(), e.done());
            case GameEvent.EndRound e -> onEndRound(e.player(), e.jeu(), e.done());
            case GameEvent.ActionPhaseStart e -> onStartActionPhase(e.player(), e.jeu(), e.done());
            default -> {}
        }
    }

    public void onSwitchIn(Player p, Jeu jeu, Runnable actionFin) {
        // ✅ Notifie les cartes de soutien
        for (SupportCard card : new ArrayList<>(p.getSup()))
            card.onEvent(new GameEvent.SwitchIn(this, p, jeu, () -> {}));
        actionFin.run();
    }

    public void onSwitchOut(Player p, Jeu jeu, Runnable actionFin) {
        for (SupportCard card : new ArrayList<>(p.getSup()))
            card.onEvent(new GameEvent.SwitchOut(this, p, jeu, () -> {}));
        actionFin.run();
    }

    public void onAtk(String skillId, Player p, Jeu jeu, Runnable actionFin) {
        // ✅ Déclenche les effets du personnage
        for (Effect e : new ArrayList<>(listEffect)) e.onAfterSkill(skillId, p, jeu, this);
        listEffect.removeIf(Effect::isConsumed);
        // ✅ Notifie les cartes de soutien
        for (SupportCard card : new ArrayList<>(p.getSup())) card.onEvent(new GameEvent.SkillUsed(skillId, this, p, jeu));
        actionFin.run();
    }

    public void onSkill(String skillId, Player p, Jeu jeu, Runnable actionFin) {
        for (Effect e : new ArrayList<>(listEffect)) e.onAfterSkill(skillId, p, jeu, this);
        listEffect.removeIf(Effect::isConsumed);
        for (SupportCard card : new ArrayList<>(p.getSup())) card.onEvent(new GameEvent.SkillUsed(skillId, this, p, jeu));
        actionFin.run();
    }

    public void onUlt(String skillId, Player p, Jeu jeu, Runnable actionFin) {
        for (Effect e : new ArrayList<>(listEffect)) e.onAfterSkill(skillId, p, jeu, this);
        listEffect.removeIf(Effect::isConsumed);
        for (SupportCard card : new ArrayList<>(p.getSup())) card.onEvent(new GameEvent.SkillUsed(skillId, this, p, jeu));
        actionFin.run();
    }

    public void onEndTurn(Player p, Jeu jeu, Runnable actionFin) {
        for (Effect e : new ArrayList<>(listEffect)) e.onEndTurn(p, jeu, this);
        listEffect.removeIf(Effect::isConsumed);
        actionFin.run();
    }

    public void onEndRound(Player p, Jeu jeu, Runnable actionFin) {
        for (Effect e : new ArrayList<>(listEffect)) e.onEndRound(p, jeu, this);
        listEffect.removeIf(Effect::isConsumed);
        actionFin.run();
    }

    public void onStartActionPhase(Player p, Jeu jeu, Runnable actionFin) {
        for (CostReduction cr : costReductions) cr.nouveauRound();
        if (arte != null && arte.getId() == 2006) {
            p.guaranteedDices.add(new Dice(Element.CRYO));
            p.guaranteedDices.add(new Dice(Element.CRYO));
        }
        if (arte != null && arte.getId() == 2007) {
            p.guaranteedDices.add(new Dice(Element.HYDRO));
            p.guaranteedDices.add(new Dice(Element.HYDRO));
        }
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
            listEffect.add(new Frozen().configure(0, 1, EffectTag.DOT));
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
                        c.listEffect.add(new Dendro_core_buff().configure(2, 1, EffectTag.BUFF));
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
                        c.listEffect.add(new Catalyzing_Field_Buff().configure(1, 2, EffectTag.BUFF));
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
        if (nbShield < 2) listEffect.add(new Shield_Crystallize().configure(1, -1, EffectTag.SHIELD));
    }

    /** Applique tous les effets actifs sur les dégâts infligés. */
    public int applyDamageEffects(int baseDmg, DgtType dgtType, String skillId, Player p, Jeu jeu)
    {
        int dmg = baseDmg;
        for (Effect e : new ArrayList<>(listEffect)) {
            dmg = e.onDamageDealt(dmg, dgtType, skillId, p, jeu, this);
        }
        listEffect.removeIf(Effect::isConsumed);
        return dmg;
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

    /** Modifie le type de dégâts via les effets (infusions). */
    public DgtType modifyDgtType(DgtType base, String skillId, Player p, Jeu jeu) {
        DgtType result = base;
        for (Effect e : listEffect) {
            result = e.onModifyDgtType(result, skillId, p, jeu, this);
        }
        return result;
    }

    //----------------------------------------------
    //                  DEGATS
    //----------------------------------------------

    /** Rétrocompatibilité — appelle applyDamageEffects sans skillId ni Jeu. */
    public int calculDmgBuff(DgtType dgtType, Player p)
    {
        return applyDamageEffects(0, dgtType, "", p, null);
    }

    public int calculDmgReceived(int dmg, DgtType type, Player p, Jeu jeu)
    {
        int res = dmg;
        animationDgt(dmg, type, p, jeu);
        if (type == DgtType.PIERCING) return dmg;

        // ✅ Délégué aux effets (Shield, Ice Lotus, Frozen, etc.)
        for (Effect e : new ArrayList<>(listEffect)) {
            res = e.onDamageReceived(res, type, p, jeu, this);
        }
        listEffect.removeIf(Effect::isConsumed);

        // Reflection de Mona (reste ici — liée à l'invocation, pas un effet sur ce personnage)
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
            hitAnimation.setOnFinished(new fr.cordonnier.tcg.controller.CharacterFinishedController(actionDeFin));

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
        animation.setOnFinished(new fr.cordonnier.tcg.controller.CharacterFinished2Controller(jeu, root));
        animation.play();

    }

    //----------------------------------------------
    //                   EFFECT
    //----------------------------------------------

    /** Remplace declencherEffetsApresAction — dispatch vers onAtk/onSkill/onUlt. */
    public void declencherEffetsApresAction(Player p, Jeu jeu, String skillId)
    {
        if (skillId.contains("atk"))        onAtk(skillId, p, jeu, () -> {});
        else if (skillId.contains("skill")) onSkill(skillId, p, jeu, () -> {});
        else if (skillId.contains("ult"))   onUlt(skillId, p, jeu, () -> {});
    }

    //----------------------------------------------
    //                   GETTER
    //----------------------------------------------

    public boolean isEffectApplied(EffectType type)
    {
        for (Effect e: listEffect) if (e.getType().equals(type)) return true;
        return false;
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
    /** Un placeholder est un personnage sans aucune compétence. */
    public boolean isPlaceholder() {
        return skills == null || skills.isEmpty();
    }

    /** Nombre de charges du déchaînement, 0 pour un placeholder. */
    public int getMaxEnergy() {
        if (isPlaceholder() || skills.getLast().getCost().isEmpty()) return 0;
        Cost last = skills.getLast().getCost().getLast();
        return last.getElement() == Element.ENERGY ? last.getQte() : 0;
    }

    public Skill getSkillById(String skillId)
    {
        for (Skill skill : skills) {
            System.out.println(skillId + " - " + skill.getId() + " - " + (skill.getId().equals(skillId)));
            if (skill.getId().equals(skillId)) {
                return skill;
            }
        }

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
    public Set<Element> getElementApplied() { return elementApplied; }
    public List<Effect> getListEffect() { return listEffect; }
}