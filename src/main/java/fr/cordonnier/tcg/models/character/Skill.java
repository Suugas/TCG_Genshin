package fr.cordonnier.tcg.models.character;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.jeu.JeuCoop;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

//@JsonIgnoreProperties(ignoreUnknown = true)
public class Skill {
    private String id;
    private String name;
    private String description;
    private List<Cost> costs;
    private DgtType dgtType;
    private int dmg, heal;
    private boolean giveUltStack;
    @JsonIgnore
    public VBox skillView;
    @JsonIgnore
    private Node costView;

    public Skill(){
        costs = new ArrayList<>();
    }

    public Skill(String id, String name, String description, List<Cost> cost, DgtType dgtType, int dmg, int heal) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.costs = cost;
        this.dgtType = dgtType;
        this.dmg = dmg;
        this.heal = heal;
    }

    public static Skill copier(Skill skill) {
        return new Skill(skill.getId(), skill.getName(), skill.getDescription(), skill.getCost(),  skill.dgtType, skill.dmg, skill.heal);
    }

    public VBox getDisplaySkill(Jeu jeu, Player p, Character charac){
        // Affichage des costs
        HBox costDisplay = new HBox(1);
        List<Cost> coutEffectif = Cost.appliquerReduction(costs, p.getFront().getData().costReductions);
        for(Cost c: coutEffectif){
            costDisplay.getChildren().add(c.getCostDisplay(c.isReduit()));
        }
        costDisplay.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        this.costView = costDisplay;

        // Affichage du Skill
        String BorderColor = "#c88c56";
        ImageView iv = new ImageView(ImageCache.getImage("/images/cards/characters/skills/" + charac.getId() + "_" + this.id + ".png"));
        iv.setFitWidth(70);
        iv.setPreserveRatio(true);
        StackPane skillPane = new StackPane(iv);
        skillPane.setStyle(
                "-fx-border-color: " + BorderColor + ";" +
                        "-fx-border-radius: 50%;" +
                        "-fx-border-width: 5px;"
        );
        skillPane.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        VBox res = new VBox(1, skillPane, costDisplay);
        res.setAlignment(Pos.BOTTOM_CENTER);

        res.setCursor(Cursor.HAND);
        Player adversaire = jeu.plt.getOtherPlayer(p);
        res.setOnMouseClicked(event -> {
            if (p.playing && adversaire.getFront() != null) {

                // ✅ Bloqué si le front actif est Frozen
                if (p.getFront().isFrozen()) {
                    System.out.println("Skill bloqué : " + p.getFront().getName() + " est Frozen !");
                    return;
                }

                jeu.plt.resetActionVariables(jeu, jeu.plt.getPlayingPlayer());

                jeu.displayDiceSelector(p, coutEffectif, true, () -> {
                    p.getFront().getData().costReductions.forEach(cr -> {
                        if (cr.estDisponible()) cr.consommer();
                    });
                    Character targetCharacter = adversaire.getFront();
                    if (targetCharacter != null) this.lancerSkill(targetCharacter, p, jeu);
                    else System.err.println("Error: No active character to attack.");
                }, getDisplayDescription(charac));
            }
        });
        this.skillView = res;
        return this.skillView;
    }

    public Node getDisplayDescription(Character charac){
        // Cost
        HBox costDisplay = new HBox(1);
        for(Cost c: costs){
            costDisplay.getChildren().add(c.getCostDisplay());
        }
        costDisplay.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        this.costView = costDisplay;

        // titre
        Text title = new Text(getName());
        title.setStyle(
                "-fx-fill: lightgray;" +
                        "-fx-font-size: 20;" +
                        "-fx-font-weight: bold");
        // icon
        ImageView icon = new ImageView(ImageCache.getImage("/images/cards/characters/skills/" + charac.getId() + "_" + this.id + ".png"));
        icon.setFitWidth(50);
        icon.setPreserveRatio(true);
        // cost
        StackPane cost = new StackPane(this.costView);
        cost.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        cost.setAlignment(Pos.TOP_LEFT);
        // entete
        VBox entete1 = new VBox(title, cost);
        entete1.setAlignment(Pos.TOP_LEFT);
        HBox entete2 = new HBox(2, icon, entete1);
        entete2.setAlignment(Pos.TOP_LEFT);
        entete2.setPadding(new Insets(10));
        entete2.setStyle("-fx-background-color: rgba(22, 31, 38.6, 0.95);" +
                "-fx-background-radius: 4%;");
        // texte
        Text texte = new Text(getDescription());
        texte.setStyle(
                "-fx-fill: white;" +
                        "-fx-font-size: 20;" +
                        "-fx-font-weight: bold");
        title.setWrappingWidth(270);
        texte.setWrappingWidth(270);
        // box
        VBox description = new VBox(5, entete2, texte);
        description.setAlignment(Pos.CENTER);
        description.setMaxSize(280, Region.USE_PREF_SIZE);
        description.setPadding(new Insets(10, 10, 10, 10));
        StackPane.setAlignment(description, Pos.TOP_LEFT);
        StackPane.setMargin(description, new Insets(80, 0, 20, 40));
        description.setStyle(
                "-fx-background-color: rgba(42, 51, 58.6, 0.95);" +
                        "-fx-background-radius: 5%;" +
                        "-fx-border-color: gray; " +
                        "-fx-border-width: 1px; " +
                        "-fx-border-radius: 5%;");
        description.setPrefSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return description;
    }

    public void lancerSkill(Character charac, Player p, Jeu jeu) {
        if (jeu instanceof JeuCoop) ((JeuCoop)jeu).getNetwork().send("skill." + getId());
        Character playingCharacter = p.getFront();

        // Passif Ayaka — conversion PHYSICAL → CRYO si effet actif
        DgtType typeEffectif = this.dgtType;
        if (this.id.equals("atk_1")
                && playingCharacter.getData().getEffect(EffectType.Kamisato_Art_Senho) != null) {
            typeEffectif = DgtType.CRYO;
            playingCharacter.getData().listEffect
                    .removeIf(e -> e.getType() == EffectType.Kamisato_Art_Senho);
        }

        int dmg = this.dmg + playingCharacter.calculDmgBuff(typeEffectif, p);

        // Illusory Bubble — double les dégâts si skill
        if (this.id.contains("skill")
                && playingCharacter.getData().getEffect(EffectType.Illusory_Bubble_Buff) != null) {
            dmg *= 2;
            playingCharacter.getData().listEffect
                    .removeIf(e -> e.getType() == EffectType.Illusory_Bubble_Buff);
        }

        charac.getData().apply(typeEffectif);
        if (giveUltStack)
            playingCharacter.getData().setStackUlt(playingCharacter.getData().getStackUlt() + 1);

        jeu.skillSelected = null;
        jeu.plt.grid.applyCss();
        jeu.plt.grid.layout();

        final DgtType typeEffectifFinal = typeEffectif;
        this.animation(dmg, typeEffectifFinal, charac, p, jeu,
                () -> {
                    // Ult Ayaka → Frostflake Seki no To
                    if (playingCharacter.getId() == CharacterList.KAMISATO_AYAKA
                            && this.id.equals("ult_1")) {
                        fr.cordonnier.tcg.models.cards.Card cardSeki = jeu.getApp().getCardByID(5002);
                        if (cardSeki != null) {
                            p.useCard(new fr.cordonnier.tcg.models.cards.Summons(
                                    cardSeki, 2, 2, DgtType.CRYO), jeu, null);
                            jeu.plt.updateSumm(jeu, p);
                        } else System.err.println("Carte 5002 (Frostflake Seki no To) introuvable !");
                    }

                    // Skill Mona → Reflection
                    if (playingCharacter.getId() == CharacterList.MONA
                            && this.id.equals("skill_1")) {
                        fr.cordonnier.tcg.models.cards.Card cardReflection = jeu.getApp().getCardByID(5003);
                        if (cardReflection != null) {
                            p.useCard(new fr.cordonnier.tcg.models.cards.Summons(
                                    cardReflection, 1, 1, DgtType.HYDRO), jeu, null);
                            jeu.plt.updateSumm(jeu, p);
                        } else System.err.println("Carte 5003 (Reflection) introuvable !");
                    }

                    // Ult Mona → Illusory Bubble
                    if (playingCharacter.getId() == CharacterList.MONA
                            && this.id.equals("ult_1")) {
                        playingCharacter.getData().listEffect.add(
                                new Effect(EffectType.Illusory_Bubble_Buff, 1, -1, 0, EffectTag.BUFF));
                        jeu.plt.updateCharac(jeu, () -> {});
                    }

                    // ✅ Ganyu skill_1 — Trail of the Qilin : Ice Lotus (shield 2 usages)
                    if (playingCharacter.getId() == CharacterList.GANYU
                            && this.id.equals("skill_1")) {
                        Effect iceLotus = playingCharacter.getData().getEffect(EffectType.Ice_Lotus);
                        if (iceLotus == null) {
                            playingCharacter.getData().listEffect.add(
                                    new Effect(EffectType.Ice_Lotus, 2, -1, 0, EffectTag.SHIELD));
                        } else {
                            iceLotus.setValue(2);
                        }
                        jeu.plt.updateCharac(jeu, () -> {});
                    }

                    // ✅ Ganyu atk_2 — Frostflake Arrow : 2 PIERCING sur le banc adverse
                    if (playingCharacter.getId() == CharacterList.GANYU
                            && this.id.equals("atk_2")) {
                        for (Character c : jeu.plt.getOtherPlayer(p).getCharac()) {
                            if (c != null && c != charac && c.isAlive()) {
                                c.setCurrentHp(c.getCurrentHp() -
                                        c.calculDmgReceived(2, DgtType.PIERCING, p, jeu));
                            }
                        }
                        jeu.plt.updateCharac(jeu, () -> {});
                    }

                    // ✅ Ganyu ult_1 — Celestial Shower : 1 PIERCING banc + Sacred Cryo Pearl
                    if (playingCharacter.getId() == CharacterList.GANYU
                            && this.id.equals("ult_1")) {
                        for (Character c : jeu.plt.getOtherPlayer(p).getCharac()) {
                            if (c != null && c != charac && c.isAlive()) {
                                c.setCurrentHp(c.getCurrentHp() -
                                        c.calculDmgReceived(1, DgtType.PIERCING, p, jeu));
                            }
                        }
                        fr.cordonnier.tcg.models.cards.Card pearl = jeu.getApp().getCardByID(5004);
                        if (pearl != null) {
                            p.useCard(new fr.cordonnier.tcg.models.cards.Summons(
                                    pearl, 2, 1, DgtType.CRYO), jeu, null);
                            jeu.plt.updateSumm(jeu, p);
                        } else System.err.println("Carte 5004 (Sacred Cryo Pearl) introuvable !");
                        jeu.plt.updateCharac(jeu, () -> {});
                    }

                    // Sacrificial Sword — 1 dé élémentaire après skill_1 (Once per Round)
                    Effect sacrificial = playingCharacter.getData().getEffect(EffectType.Sacrificial_Sword);
                    if (this.id.equals("skill_1") && sacrificial != null && sacrificial.status == 0) {
                        p.getPool().getPool().add(new Dice(playingCharacter.getElement()));
                        jeu.plt.updatePool(p, jeu);
                        sacrificial.status = 1;
                    }

                    // When the Crane Returned
                    if (p.conditions.getOrDefault(Condition.CRANE_EFFECT, false)
                            && id.contains("skill")) {
                        p.conditions.put(Condition.CRANE_EFFECT, false);
                        Character next = p.getNextCharacter();
                        if (next != null) p.switchFront(next, jeu);
                    }
                },
                () -> jeu.plt.finTour(jeu)
        );
    }

    public void animation(int dmg, DgtType typeEffectif, Character c, Player p, Jeu jeu, Runnable actionFin, Runnable apresAttaque) {
        Character playingCharacter = p.getFront();
        final double[] posEnd = c.getPos();
        double dX = posEnd[0] - playingCharacter.getPos()[0];
        double dY = posEnd[1] - playingCharacter.getPos()[1];

        playingCharacter.affichageInGame.setViewOrder(-1);
        playingCharacter.affichageInGame.getParent().setViewOrder(-1);
        PauseTransition pause = new PauseTransition(Duration.millis(500));

        ScaleTransition scale1 = new ScaleTransition(Duration.millis(500), playingCharacter.affichageInGame);
        TranslateTransition translate1 = new TranslateTransition(Duration.millis(500), playingCharacter.affichageInGame);
        RotateTransition rotate1 = new RotateTransition(Duration.millis(300), playingCharacter.affichageInGame);
        ParallelTransition parallel1 = new ParallelTransition(scale1, rotate1, translate1, pause);

        ScaleTransition scale2 = new ScaleTransition(Duration.millis(200), playingCharacter.affichageInGame);
        TranslateTransition translate2 = new TranslateTransition(Duration.millis(200), playingCharacter.affichageInGame);
        ParallelTransition parallel2 = new ParallelTransition(scale2, translate2);

        RotateTransition rotate3 = new RotateTransition(Duration.millis(100), playingCharacter.affichageInGame);
        TranslateTransition translate3 = new TranslateTransition(Duration.millis(100), playingCharacter.affichageInGame);
        ParallelTransition parallel3 = new ParallelTransition(translate3, rotate3);

        scale1.setToX(1.5);
        scale1.setToY(1.5);

        if (jeu.plt.isPlayer1(p)) {
            translate1.setToY(dY / 4);
            translate1.setToX(dX / 4);
            rotate1.setByAngle(Math.toDegrees(Math.atan2(dY, dX)) - 90);
        } else {
            translate1.setToY(-dY / 4);
            translate1.setToX(-dX / 4);
            rotate1.setByAngle(Math.toDegrees(Math.atan2(dY, dX)) + 90);
        }

        scale2.setToY(1);
        scale2.setToX(1);
        if (jeu.plt.isPlayer1(p)) {
            translate2.setToY(-dY * (5 / 4));
            translate2.setToX(-dX * (5 / 4));
        } else {
            translate2.setToY(dY * (5 / 4));
            translate2.setToX(dX * (5 / 4));
        }

        translate3.setToX(0);
        translate3.setToY(-15);
        rotate3.setByAngle(0);

        if (playingCharacter.getId() == CharacterList.GANYU && id.equals("atk_2")) {
            ActionManager animation = new ActionManager();
            animation.ajouterAction(fin -> {
                jeu.particleSystem.implosion(playingCharacter.getPos()[0], playingCharacter.getPos()[1], DgtType.getColor(dgtType), 200, 500);
                PauseTransition pauseTir = new PauseTransition(Duration.millis(700));
                pauseTir.setOnFinished(e -> {
                    fin.run();
                });
                pauseTir.play();
            });
            animation.ajouterAction(fin -> {
                jeu.particleSystem.shot(playingCharacter.getPos()[0], playingCharacter.getPos()[1], c.getPos()[0], c.getPos()[1], DgtType.getColor(dgtType), 5);
                PauseTransition pauseTir = new PauseTransition(Duration.millis(200));
                pauseTir.setOnFinished(e -> {
                    fin.run();
                });
                pauseTir.play();
            });
            animation.jouerProchaineAction(() -> {
                for (Character charac : jeu.plt.getOtherPlayer(p).getCharac())
                    jeu.particleSystem.eteincel(charac.getPos()[0], charac.getPos()[1], DgtType.getColor(dgtType), 100, 5, 6);
                c.setCurrentHp(c.getCurrentHp() - c.calculDmgReceived(dmg, typeEffectif, p, jeu));
                playingCharacter.declencherEffetsApresAction(p);
                jeu.plt.updateCharacPlayer(jeu.plt.getOtherPlayer(p), jeu, () -> {
                });
                // :white_check_mark: apresAttaque remplace plt.finTour(app)
                c.subirAttaqueAnimation(jeu, apresAttaque);
                PauseTransition pauseTir = new PauseTransition(Duration.millis(500));
                pauseTir.setOnFinished(e -> {
                    actionFin.run();
                });
                pauseTir.play();
            });
        }else {
            parallel1.setOnFinished(actionEvent -> parallel2.play());

            parallel2.setOnFinished(actionEvent -> {
                parallel3.play();
                jeu.particleSystem.eteincel(c.getPos()[0], c.getPos()[1], DgtType.getColor(typeEffectif), 100, 10, 5);
                c.setCurrentHp(c.getCurrentHp() - c.calculDmgReceived(dmg, typeEffectif, p, jeu));
                playingCharacter.declencherEffetsApresAction(p);
                jeu.plt.updateCharacPlayer(jeu.plt.getOtherPlayer(p), jeu, () -> {
                });
                // ✅ apresAttaque remplace plt.finTour(jeu)
                c.subirAttaqueAnimation(jeu, apresAttaque);
            });

            parallel3.setOnFinished(actionEvent -> actionFin.run());

            parallel1.play();
        }
    }

    //----------------------------------------------
    //             GETTER / SETTER
    //----------------------------------------------

    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getDescription() {
        return description;
    }
    public List<Cost> getCost() {
        return costs;
    }
    public DgtType getDgtType() {
        return dgtType;
    }
    public int getDmg() {
        return dmg;
    }
    public int getHeal() {
        return heal;
    }

    public void setId(String id) {
        this.id = id;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setCost(List<Cost> cost) {
        this.costs = cost;
    }
    public void setDgtType(DgtType dgtType) {
        this.dgtType = dgtType;
    }
    public void setHeal(int heal) {
        this.heal = heal;
    }
    public void setDmg(int dmg) {
        this.dmg = dmg;
    }
}