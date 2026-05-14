package fr.cordonnier.tcg.models;

import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.App;

import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.Node;
import javafx.util.Duration;

import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class Plateau {

    public Player[] listPlayers = new Player[2];
    public GridPane grid;
    public String srcSablier;
    public boolean cardClicked;
    public static int actuEffect = 0;
    public StackPane sablier;

    public Plateau() {
    }

    public Plateau(Player p1, Player p2, App app) {
        listPlayers[0] = p1;
        listPlayers[1] = p2;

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

        loadGride(app);
    }

    public void loadGride(App app) {
        Node mainPlatP1 = getMainPlat(listPlayers[0], app);
        mainPlatP1.setRotate(180);
        Node sumP1 = getSummons(listPlayers[0], app);
        sumP1.setRotate(180);
        Node characP1 = getCharacPlat(listPlayers[0],app, () -> {});
        characP1.setId("Charac");
        characP1.setOpacity(0);
        characP1.setRotate(180);
        Node eventP1 = getSupport(listPlayers[0], app);
        eventP1.setRotate(180);
        this.grid.add(mainPlatP1, 2, 0);     // 0 | X | X | X | 0
        this.grid.add(sumP1, 3, 1);                       // 0 | X | 0 | 0 | 0
        this.grid.add(characP1, 2, 1);                // 0 | 0 | X | 0 | 0
        this.grid.add(eventP1, 1, 1);                     // 0 | 0 | 0 | X | 0
        Node characP2 = getCharacPlat(listPlayers[1], app, () -> {});
        characP2.setId("Charac");
        characP2.setOpacity(0);
        this.grid.add(getMainPlat(listPlayers[1], app), 2, 3);
        this.grid.add(getSummons(listPlayers[1], app), 3, 2);
        this.grid.add(characP2, 2, 2);
        this.grid.add(getSupport(listPlayers[1], app), 1, 2);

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
        updateSablier(app);
        this.grid.add(piocheJ1, 0,1);
        this.grid.add(piocheJ2, 0,2);
    }

    //---------------------------------------------
    //                  UPDATE
    //---------------------------------------------

    public void updateCharac(App app, Runnable actionSuivante){
        viderCase(2, 1);
        viderCase(2, 2);

        for(Player p: listPlayers) if (p.getFront() != null) p.getFront().displaySkillCharac(p, this, app);

        Node affichage = getCharacPlat(listPlayers[0], app, actionSuivante);
        affichage.setRotate(180);
        grid.add(affichage, 2, 1);
        grid.add(getCharacPlat(listPlayers[1], app, actionSuivante), 2, 2);
    }

    public void updateCharacPlayer(Player p, App app, Runnable actionSuivante){
        if (isPlayer1(p)){
            viderCase(2, 1);

            if (p.getFront() != null) p.getFront().displaySkillCharac(p, this, app);

            Node affichage = getCharacPlat(listPlayers[0], app, actionSuivante);
            affichage.setRotate(180);
            grid.add(affichage, 2, 1);
        }else {
            viderCase(2, 2);

            if (p.getFront() != null) p.getFront().displaySkillCharac(p, this, app);

            grid.add(getCharacPlat(listPlayers[1], app, actionSuivante), 2, 2);
        }
    }

    public void updateMain(App app){
        viderCase(2, 0); // On vide la colonne 1 !
        viderCase(2, 3);

        Node affichage = getMainPlat(listPlayers[0], app);
        affichage.setRotate(180);

        // On replace en colonne 1, avec une largeur (colspan) de 3 !
        grid.add(affichage, 2, 0);
        grid.add(getMainPlat(listPlayers[1], app), 2, 3);
    }

    public void updateMainP(App app, Player p){
        boolean retourner = false;
        int x = 2, y; // x doit TOUJOURS être 1

        if (p == listPlayers[0]) { y = 0; retourner = true; }
        else { y = 3; }

        viderCase(x, y);

        Node affichage;
        if (retourner){
            affichage = getMainPlat(listPlayers[0], app);
            affichage.setRotate(180);
        } else {
            affichage = getMainPlat(listPlayers[1], app);
        }

        // On ajoute avec le colspan de 3
        grid.add(affichage, x, y);
    }

    public void updateSumm(App app, Player p){
        boolean retourner = false;
        int x = 3, y; // x doit TOUJOURS être 1

        if (p == listPlayers[0]) { y = 1; retourner = true; }
        else { y = 2; }

        viderCase(x, y);

        Node affichage;
        if (retourner){
            affichage = getSummons(listPlayers[0], app);
            affichage.setRotate(180);
        } else {
            affichage = getSummons(listPlayers[1], app);
        }

        // On ajoute avec le colspan de 3
        grid.add(affichage, x, y);
    }

    public void updateSupp(App app, Player p){
        boolean retourner = false;
        int x = 1, y; // x doit TOUJOURS être 1

        if (p == listPlayers[0]) { y = 1; retourner = true; }
        else { y = 2; }

        viderCase(x, y);

        Node affichage;
        if (retourner){
            affichage = getSupport(listPlayers[0], app);
            affichage.setRotate(180);
        } else {
            affichage = getSupport(listPlayers[1], app);
        }

        // On ajoute avec le colspan de 3
        grid.add(affichage, x, y);
    }

    public void updateMainWithoutCard(Card c, Player p, App app){
        boolean retourner = false;
        int x,y;
        Player pl;
        Node affichage;
        if (p == listPlayers[0]) {
            x = 2;
            y = 0;
            affichage = getMainPlat(listPlayers[0], app);
            affichage.setRotate(180);
        }
        else {
            x = 2;
            y = 3;
            affichage = getMainPlat(listPlayers[1], app);
        }
        viderCase(x, y);

        grid.add(affichage, x, y);

    }

    public void updateSablier(App app){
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

        if (app.gameState == 0) {
            horsAction.setOpacity(0);
            fleche.setOpacity(0);
            _01.setOpacity(0);
            _10.setOpacity(0);
        }else if (app.gameState == 1){
            horsAction.setOpacity(0);
            fleche.setOpacity(1);
            if (app.nextPlayer == listPlayers[0]) {
                _10.setOpacity(1);
                _01.setOpacity(0);
            }
            else if (app.nextPlayer == listPlayers[1]) {
                _01.setOpacity(1);
                _10.setOpacity(0);
            }else {
                _01.setOpacity(0);
                _10.setOpacity(0);
            }
            if (isPlayer1(getPlayingPlayer())) fleche.setRotate(180);
            else if (getPlayingPlayer() == listPlayers[1]) fleche.setRotate(0);

        }else if(app.gameState == 2) {
            horsAction.setOpacity(0);
            fleche.setOpacity(0);
            _01.setOpacity(0);
            _10.setOpacity(0);
        }

        ActionManager manager = new ActionManager();

        sablier.setOnMouseClicked(event ->{
            if (app.gameState == 1 && !app.entre2Tour) {
                app.entre2Tour = true;

                Player joueurActif = getPlayingPlayer();

                resetActionVariables(app, joueurActif);
                resetPlayer(app);

                if (joueurActif == null) {
                    app.entre2Tour = false;
                    return; // Si personne ne joue, on annule tout
                }

                if (listPlayers[0].playing) {
                    manager.ajouterAction(fin -> {
                        PauseTransition pause = new PauseTransition(Duration.seconds(Announcer.getAnnouncer(Announcer.ENDING_ROUND, app, listPlayers[0])));
                        pause.setOnFinished(e -> {
                            fin.run();
                        });
                        pause.play();
                    });
                    manager.jouerProchaineAction(() -> {
                        fleche.setRotate(180);
                        finTour(app);
                        if (app.nextPlayer == null) {
                            app.nextPlayer = listPlayers[0];
                        }
                        else {
                            app.gameState = 2;
                            app.lancerPhaseFin();
                        }
                    });
                } else {
                    manager.ajouterAction(end -> {
                        PauseTransition pause = new PauseTransition(Duration.seconds(Announcer.getAnnouncer(Announcer.ENDING_ROUND, app, listPlayers[1])));
                        pause.setOnFinished(e -> {
                            end.run();
                        });
                        pause.play();
                    });
                    manager.jouerProchaineAction(() -> {
                        finTour(app);
                        if (app.nextPlayer == null) {
                            app.nextPlayer = listPlayers[1];
                        }else {
                            app.gameState = 2;
                            app.lancerPhaseFin();
                        }
                    });
                }
            }
            else if(app.gameState == 2){
                horsAction.setOpacity(1);
                fleche.setOpacity(0);
                _01.setOpacity(0);
                _10.setOpacity(0);
            }
        });

        sablier.setId("Sablier");
        this.sablier = sablier;
        grid.add(this.sablier, 0, 1, 1, 2);
    }

    public void updatePool(Player p, App app){
        if (p == listPlayers[0]){
            viderCase(4,1);
            Node aff = getPool(p);
            aff.setRotate(180);
            grid.add(aff, 4, 1);
        }else{
            viderCase(4,2);
            grid.add(getPool(p), 4, 2);
        }
    }

    public void updatePlat(App app){

        // On update les skills
        for(Player p: listPlayers) {
            if (p.getFront() != null) p.getFront().displaySkillCharac(p, this, app);
            updateMainP(app, p);
            updateSupp(app, p);
            updateSumm(app, p);
        }


        updatePool(listPlayers[0], app);
        updatePool(listPlayers[1], app);
    }

    //---------------------------------------------
    //                  Disable
    //---------------------------------------------

    public void disablePlat(App app){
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

    public void disableCharac(App app){
        for (Node p: getElementCase(2, 1)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(2, 2)) {
            p.setVisible(false);
        }
    }

    //-----------------------------------------------
    //-----------------------------------------------

    public void finTour(App app){
        System.out.println("--- FIN DE TOUR ---");
        app.gameWindow.getChildren().removeIf(node -> "selectDice".equals(node.getId()));

        Player joueurActuel = getPlayingPlayer();
        joueurActuel.finTour(this, app);

        // 1. SÉCURITÉ : Si la partie est finie (équipe décimée), on arrête tout de suite
        if (app.testFin()) return;

        // 2. IDENTIFICATION DU PROCHAIN JOUEUR
        RotateTransition flecheRotation = new RotateTransition(Duration.seconds(0.5), this.sablier.getChildren().get(1));
        Player prochainJoueur;
        if (getOtherPlayer(joueurActuel) == app.nextPlayer) {
            prochainJoueur = joueurActuel;
        } else {
            prochainJoueur = getOtherPlayer(joueurActuel);
            flecheRotation.setByAngle(180);
        }

        // On bloque immédiatement le joueur qui vient de terminer
        joueurActuel.skillState = 0;
        joueurActuel.playing = false;
        updateCharac(app, () -> {});
        resetPlayer(app);

        // ==========================================
        // 🌟 FILE D'ATTENTE DES ACTIONS (ActionManager)
        // ==========================================
        ActionManager actions = new ActionManager();

        // 🎬 ÉTAPE 1 : Joueur actuel mort ?
        actions.ajouterAction(fin -> {
            if (joueurActuel.getFront() != null && !joueurActuel.getFront().isAlive()) {
                app.displayCharacterSelector(joueurActuel, fin);
            } else {
                fin.run();
            }
        });

        // 🎬 ÉTAPE 2 : Adversaire mort ? (même s'il a déjà passé son tour)
        actions.ajouterAction(fin -> {
            Player adversaire = getOtherPlayer(joueurActuel);
            if (adversaire.getFront() != null && !adversaire.getFront().isAlive()) {
                app.displayCharacterSelector(adversaire, fin);
            } else {
                fin.run();
            }
        });

        // 🎬 ÉTAPE 3 : Animations du Sablier et Annonceur ("Your Turn")
        actions.ajouterAction(fin -> {
            int duree = 2;
            if (app.nextPlayer == null) {
                duree = Announcer.getAnnouncer(Announcer.TURN, app, prochainJoueur);
            }

            // On tourne la flèche
            flecheRotation.play();

            PauseTransition pauseSablier = new PauseTransition(Duration.seconds(0.5));
            pauseSablier.setOnFinished(event -> updateSablier(app));
            pauseSablier.play();

            // On attend que l'annonce ("Your Turn") disparaisse avant de rendre la main
            PauseTransition pauseAnnonce = new PauseTransition(Duration.seconds(duree));
            pauseAnnonce.setOnFinished(event -> fin.run());
            pauseAnnonce.play();
        });

        // 🎬 ÉTAPE 4 : Rendre le contrôle au prochain joueur
        actions.jouerProchaineAction(() -> {
            prochainJoueur.playing = true;
            prochainJoueur.skillState = 1;

            app.entre2Tour = false;

            updateCharac(app, () -> {});
            updateMain(app);
        });
    }

    public void resetPlayer(App app){
        for (Player p: listPlayers){
            updateMainP(app, p);
            p.getFront();
            cardClicked = false;
            p.desacCard();

            if (app.gameState != 0) {
                // Sécurité "défensive" classique
                if (p.getFront() != null) {
                    p.getFront().displaySkillCharac(p, this, app);
                }
            }
        }
    }

    // Dans Plateau.java
    public void resetActionVariables(App app, Player p) {
        // 1. On annule toutes les intentions d'attaque
        app.atk = false;
        app.skill = false;
        app.ult = false;
        this.cardClicked = false;

        // 3. On rafraîchit l'affichage des skills pour qu'ils redeviennent "dorés" (non sélectionnés)
        Player joueurActif = getPlayingPlayer();
        if (joueurActif != null && joueurActif.getFront() != null) {
            joueurActif.carteSelected = null;
            removeIndic3000(joueurActif);
            removeIndicWoodenSword(joueurActif);
            removeIndicQuickKnit(joueurActif);
        }
        removeIndicSummons();
    }

    //----------------------------------------------
    //           SUMMONS/SUPPORT/EQUIPEMENT
    //----------------------------------------------

    // Carte 3000
    public void displayIndic3000(Player p, App app, EventCard c) {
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
            clignotement.setFromValue(0.2); // Opacité minimale
            clignotement.setToValue(0.9);   // Opacité maximale
            clignotement.setCycleCount(Timeline.INDEFINITE); // Tourne à l'infini
            clignotement.setAutoReverse(true); // Fait l'aller-retour automatiquement
            clignotement.play();

            affichage.setOnMouseClicked(event -> {
                // TRÈS IMPORTANT : On arrête l'animation pour libérer la mémoire
                removeIndic3000(p);
                System.out.println("Carte d'invocation cliquée : On joue " + c.getName());
                c.executerCarte(p, this, app, s);
                event.consume();
            });
            s.getAffichageZone().getChildren().add(affichage);
        }
    }

    public void removeIndic3000(Player p) {
        for (Summons s: p.getSum()) {
            s.getAffichageZone().getChildren().removeIf(node -> "INDIC_3000".equals(node.getId()));
        }
    }

    // ÉQUIPEMENT
    public void displayIndicEquipement(Player p, App app, EquipementCard c) {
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
                clignotement.setFromValue(0.2); // Opacité minimale
                clignotement.setToValue(0.9);   // Opacité maximale
                clignotement.setCycleCount(Timeline.INDEFINITE); // Tourne à l'infini
                clignotement.setAutoReverse(true); // Fait l'aller-retour automatiquement
                clignotement.play();

                affichage.setOnMouseClicked(event -> {
                    // TRÈS IMPORTANT : On arrête l'animation pour libérer la mémoire
                    removeIndicEquipement(p);
                    System.out.println("Zone d'invocation cliquée : On joue " + c.getName());
                    c.executerCarte(p, this, app, charac);
                    event.consume();
                });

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
        System.out.println("Talent : " + charac.getData().talent + " - Weapon : " + charac.getData().weapon + " - Arte : " + charac.getData().arte);

        // ✅ Vérification de l'emplacement (avec -> pour éviter le fall-through)
        switch (c.getType()) {
            case TALENT -> { if (charac.getData().talent != null) return false; }
            case WEAPON -> { if (charac.getData().weapon != null) return false; }
            case ARTEFACT -> { if (charac.getData().arte != null) return false; }
        }

        // ✅ Cartes spécifiques à un personnage
        if (c.getId() == 2008 && charac.getId() != CharacterList.MONA) return false;
        if (c.getId() == 2009 && charac.getId() != CharacterList.KAMISATO_AYAKA) return false;
        if (c.getId() == 2010 && !charac.getArme().equalsIgnoreCase("sword")) return false;

        return true;
    }

    // SUMMONS ET SUPPORT
    public void displayIndicSummSupp(Player p, App app, Card c) {
        // 1. Le conteneur visuel (Region est plus léger qu'une VBox pour un simple fond)
        Region affichage = new Region();

        affichage.setId("INDIC_SUMMONS");

        // On force le rectangle à prendre toute la case du GridPane
        affichage.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // Je te propose un style "brillant" (jaune doré semi-transparent) plutôt que noir,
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
        clignotement.setFromValue(0.2); // Opacité minimale
        clignotement.setToValue(0.8);   // Opacité maximale
        clignotement.setCycleCount(Timeline.INDEFINITE); // Tourne à l'infini
        clignotement.setAutoReverse(true); // Fait l'aller-retour automatiquement
        clignotement.play();

        // 3. L'action au clic
        affichage.setOnMouseClicked(event -> {
            // TRÈS IMPORTANT : On arrête l'animation pour libérer la mémoire
            clignotement.stop();
            System.out.println("Zone d'invocation cliquée : On joue " + c.getName());
            c.executerCarte(p, this, app, null);
        });

        int x = (c instanceof Summons) ? 3 : 1;
        int y = (p == listPlayers[0]) ? 1 : 2;

        // Et on ajoute le rectangle sur le plateau !
        this.grid.add(affichage, x, y);
    }

    public void removeIndicSummons() {
        // On parcourt tous les éléments du plateau, et on supprime
        // celui (ou ceux) qui portent l'ID "INDIC_SUMMONS"
        this.grid.getChildren().removeIf(node -> "INDIC_SUMMONS".equals(node.getId()));
    }

    // WOODEN TOY SWORD — Heal sur personnage choisi
    public void displayIndicWoodenSword(Player p, App app, EventCard c) {
        for (Character charac : p.getCharac()) {
            // On ne propose que les personnages vivants
            if (charac.getCurrentHp() <= 0) continue;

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

            affichage.setOnMouseClicked(event -> {
                removeIndicWoodenSword(p);
                c.executerCarte(p, this, app, null, charac); // on passe le Character cliqué
                event.consume();
            });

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
    public void displayIndicQuickKnit(Player p, App app, EventCard c) {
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

            affichage.setOnMouseClicked(event -> {
                removeIndicQuickKnit(p);
                c.executerCarte(p, this, app, s, null);
                event.consume();
            });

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

    public FlowPane getSupport(Player p, App app) {
        FlowPane flow = new FlowPane();

        flow.setHgap(20);
        flow.setVgap(20);
        flow.setPrefWrapLength(100);
        flow.setAlignment(Pos.CENTER);
        if (!p.getPlateau()[0].isEmpty()) {
            for (Card c : p.getPlateau()[0]) flow.getChildren().add(((SupportCard)c).affichageCardZone(p, this, app));
            return flow;
        }
        Region placeholder = new Region();
        placeholder.setMaxSize(150, 150);
        placeholder.setStyle("-fx-background-color: gray; -fx-border-color: red;");
        flow.getChildren().add(placeholder);
        return flow;
    }

    public FlowPane getSummons(Player p, App app) {
        FlowPane flow = new FlowPane();

        flow.setHgap(10);
        flow.setVgap(10);
        flow.setPrefWrapLength(200);
        flow.setAlignment(Pos.CENTER);
        if (!p.getPlateau()[1].isEmpty()) {
            for (Card c : p.getPlateau()[1]) flow.getChildren().add(((Summons)c).affichageCardZone(p, this, app));
            return flow;
        }
        Region placeholder = new Region();
        placeholder.setPrefSize(150, 200);
        placeholder.setStyle("-fx-background-color: gray; -fx-border-color: red;");
        flow.getChildren().add(placeholder);
        return flow;
    }

    public HBox getCharacPlat(Player p, App app, Runnable actionSuivante) {
        HBox hB = new HBox(50);
        if (isPlayer1(p)) hB.setAlignment(Pos.BOTTOM_CENTER);
        else hB.setAlignment(Pos.BOTTOM_CENTER);


        // On ajoute les personnages s'ils existent
        for (Character c : p.getCharac()) {
            if (c != null) {
                Node affichage = c.affichageCardJeu(p, this, app, actionSuivante);
                if (c.getFront()) {
                    affichage.setTranslateY(-30);
                }
                hB.getChildren().add(affichage);
            }
        }

        // CONDITION : Si aucun personnage n'a été ajouté (HBox vide), on met le placeholder
        if (hB.getChildren().isEmpty()) {
            Region placeholder = new Region();
            placeholder.setPrefSize(150, 200);
            placeholder.setStyle("-fx-background-color: gray; -fx-border-color: red;");
            hB.getChildren().add(placeholder);
        }

        // Un SEUL return à la toute fin de la méthode
        return hB;
    }

    public HBox getMainPlat(Player p, App app) {
        HBox hB = new HBox(-80);
        hB.setAlignment(Pos.BOTTOM_CENTER);
        double positionOrigine;
        if (p == listPlayers[0]) positionOrigine = 20 - 136.8;
        else positionOrigine = -20 + 136.8;
        hB.setTranslateY(positionOrigine);
        hB.setStyle("-fx-border-width: 2; -fx-border-color: yellow;");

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
            hB.setOnMouseEntered(event -> {
                exiting.stop();
                entring.play();
                p.hideSkills(this, app);
            });
            hB.setOnMouseExited(event -> {
                entring.stop();
                exiting.play();
                if (p.getFront() != null)
                    Platform.runLater(() -> {
                        p.getFront().displaySkillCharac(p, this, app);
                    });
            });


            for (Card c : p.getMain()) {
                Node affichage = c.affichageCardJeu(p, this, app);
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

    public static Node getPool(Player p) {
        return p.getPool().affichagePool();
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
            // On récupère la position de l'élément (0 par défaut si non défini)
            Integer nodeCol = GridPane.getColumnIndex(node);
            Integer nodeRow = GridPane.getRowIndex(node);

            int c = (nodeCol == null) ? 0 : nodeCol;
            int r = (nodeRow == null) ? 0 : nodeRow;

            return c == col && r == row;
        });
    }

    public List<Node> getElementCase(int x, int y) {
        List<Node> res = new ArrayList<>();
        // On parcourt tous les éléments présents sur le plateau
        for (Node node : grid.getChildren()) {
            // On récupère la colonne (x) et la ligne (y)
            Integer nodeCol = GridPane.getColumnIndex(node);
            Integer nodeRow = GridPane.getRowIndex(node);

            // Sécurité : si JavaFX renvoie null, c'est que l'élément est en 0
            int c = (nodeCol == null) ? 0 : nodeCol;
            int r = (nodeRow == null) ? 0 : nodeRow;

            // Si les coordonnées correspondent, on renvoie l'élément
            if (c == x && r == y) {
                res.add(node);
            }
        }
        // Si la boucle se termine sans rien trouver, la case est vide
        return res;
    }

    public void deleteElementCase(Node n, int col, int row) {
        grid.getChildren().removeIf(node -> {
            // On récupère la position de l'élément (0 par défaut si non défini)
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