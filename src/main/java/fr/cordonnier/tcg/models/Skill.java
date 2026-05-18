package fr.cordonnier.tcg.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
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

    public VBox getDisplaySkill(App app,Player p, Character charac){
        // Affichage des costs
        HBox costDisplay = new HBox(1);
        List<Cost> coutEffectif = Cost.appliquerReduction(costs, p.getFront().getData().costReductions);
        for(Cost c: coutEffectif){
            costDisplay.getChildren().add(c.getCostDisplay(c.isReduit()));
        }
        costDisplay.setAlignment(Pos.CENTER);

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
        Player adversaire = app.plt.getOtherPlayer(p);
        res.setOnMouseClicked(event -> {
            if (p.playing && adversaire.getFront() != null) {

                // ✅ Bloqué si le front actif est Frozen
                if (p.getFront().isFrozen()) {
                    System.out.println("Skill bloqué : " + p.getFront().getName() + " est Frozen !");
                    return;
                }

                app.plt.resetActionVariables(app, app.plt.getPlayingPlayer());

                app.displayDiceSelector(p, coutEffectif, true, () -> {
                    p.getFront().getData().costReductions.forEach(cr -> {
                        if (cr.estDisponible()) cr.consommer();
                    });
                    Character targetCharacter = adversaire.getFront();
                    if (targetCharacter != null) this.lancerSkill(targetCharacter, p, app.plt, app);
                    else System.err.println("Error: No active character to attack.");
                });
            }
        });
        this.skillView = res;
        return this.skillView;
    }

    public void lancerSkill(Character charac, Player p, Plateau plt, App app) {
        Character playingCharacter = p.getFront();

        // Passif Ayaka — conversion PHYSICAL → CRYO si effet actif
        DgtType typeEffectif = this.dgtType;
        if (this.id.equals("atk_1")
                && playingCharacter.getData().getEffect(EffectType.Kamisato_Art_Senho) != null) {
            typeEffectif = DgtType.CRYO;
            playingCharacter.getData().listEffect
                    .removeIf(e -> e.getType() == EffectType.Kamisato_Art_Senho);
        }

        int dmg = this.dmg + playingCharacter.calculDmgBuff(typeEffectif, p, plt, app);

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

        app.skillSelected = null;
        plt.grid.applyCss();
        plt.grid.layout();

        final DgtType typeEffectifFinal = typeEffectif;
        this.animation(dmg, typeEffectifFinal, charac, p, plt, app,
                () -> {
                    // Ult Ayaka → Frostflake Seki no To
                    if (playingCharacter.getId() == CharacterList.KAMISATO_AYAKA
                            && this.id.equals("ult_1")) {
                        fr.cordonnier.tcg.models.cards.Card cardSeki = app.getCardByID(5002);
                        if (cardSeki != null) {
                            p.useCard(new fr.cordonnier.tcg.models.cards.Summons(
                                    cardSeki, 2, 2, DgtType.CRYO), plt, app, null);
                            plt.updateSumm(app, p);
                        } else System.err.println("Carte 5002 (Frostflake Seki no To) introuvable !");
                    }

                    // Skill Mona → Reflection
                    if (playingCharacter.getId() == CharacterList.MONA
                            && this.id.equals("skill_1")) {
                        fr.cordonnier.tcg.models.cards.Card cardReflection = app.getCardByID(5003);
                        if (cardReflection != null) {
                            p.useCard(new fr.cordonnier.tcg.models.cards.Summons(
                                    cardReflection, 1, 1, DgtType.HYDRO), plt, app, null);
                            plt.updateSumm(app, p);
                        } else System.err.println("Carte 5003 (Reflection) introuvable !");
                    }

                    // Ult Mona → Illusory Bubble
                    if (playingCharacter.getId() == CharacterList.MONA
                            && this.id.equals("ult_1")) {
                        playingCharacter.getData().listEffect.add(
                                new Effect(EffectType.Illusory_Bubble_Buff, 1, -1, 0, EffectTag.BUFF));
                        plt.updateCharac(app, () -> {});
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
                        plt.updateCharac(app, () -> {});
                    }

                    // ✅ Ganyu atk_2 — Frostflake Arrow : 2 PIERCING sur le banc adverse
                    if (playingCharacter.getId() == CharacterList.GANYU
                            && this.id.equals("atk_2")) {
                        for (Character c : plt.getOtherPlayer(p).getCharac()) {
                            if (c != null && c != charac && c.isAlive()) {
                                c.setCurrentHp(c.getCurrentHp() -
                                        c.calculDmgReceived(2, DgtType.PIERCING, p, plt, app));
                            }
                        }
                        plt.updateCharac(app, () -> {});
                    }

                    // ✅ Ganyu ult_1 — Celestial Shower : 1 PIERCING banc + Sacred Cryo Pearl
                    if (playingCharacter.getId() == CharacterList.GANYU
                            && this.id.equals("ult_1")) {
                        for (Character c : plt.getOtherPlayer(p).getCharac()) {
                            if (c != null && c != charac && c.isAlive()) {
                                c.setCurrentHp(c.getCurrentHp() -
                                        c.calculDmgReceived(1, DgtType.PIERCING, p, plt, app));
                            }
                        }
                        fr.cordonnier.tcg.models.cards.Card pearl = app.getCardByID(5004);
                        if (pearl != null) {
                            p.useCard(new fr.cordonnier.tcg.models.cards.Summons(
                                    pearl, 2, 1, DgtType.CRYO), plt, app, null);
                            plt.updateSumm(app, p);
                        } else System.err.println("Carte 5004 (Sacred Cryo Pearl) introuvable !");
                        plt.updateCharac(app, () -> {});
                    }

                    // Sacrificial Sword — 1 dé élémentaire après skill_1 (Once per Round)
                    Effect sacrificial = playingCharacter.getData().getEffect(EffectType.Sacrificial_Sword);
                    if (this.id.equals("skill_1") && sacrificial != null && sacrificial.status == 0) {
                        p.getPool().getPool().add(new Dice(playingCharacter.getElement()));
                        plt.updatePool(p, app);
                        sacrificial.status = 1;
                    }

                    // When the Crane Returned
                    if (p.conditions.getOrDefault(Condition.CRANE_EFFECT, false)
                            && id.contains("skill")) {
                        p.conditions.put(Condition.CRANE_EFFECT, false);
                        Character next = p.getNextCharacter();
                        if (next != null) p.switchFront(next, plt, app);
                    }
                },
                () -> plt.finTour(app)
        );
    }

    public void animation(int dmg, DgtType typeEffectif, Character c, Player p, Plateau plt, App app, Runnable actionFin, Runnable apresAttaque) {
        if (c.getId() == CharacterList.GANYU && id.equals("atk_2")) {
                    Character playingCharacter = p.getFront();
                    ActionManager animation =  new ActionManager();
                    animation.ajouterAction(fin->{
                        app.particleSystem.implosion(playingCharacter.getPos()[0], playingCharacter.getPos()[1], DgtType.getColor(dgtType), 200, 500);
                        PauseTransition pause = new PauseTransition(Duration.millis(700));
                        pause.setOnFinished(e -> {fin.run();});
                        pause.play();
                    });
                    animation.ajouterAction(fin->{
                        app.particleSystem.shot(playingCharacter.getPos()[0], playingCharacter.getPos()[1], c.getPos()[0], c.getPos()[1], DgtType.getColor(dgtType), 5);
                        PauseTransition pause = new PauseTransition(Duration.millis(200));
                        pause.setOnFinished(e -> {fin.run();});
                        pause.play();
                    });
                    animation.jouerProchaineAction(()->{
                        for (Character charac: app.plt.getOtherPlayer(p).getCharac()) app.particleSystem.eteincel(charac.getPos()[0], charac.getPos()[1], DgtType.getColor(dgtType), 100, 5, 6);
                        c.setCurrentHp(c.getCurrentHp() - c.calculDmgReceived(dmg, typeEffectif, p, plt, app));
                        playingCharacter.declencherEffetsApresAction(p, plt);
                        plt.updateCharacPlayer(plt.getOtherPlayer(p), app, () -> {
                        });
                        // ✅ apresAttaque remplace plt.finTour(app)
                        c.subirAttaqueAnimation(app, apresAttaque);
                        PauseTransition pause = new PauseTransition(Duration.millis(500));
                        pause.setOnFinished(e -> {actionFin.run();});
                        pause.play();
                    });
            }
        else {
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

            if (plt.isPlayer1(p)) {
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
            if (plt.isPlayer1(p)) {
                translate2.setToY(-dY * (5 / 4));
                translate2.setToX(-dX * (5 / 4));
            } else {
                translate2.setToY(dY * (5 / 4));
                translate2.setToX(dX * (5 / 4));
            }
            translate3.setToX(0);
            translate3.setToY(-15);
            rotate3.setByAngle(0);

            parallel1.setOnFinished(actionEvent -> parallel2.play());

            parallel2.setOnFinished(actionEvent -> {
                parallel3.play();
                app.particleSystem.eteincel(c.getPos()[0], c.getPos()[1], DgtType.getColor(typeEffectif), 100, 10, 5);
                c.setCurrentHp(c.getCurrentHp() - c.calculDmgReceived(dmg, typeEffectif, p, plt, app));
                playingCharacter.declencherEffetsApresAction(p, plt);
                plt.updateCharacPlayer(plt.getOtherPlayer(p), app, () -> {

                });
                // ✅ apresAttaque remplace plt.finTour(app)
                c.subirAttaqueAnimation(app, apresAttaque);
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
