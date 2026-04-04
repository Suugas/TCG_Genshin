package fr.cordonnier.tcg.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.awt.*;
import java.util.*;
import java.util.List;

public class CharacterData {
    private int stackUlt, currentHp;
    private DgtType atkDgtType, skillDgtType, ultDgtType;
    private List<Cost> costAtk, costSkill, costUlt;
    @JsonIgnore
    public List<Effect> listEffect = new ArrayList<>();
    @JsonIgnore
    private boolean inFront;
    @JsonIgnore
    public Set<Element> elementApplied = new HashSet<>();
    @JsonIgnore
    public HBox hBEleAppl;
    @JsonIgnore
    public FlowPane boiteEffect;
    @JsonIgnore
    public EquipementCard weapon, arte, talent;


    public CharacterData() {
        this.stackUlt = 0;
    }

    public CharacterData(CharacterData other) {
        this.inFront = false;
        this.currentHp = other.currentHp;
        this.atkDgtType = other.atkDgtType;
        this.skillDgtType = other.skillDgtType;
        this.ultDgtType = other.ultDgtType;

        this.costAtk = other.costAtk != null ? new ArrayList<>(other.costAtk) : new ArrayList<>();
        this.costSkill = other.costSkill != null ? new ArrayList<>(other.costSkill) : new ArrayList<>();
        this.costUlt = other.costUlt != null ? new ArrayList<>(other.costUlt) : new ArrayList<>();

        this.stackUlt = 0;
    }

    public void retirerElement(Element e){
        elementApplied.remove(e);
    }

    public void affichageElementApplied(){
        hBEleAppl = new HBox(3);
        if (elementApplied.contains(Element.PYRO)) hBEleAppl.getChildren().add(Element.PYRO.getVisul());
        if (elementApplied.contains(Element.HYDRO)) hBEleAppl.getChildren().add(Element.HYDRO.getVisul());
        if (elementApplied.contains(Element.ANEMO)) hBEleAppl.getChildren().add(Element.ANEMO.getVisul());
        if (elementApplied.contains(Element.ELECTRO)) hBEleAppl.getChildren().add(Element.ELECTRO.getVisul());
        if (elementApplied.contains(Element.DENDRO)) hBEleAppl.getChildren().add(Element.DENDRO.getVisul());
        if (elementApplied.contains(Element.CRYO)) hBEleAppl.getChildren().add(Element.CRYO.getVisul());
        if (elementApplied.contains(Element.GEO)) hBEleAppl.getChildren().add(Element.GEO.getVisul());
    }

    public FlowPane affichageEffect(){

        boiteEffect = new FlowPane();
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

    public void apply(DgtType type){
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

    public static void heal(Character c, int x){
        if (c.getData().getCurrentHp() + x <= c.getMaxHp()) c.setCurrentHp(c.getCurrentHp() + x);
        else c.setCurrentHp(c.getMaxHp());
    }

    //----------------------------------------------
    //             GETTER / SETTER
    //----------------------------------------------

    public Effect getEffect(EffectType type){
        for (Effect e: listEffect) if(e.getType().equals(type)) return e;
        return null;
    }

    @JsonIgnore
    public VBox getDisplayBadge(){

        // 1. Le badge des PV
        Label hpLabel = new Label(String.valueOf(this.getCurrentHp()));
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

    @JsonIgnore
    public VBox getDisplayStackUlt(){
        int nbStacks = getCostUlt().getLast().getQte();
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
            if (this.stackUlt >= i) {
                stack.getChildren().add(star);
            }
            stack.setAlignment(Pos.CENTER);
            res.getChildren().add(stack);
        }
        res.setAlignment(Pos.TOP_LEFT);
        res.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        return res;
    }

    public int  getStackUlt(){
        return stackUlt;
    }

    public int getCurrentHp(){
        return currentHp;
    }

    public boolean getFront(){ return inFront;}

    public void setStackUlt(int stacks){
        stackUlt = stacks;
    }

    public void setCurrentHp(int hp){
        currentHp = hp;
    }

    public void setInFront(boolean b){inFront = b;};

    public DgtType getAtkDgtType() {
        return atkDgtType;
    }

    public DgtType getSkillDgtType() {
        return skillDgtType;
    }

    public DgtType getUltDgtType() {
        return ultDgtType;
    }

    public List<Cost> getCostAtk() {
        return costAtk;
    }

    public void setCostAtk(List<Cost> coutAtk) {
        this.costAtk = coutAtk;
    }

    public List<Cost> getCostSkill() {
        return costSkill;
    }

    public void setCostSkill(List<Cost> coutSkill) {
        this.costSkill = coutSkill;
    }

    public List<Cost> getCostUlt() {
        return costUlt;
    }

    public void setCostUlt(List<Cost> coutUlt) {
        this.costUlt = coutUlt;
    }

    public boolean isDead(){
        return (currentHp <= 0);
    }

    //----------------------------------------------
    //                  toString
    //----------------------------------------------
    @Override
    public String toString(){
        return ("STACK D'ULT : " + getStackUlt() + " - PV : " + getCurrentHp());
    }

}
