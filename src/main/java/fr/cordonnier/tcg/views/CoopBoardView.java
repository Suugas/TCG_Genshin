package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import fr.cordonnier.tcg.views.*;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;

import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.Node;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class CoopBoardView extends BoardView{

    public String srcSablier;

    public CoopBoardView(Player p1, Player p2, GameEngine engine) {
        super(p1, p2);

        grid = new GridPane();
        grid.setAlignment(Pos.CENTER);

        //
        RowConstraints row1 = new RowConstraints();
        RowConstraints row2 = new RowConstraints();
        RowConstraints row3 = new RowConstraints();
        RowConstraints row4 = new RowConstraints();
        row1.setPercentHeight(20);
        row2.setPercentHeight(30);
        row3.setPercentHeight(30);
        row4.setPercentHeight(20);
        //
        ColumnConstraints col1 = new ColumnConstraints();
        ColumnConstraints col2 = new ColumnConstraints();
        ColumnConstraints col3 = new ColumnConstraints();
        ColumnConstraints col4 = new ColumnConstraints();
        ColumnConstraints col5 = new ColumnConstraints();
        col1.setPercentWidth(10);
        col5.setPercentWidth(5);
        col2.setPercentWidth(15);
        col3.setPercentWidth(50);
        col4.setPercentWidth(20);

        this.grid.getRowConstraints().addAll(row1, row2, row3, row4);
        this.grid.getColumnConstraints().addAll(col1, col2, col3, col4, col5);
        grid.setAlignment(Pos.CENTER);

        loadGride(engine);
    }

    public void loadGride(GameEngine engine) {
        Node mainPlatP1 = getMainPlat(listPlayers[0], engine);
        mainPlatP1.setRotate(180);
        Node sumP1 = getSummons(listPlayers[0], engine);
        sumP1.setRotate(180);
        Node characP1 = getCharacPlat(listPlayers[0], engine, () -> {});
        characP1.setId("Charac");
        characP1.setOpacity(0);
        characP1.setRotate(180);
        Node eventP1 = getSupport(listPlayers[0], engine);
        eventP1.setRotate(180);
        this.grid.add(mainPlatP1, 2, 0);     // 0 | X | X | X | 0
        this.grid.add(sumP1, 3, 1);                       // 0 | X | 0 | 0 | 0
        this.grid.add(characP1, 2, 1);                // 0 | 0 | X | 0 | 0
        this.grid.add(eventP1, 1, 1);                     // 0 | 0 | 0 | X | 0
        Node characP2 = getCharacPlat(listPlayers[1], engine, () -> {});
        characP2.setId("Charac");
        characP2.setOpacity(0);
        this.grid.add(getMainPlat(listPlayers[1], engine), 2, 3);
        this.grid.add(getSummons(listPlayers[1], engine), 3, 2);
        this.grid.add(characP2, 2, 2);
        this.grid.add(getSupport(listPlayers[1], engine), 1, 2);

        Random rand = new Random();
        ImageView piocheJ1 = new ImageView(ImageCache.getImage("/images/cards/pioche_" + rand.nextInt(1) + ".png"));
        ImageView piocheJ2 = new ImageView(ImageCache.getImage("/images/cards/pioche_" + rand.nextInt(1) + ".png"));
        piocheJ1.setFitHeight(250);
        piocheJ1.setPreserveRatio(true);
        piocheJ2.setFitHeight(250);
        piocheJ2.setPreserveRatio(true);

        GridPane.setValignment(piocheJ1, VPos.TOP);
        GridPane.setHalignment(piocheJ1, HPos.LEFT);
        GridPane.setValignment(piocheJ2, VPos.BOTTOM);
        GridPane.setHalignment(piocheJ2, HPos.LEFT);

        piocheJ1.setRotate(90);
        piocheJ2.setRotate(90);

        piocheJ1.setTranslateX(-60);
        piocheJ1.setTranslateY(-60);
        piocheJ2.setTranslateX(-60);
        piocheJ2.setTranslateY(60);

        piocheJ1.setId("PIOCHE_J1");
        piocheJ2.setId("PIOCHE_J2");

        srcSablier = "/images/sablier-0-0.png";
        updateSablier(engine);
        this.grid.add(piocheJ1, 0,1);
        this.grid.add(piocheJ2, 0,2);
    }

    //---------------------------------------------
    //                  UPDATE
    //---------------------------------------------

    public void updateMain(GameEngine engine){
        viderCase(2, 0); // On vide la colonne 1 !
        viderCase(2, 3);

        Node affichage = getMainPlat(listPlayers[0], engine);
        affichage.setRotate(180);

        // On replace en colonne 1, avec une largeur (colspan) de 3 !
        grid.add(affichage, 2, 0);
        grid.add(getMainPlat(listPlayers[1], engine), 2, 3);
    }

    public void updateMainP(GameEngine engine, Player p){
        boolean retourner = false;
        int x = 2, y; // x doit TOUJOURS Ãªtre 1

        if (p == listPlayers[0]) { y = 0; retourner = true; }
        else { y = 3; }

        viderCase(x, y);

        Node affichage;
        if (retourner){
            affichage = getMainPlat(listPlayers[0], engine);
            affichage.setRotate(180);
        } else {
            affichage = getMainPlat(listPlayers[1], engine);
        }

        // On ajoute avec le colspan de 3
        grid.add(affichage, x, y);
    }

    public void updateSablier(GameEngine engine){
        grid.getChildren().removeIf(node -> node.getId() == "Sablier");

        ImageView horsAction = new ImageView(ImageCache.getImage("/images/sandglass_off.png"));
        horsAction.setId("horsAction");
        ImageView fleche = new ImageView(ImageCache.getImage("/images/sandglass.png"));
        fleche.setId("action");
        ImageView _01 = new ImageView(ImageCache.getImage("/images/sandglass_0-1.png"));
        _01.setId("0-1");
        ImageView _10 = new ImageView(ImageCache.getImage("/images/sandglass_1-0.png"));
        _10.setId("1-0");
        StackPane sablier = new StackPane(horsAction, fleche, _01,_10);

        if (engine.gameState == 0) {
            horsAction.setOpacity(0);
            fleche.setOpacity(0);
            _01.setOpacity(0);
            _10.setOpacity(0);
        }else if (engine.gameState == 1){
            horsAction.setOpacity(0);
            fleche.setOpacity(1);
            if (engine.nextPlayer == listPlayers[0]) {
                _10.setOpacity(1);
                _01.setOpacity(0);
            }
            else if (engine.nextPlayer == listPlayers[1]) {
                _01.setOpacity(1);
                _10.setOpacity(0);
            }else {
                _01.setOpacity(0);
                _10.setOpacity(0);
            }
            if (isPlayer1(getPlayingPlayer())) fleche.setRotate(180);
            else if (getPlayingPlayer() == listPlayers[1]) fleche.setRotate(0);

        }else if(engine.gameState == 2) {
            horsAction.setOpacity(0);
            fleche.setOpacity(0);
            _01.setOpacity(0);
            _10.setOpacity(0);
        }


        sablier.setOnMouseClicked(new fr.cordonnier.tcg.controller.PlateauCoopMouseClickedController(engine, horsAction, fleche, _01, _10, this));

        sablier.setId("Sablier");
        this.sablier = sablier;
        grid.add(this.sablier, 0, 1, 1, 2);
    }

    public void updatePool(Player p, GameEngine engine){
        if (!isPlayer1(p)){
            viderCase(4,1);
            grid.add(getPool(p), 4, 1);
        }
    }

    public void updatePlat(GameEngine engine){

        // On update les skills
        for(Player p: listPlayers) {
            if (p.getFront() != null) p.getFront().displaySkillCharac(p, engine);
            updateMainP(engine, p);
            updateSupp(engine, p);
            updateSumm(engine, p);
        }


        updatePool(listPlayers[0], engine);
        updatePool(listPlayers[1], engine);
    }

    @Override
    public void updateDescription(Node description, Player p) {
        viderCase(1, 3);
        if (description != null) {
            grid.add(description, 1, 3);
        }
    }

    //---------------------------------------------
    //                  Disable
    //---------------------------------------------

    public void disablePlat(GameEngine engine){
        for (Node p: getElementCase(1, 1)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(1, 2)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(2, 0)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(2, 3)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(3, 0)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(3, 3)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(3, 1)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(3, 2)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(4, 1)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(4, 2)) {
            p.setVisible(false);
        }
    }

    public void disableCharac(GameEngine engine){
        for (Node p: getElementCase(2, 1)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(2, 2)) {
            p.setVisible(false);
        }
    }

    //-----------------------------------------------
    //-----------------------------------------------



    public void resetPlayer(GameEngine engine){
        for (Player p: listPlayers){
            updateMainP(engine, p);
            p.getFront();
            cardClicked = false;
            p.desacCard();

            if (engine.gameState != 0) {
                // SÃ©curitÃ© "dÃ©fensive" classique
                if (p.getFront() != null) {
                    p.getFront().displaySkillCharac(p, engine);
                }
            }
        }
    }

    // Dans PlateauLocal.java
    public void resetActionVariables(GameEngine engine, Player p) {
        // 1. On annule toutes les intentions d'attaque
        engine.atk = false;
        engine.skill = false;
        engine.ult = false;
        this.cardClicked = false;

        // 3. On rafraÃ®chit l'affichage des skills pour qu'ils redeviennent "dorÃ©s" (non sÃ©lectionnÃ©s)
        Player joueurActif = getPlayingPlayer();
        if (joueurActif != null && joueurActif.getFront() != null) {
            joueurActif.carteSelected = null;
            removeIndic3000(joueurActif);
            removeIndicWoodenSword(joueurActif);
            removeIndicQuickKnit(joueurActif);
            removeIndicEquipement(joueurActif);
            updateDescription(null, joueurActif);
        }
        removeIndicSummons();
    }

    //----------------------------------------------
    //           SUMMONS/SUPPORT/EQUIPEMENT
    //----------------------------------------------

    // Carte 3000
    public void displayIndic3000(Player p, GameEngine engine, EventCard c) {
        for (Summons s: p.getSum()) {
            // SETUP
            Region affichage = new Region();
            affichage.setId("INDIC_3000");
            affichage.setMaxSize(s.getAffichageZone().getWidth(), s.getAffichageZone().getHeight());
            affichage.setStyle(
                    "-fx-background-color: rgba(255, 215, 0, 0.3);" +
                            "-fx-border-color: gold;" +
                            "-fx-border-width: 3px;" +
                            "-fx-border-radius: 10px;" +
                            "-fx-background-radius: 5px;"
            );
            affichage.setCursor(Cursor.HAND);

            // ANIMATION
            FadeTransition clignotement = new FadeTransition(Duration.seconds(0.8), affichage);
            clignotement.setFromValue(0.2); // OpacitÃ© minimale
            clignotement.setToValue(0.9);   // OpacitÃ© maximale
            clignotement.setCycleCount(Timeline.INDEFINITE); // Tourne Ã  l'infini
            clignotement.setAutoReverse(true); // Fait l'aller-retour automatiquement
            clignotement.play();

            affichage.setOnMouseClicked(new fr.cordonnier.tcg.controller.PlateauCoopMouseClicked2Controller(p, c, engine, s, this));
            s.getAffichageZone().getChildren().add(affichage);
        }
    }

    public void removeIndic3000(Player p) {
        for (Summons s: p.getSum()) {
            s.getAffichageZone().getChildren().removeIf(node -> "INDIC_3000".equals(node.getId()));
        }
    }

    // Ã‰QUIPEMENT
    public void displayIndicEquipement(Player p, GameEngine engine, EquipementCard c) {
        for (Character charac: p.getCharac()) {
            if (charac.affichageInGame == null) continue;
            if (conditionEquipement(c, charac)) {
                // SETUP
                Region affichage = new Region();
                affichage.setId("INDIC_EQUIPEMENT");
                affichage.setMaxSize(p.getFront().affichageInGame.getWidth(), p.getFront().affichageInGame.getHeight());
                affichage.setStyle(
                        "-fx-background-color: rgba(255, 215, 0, 0.3);" +
                                "-fx-border-color: gold;" +
                                "-fx-border-width: 3px;" +
                                "-fx-border-radius: 10px;" +
                                "-fx-background-radius: 5px;"
                );
                affichage.setCursor(Cursor.HAND);

                // ANIMATION
                FadeTransition clignotement = new FadeTransition(Duration.seconds(0.8), affichage);
                clignotement.setFromValue(0.2); // OpacitÃ© minimale
                clignotement.setToValue(0.9);   // OpacitÃ© maximale
                clignotement.setCycleCount(Timeline.INDEFINITE); // Tourne Ã  l'infini
                clignotement.setAutoReverse(true); // Fait l'aller-retour automatiquement
                clignotement.play();

                affichage.setOnMouseClicked(new fr.cordonnier.tcg.controller.PlateauCoopMouseClicked3Controller(p, c, engine, charac, this));

                charac.affichageInGame.getChildren().add(affichage);
            }
        }
    }

    public void removeIndicEquipement(Player p) {
        for (Character charac: p.getCharac()) {
            if (charac.affichageInGame != null) {
                charac.affichageInGame.getChildren().removeIf(node -> "INDIC_EQUIPEMENT".equals(node.getId()));
            }
        }
    }

    public boolean conditionEquipement(EquipementCard c, Character charac) {
        System.out.println("Talent : " + charac.talent + " - Weapon : " + charac.weapon + " - Arte : " + charac.arte);

        // âœ… VÃ©rification de l'emplacement (avec -> pour Ã©viter le fall-through)
        switch (c.getType()) {
            case TALENT -> { if (charac.talent != null) return false; }
            case WEAPON -> { if (charac.weapon != null) return false; }
            case ARTEFACT -> { if (charac.arte != null) return false; }
        }

        // âœ… Cartes spÃ©cifiques Ã  un personnage
        if (!c.peutCibler(charac)) return false;
        if (c.getId() == 2008 && charac.id != CharacterList.MONA) return false;
        if (c.getId() == 2009 && charac.id != CharacterList.KAMISATO_AYAKA) return false;
        if (c.getId() == 2010 && !charac.arme.equalsIgnoreCase("sword")) return false;

        return true;
    }

    // SUMMONS ET SUPPORT
    public void displayIndicSummSupp(Player p, GameEngine engine, Card c) {
        // 1. Le conteneur visuel (Region est plus lÃ©ger qu'une VBox pour un simple fond)
        Region affichage = new Region();

        affichage.setId("INDIC_SUMMONS");

        // On force le rectangle Ã  prendre toute la case du GridPane
        affichage.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // Je te propose un style "brillant" (jaune dorÃ© semi-transparent) plutÃ´t que noir,
        // pour bien montrer que c'est une action positive !
        affichage.setStyle(
                "-fx-background-color: rgba(255, 215, 0, 0.3);" +
                        "-fx-border-color: gold;" +
                        "-fx-border-width: 3px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-background-radius: 5px;"
        );
        affichage.setCursor(Cursor.HAND);

        // 2. L'animation magique (FadeTransition)
        FadeTransition clignotement = new FadeTransition(Duration.seconds(0.8), affichage);
        clignotement.setFromValue(0.2); // OpacitÃ© minimale
        clignotement.setToValue(0.8);   // OpacitÃ© maximale
        clignotement.setCycleCount(Timeline.INDEFINITE); // Tourne Ã  l'infini
        clignotement.setAutoReverse(true); // Fait l'aller-retour automatiquement
        clignotement.play();

        // 3. L'action au clic
        affichage.setOnMouseClicked(new fr.cordonnier.tcg.controller.PlateauCoopMouseClicked4Controller(clignotement, c, p, engine));

        int x = (c instanceof Summons) ? 3 : 1;
        int y = (p == listPlayers[0]) ? 1 : 2;

        // Et on ajoute le rectangle sur le plateau !
        this.grid.add(affichage, x, y);
    }

    public void removeIndicSummons() {
        // On parcourt tous les Ã©lÃ©ments du plateau, et on supprime
        // celui (ou ceux) qui portent l'ID "INDIC_SUMMONS"
        this.grid.getChildren().removeIf(node -> "INDIC_SUMMONS".equals(node.getId()));
    }

    // WOODEN TOY SWORD â€” Heal sur personnage choisi
    public void displayIndicWoodenSword(Player p, GameEngine engine, EventCard c) {
        for (Character charac : p.getCharac()) {
            // On ne propose que les personnages vivants
            if (charac.pv <= 0) continue;

            // SETUP
            Region affichage = new Region();
            affichage.setId("INDIC_WOODEN_SWORD");
            affichage.setMaxSize(
                    charac.affichageInGame.getWidth(),
                    charac.affichageInGame.getHeight()
            );
            affichage.setStyle(
                    "-fx-background-color: rgba(255, 215, 0, 0.3);" +
                            "-fx-border-color: gold;" +
                            "-fx-border-width: 3px;" +
                            "-fx-border-radius: 10px;" +
                            "-fx-background-radius: 5px;"
            );
            affichage.setCursor(Cursor.HAND);

            // ANIMATION clignotante
            FadeTransition clignotement = new FadeTransition(Duration.seconds(0.8), affichage);
            clignotement.setFromValue(0.2);
            clignotement.setToValue(0.9);
            clignotement.setCycleCount(Timeline.INDEFINITE);
            clignotement.setAutoReverse(true);
            clignotement.play();

            affichage.setOnMouseClicked(new fr.cordonnier.tcg.controller.PlateauCoopMouseClicked5Controller(p, c, engine, charac, this));

            charac.affichageInGame.getChildren().add(affichage);
        }
    }

    public void removeIndicWoodenSword(Player p) {
        for (Character charac : p.getCharac()) {
            if (charac.affichageInGame != null) {
                charac.affichageInGame.getChildren().removeIf(node -> "INDIC_WOODEN_SWORD".equals(node.getId()));
            }
        }
    }

    // QUICK KNIT
    public void displayIndicQuickKnit(Player p, GameEngine engine, EventCard c) {
        for (Summons s : p.getSum()) {
            Region affichage = new Region();
            affichage.setId("INDIC_QUICK_KNIT");
            affichage.setMaxSize(s.getAffichageZone().getWidth(), s.getAffichageZone().getHeight());
            affichage.setStyle(
                    "-fx-background-color: rgba(255, 215, 0, 0.3);" +
                            "-fx-border-color: gold;" +
                            "-fx-border-width: 3px;" +
                            "-fx-border-radius: 10px;" +
                            "-fx-background-radius: 5px;"
            );
            affichage.setCursor(Cursor.HAND);

            FadeTransition clignotement = new FadeTransition(Duration.seconds(0.8), affichage);
            clignotement.setFromValue(0.2);
            clignotement.setToValue(0.9);
            clignotement.setCycleCount(Timeline.INDEFINITE);
            clignotement.setAutoReverse(true);
            clignotement.play();

            affichage.setOnMouseClicked(new fr.cordonnier.tcg.controller.PlateauCoopMouseClicked6Controller(p, c, engine, s, this));

            s.getAffichageZone().getChildren().add(affichage);
        }
    }

    public void removeIndicQuickKnit(Player p) {
        for (Summons s : p.getSum()) {
            s.getAffichageZone().getChildren()
                    .removeIf(node -> "INDIC_QUICK_KNIT".equals(node.getId()));
        }
    }

    //----------------------------------------------
    //              GETTER / SETTER
    //----------------------------------------------

    public boolean isPlayer1(Player p){
        return p == listPlayers[0];
    }

    public FlowPane getSupport(Player p, GameEngine engine) {
        FlowPane flow = new FlowPane();

        flow.setHgap(20);
        flow.setVgap(20);
        flow.setPrefWrapLength(100);
        flow.setAlignment(Pos.CENTER);
        if (!p.getPlateau()[0].isEmpty()) {
            for (Card c : p.getPlateau()[0]) flow.getChildren().add(new SupportZoneCardView((SupportCard)c));
            return flow;
        }
        Region placeholder = new Region();
        placeholder.setMaxSize(150, 150);
        placeholder.setStyle("-fx-background-color: gray; -fx-border-color: red;");
        flow.getChildren().add(placeholder);
        return flow;
    }

    public FlowPane getSummons(Player p, GameEngine engine) {
        FlowPane flow = new SummonZoneView();
        if (!p.getPlateau()[1].isEmpty()) {
            for (Card c : p.getPlateau()[1]) flow.getChildren().add(new SummonZoneCardView((Summons)c));
            return flow;
        }
        Region placeholder = new Region();
        placeholder.setPrefSize(150, 200);
        placeholder.setStyle("-fx-background-color: gray; -fx-border-color: red;");
        flow.getChildren().add(placeholder);
        return flow;
    }

    public HBox getCharacPlat(Player p, GameEngine engine, Runnable actionSuivante) {
        HBox hB = new CharacterZoneView();


        // On ajoute les personnages s'ils existent
        for (Character c : p.getCharac()) {
            if (c != null) {
                Node affichage = new CharacterView(c, p, engine, actionSuivante);
                if (c.front) {
                    affichage.setTranslateY(-30);
                }
                hB.getChildren().add(affichage);
            }
        }

        // CONDITION : Si aucun personnage n'a Ã©tÃ© ajoutÃ© (HBox vide), on met le placeholder
        if (hB.getChildren().isEmpty()) {
            Region placeholder = new Region();
            placeholder.setPrefSize(150, 200);
            placeholder.setStyle("-fx-background-color: gray; -fx-border-color: red;");
            hB.getChildren().add(placeholder);
        }

        // Un SEUL return Ã  la toute fin de la mÃ©thode
        return hB;
    }

    public HBox getMainPlat(Player p, GameEngine engine) {
        if (!isPlayer1(p))
        {
            HBox hB = new HandView();
            double positionOrigine;
            if (p == listPlayers[0]) positionOrigine = 20 - 136.8;
            else positionOrigine = -20 + 136.8;
            hB.setTranslateY(positionOrigine);

            double offsetVersLaDroite = grid.getWidth() * 0.10;
            int skillPlayer = p.skillState;

            Timeline entring = new Timeline(new KeyFrame(Duration.millis(50),
                    new KeyValue(hB.spacingProperty(), -7.8 * p.getMain().size() + 31.4),
                    new KeyValue(hB.translateYProperty(), 0),
                    new KeyValue(hB.translateXProperty(), offsetVersLaDroite)
            ));
            Timeline exiting = new Timeline(new KeyFrame(Duration.millis(50),
                    new KeyValue(hB.spacingProperty(), -80),
                    new KeyValue(hB.translateYProperty(), positionOrigine),
                    new KeyValue(hB.translateXProperty(), 0)
            ));

            hB.setPickOnBounds(false);
            if (!p.getMain().isEmpty()) {
                hB.setOnMouseEntered(new fr.cordonnier.tcg.controller.PlateauCoopMouseEnteredController(exiting, entring, p, engine));
                hB.setOnMouseExited(new fr.cordonnier.tcg.controller.PlateauCoopMouseExitedController(entring, exiting, p, engine));


                for (Card c : p.getMain()) {
                    Node affichage = new CardView(c, p, engine);
                    if (affichage != null) {
                        hB.getChildren().add(affichage);
                    } else {
                        System.out.println("pas d'affichage");
                    }
                }
                return hB;
            } else {
                Region placeholder = new Region();
                placeholder.setPrefSize(150, 200);
                placeholder.setStyle("-fx-background-color: gray; -fx-border-color: red;");
                hB.getChildren().add(placeholder);
                return hB;
            }
        }else {
            HBox hB = new OpponentHandView();

            if (!p.getMain().isEmpty()) {
                for (Card c : p.getMain()) {
                    Node affichage = new CardBackView();
                    if (affichage != null) {
                        hB.getChildren().add(affichage);
                    } else {
                        System.out.println("pas d'affichage");
                    }
                }
                return hB;
            } else {
                Region placeholder = new Region();
                placeholder.setPrefSize(150, 200);
                placeholder.setStyle("-fx-background-color: gray; -fx-border-color: red;");
                hB.getChildren().add(placeholder);
                return hB;
            }
        }
    }

    public static Node getPool(Player p) {
        return new DicePoolView(p.getPool());
    }

    public GridPane getGrid() {
        return this.grid;
    }

    public Player getOtherPlayer(Player p){
        if (p == listPlayers[0]) return listPlayers[1];
        return listPlayers[0];
    }

    // #####################################

    public void deleteElementSauf(Node node, Player p){
        int x,y;
        if (p == listPlayers[0]) {
            x = 2;
            y = 0;
        } else {
            x = 2;
            y = 3;
        }
        for (Node n: getElementCase(x, y)){
            if (n != node){
                deleteElementCase(n, x, y);
            }
        }
    }

    public void viderCase(int col, int row) {
        grid.getChildren().removeIf(node -> {
            // On rÃ©cupÃ¨re la position de l'Ã©lÃ©ment (0 par dÃ©faut si non dÃ©fini)
            Integer nodeCol = GridPane.getColumnIndex(node);
            Integer nodeRow = GridPane.getRowIndex(node);

            int c = (nodeCol == null) ? 0 : nodeCol;
            int r = (nodeRow == null) ? 0 : nodeRow;

            return c == col && r == row;
        });
    }

    public List<Node> getElementCase(int x, int y) {
        List<Node> res = new ArrayList<>();
        // On parcourt tous les Ã©lÃ©ments prÃ©sents sur le plateau
        for (Node node : grid.getChildren()) {
            // On rÃ©cupÃ¨re la colonne (x) et la ligne (y)
            Integer nodeCol = GridPane.getColumnIndex(node);
            Integer nodeRow = GridPane.getRowIndex(node);

            // SÃ©curitÃ© : si JavaFX renvoie null, c'est que l'Ã©lÃ©ment est en 0
            int c = (nodeCol == null) ? 0 : nodeCol;
            int r = (nodeRow == null) ? 0 : nodeRow;

            // Si les coordonnÃ©es correspondent, on renvoie l'Ã©lÃ©ment
            if (c == x && r == y) {
                res.add(node);
            }
        }
        // Si la boucle se termine sans rien trouver, la case est vide
        return res;
    }

    public void deleteElementCase(Node n, int col, int row) {
        grid.getChildren().removeIf(node -> {
            // On rÃ©cupÃ¨re la position de l'Ã©lÃ©ment (0 par dÃ©faut si non dÃ©fini)
            Integer nodeCol = GridPane.getColumnIndex(node);
            Integer nodeRow = GridPane.getRowIndex(node);

            int c = (nodeCol == null) ? 0 : nodeCol;
            int r = (nodeRow == null) ? 0 : nodeRow;

            return c == col && r == row && node == n;
        });
    }

    public Player getPlayingPlayer(){
        for(Player p: listPlayers) if(p.playing) return p;
        return null;
    }

    public static double[] getPos(Node n){
        Bounds positionGlobale = n.localToScene(n.getBoundsInLocal());

        double x = positionGlobale.getMinX();
        double y = positionGlobale.getMinY();

        double centreX = positionGlobale.getMinX() + (positionGlobale.getWidth() / 2);
        double centreY = positionGlobale.getMinY() + (positionGlobale.getHeight() / 2);
        double[] res = {centreX, centreY};

        return res;
    }

}