package fr.cordonnier.tcg.models.plateau;

import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.utils.ImageCache;
import fr.cordonnier.tcg.utils.SpriteAnimation;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public abstract class Plateau{
    public Player[] listPlayers = new Player[2];
    public GridPane grid;
    public boolean cardClicked;
    public static int actuEffect = 0;
    public StackPane sablier;


    public Plateau(Player p1, Player p2) {
        listPlayers[0] = p1;
        listPlayers[1] = p2;

        grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
    }

    public abstract void loadGride(Jeu jeu);

    //---------------------------------------------
    //                  UPDATE
    //---------------------------------------------

    public void updateCharac(Jeu jeu, Runnable actionSuivante)
    {
        viderCase(2, 1);
        viderCase(2, 2);

        for(Player p: listPlayers) if (p.getFront() != null) p.getFront().displaySkillCharac(p, jeu);

        Node affichage = getCharacPlat(listPlayers[0], jeu, actionSuivante);
        affichage.setRotate(180);
        grid.add(affichage, 2, 1);
        grid.add(getCharacPlat(listPlayers[1], jeu, actionSuivante), 2, 2);
    }

    public void updateCharacPlayer(Player p, Jeu jeu, Runnable actionSuivante)
    {
        if (isPlayer1(p)){
            viderCase(2, 1);

            if (p.getFront() != null) p.getFront().displaySkillCharac(p, jeu);

            Node affichage = getCharacPlat(listPlayers[0], jeu, actionSuivante);
            affichage.setRotate(180);
            grid.add(affichage, 2, 1);
        }else {
            viderCase(2, 2);

            if (p.getFront() != null) p.getFront().displaySkillCharac(p, jeu);

            grid.add(getCharacPlat(listPlayers[1], jeu, actionSuivante), 2, 2);
        }
    }

    public abstract void updateMain(Jeu jeu);

    public void updateMainP(Jeu jeu, Player p)
    {
        boolean retourner = false;
        int x = 2, y;

        if (p == listPlayers[0]) { y = 0; retourner = true; }
        else { y = 3; }

        viderCase(x, y);

        Node affichage;
        if (retourner){
            affichage = getMainPlat(listPlayers[0], jeu);
            affichage.setRotate(180);
        } else {
            affichage = getMainPlat(listPlayers[1], jeu);
        }

        // On ajoute avec le colspan de 3
        grid.add(affichage, x, y);
    }

    public void updateSumm(Jeu jeu, Player p)
    {
        boolean retourner = false;
        int x = 3, y;

        if (p == listPlayers[0]) { y = 1; retourner = true; }
        else { y = 2; }

        viderCase(x, y);

        Node affichage;
        if (retourner){
            affichage = getSummons(listPlayers[0], jeu);
            affichage.setRotate(180);
        } else {
            affichage = getSummons(listPlayers[1], jeu);
        }

        // On ajoute avec le colspan de 3
        grid.add(affichage, x, y);
    }

    public void updateSupp(Jeu jeu, Player p)
    {
        boolean retourner = false;
        int x = 1, y;

        if (p == listPlayers[0]) { y = 1; retourner = true; }
        else { y = 2; }

        viderCase(x, y);

        Node affichage;
        if (retourner){
            affichage = getSupport(listPlayers[0], jeu);
            affichage.setRotate(180);
        } else {
            affichage = getSupport(listPlayers[1], jeu);
        }

        // On ajoute avec le colspan de 3
        grid.add(affichage, x, y);
    }

    public abstract void updateSablier(Jeu jeu);

    public abstract void updatePool(Player p, Jeu jeu);

    public abstract void updatePlat(Jeu jeu);

    public abstract void updateDescription(Node description, Player p);

    //---------------------------------------------
    //                  Disable
    //---------------------------------------------

    public abstract void disablePlat(Jeu jeu);

    public void disableCharac(Jeu jeu){
        for (Node p: getElementCase(2, 1)) {
            p.setVisible(false);
        }
        for (Node p: getElementCase(2, 2)) {
            p.setVisible(false);
        }
    }

    //-----------------------------------------------
    //-----------------------------------------------

    public abstract void finTour(Jeu jeu);

    public void resetPlayer(Jeu jeu)
    {
        for (Player p: listPlayers){
            updateMainP(jeu, p);
            p.getFront();
            cardClicked = false;
            p.desacCard();

            if (jeu.gameState != 0) {
                // Sécurité "défensive" classique
                if (p.getFront() != null) {
                    p.getFront().displaySkillCharac(p, jeu);
                }
            }
        }
    }

    // Dans PlateauLocal.java
    public void resetActionVariables(Jeu jeu, Player p)
    {
        // 1. On annule toutes les intentions d'attaque
        jeu.atk = false;
        jeu.skill = false;
        jeu.ult = false;
        this.cardClicked = false;

        // 3. On rafraîchit l'affichage des skills pour qu'ils redeviennent "dorés" (non sélectionnés)
        Player joueurActif = getPlayingPlayer();
        if (joueurActif != null && joueurActif.getFront() != null) {
            joueurActif.carteSelected = null;
            removeIndic3000(joueurActif);
            removeIndicWoodenSword(joueurActif);
            removeIndicQuickKnit(joueurActif);
            removeIndicEquipement(joueurActif);
            updateDescription(null, p);
        }
        removeIndicSummons();
    }

    //----------------------------------------------
    //           SUMMONS/SUPPORT/EQUIPEMENT
    //----------------------------------------------

    public void displayPlayingCard(Card c, Player p, Jeu jeu, Runnable actionFin)
    {

        // Setup
        ImageView imgCard = new ImageView(ImageCache.getImage("/images/cards/cards/" + c.getId() + "_Card.jpg"));
        imgCard.setFitWidth(200);
        imgCard.setPreserveRatio(true);
        ImageView glowing = new ImageView(ImageCache.getImage("/images/cards/spawn_card.png"));
        glowing.setFitWidth(200);
        glowing.setPreserveRatio(true);

        // Ajout à l'écran
        StackPane pane = new StackPane(imgCard, glowing);
        // Orientation de la carte selon le joueur qui la joue (retournée pour le joueur du haut en coop)
        if (retournerCarteJouee(p)) pane.setRotate(180);
        jeu.gameWindow.getChildren().add(pane);

        int nbFrame = 4;
        int width = (int)glowing.getImage().getWidth()/nbFrame;
        int height = (int)glowing.getImage().getHeight();
        glowing.setViewport(new Rectangle2D(0,0, width, height ));

        // Animation
        SpriteAnimation animation = new SpriteAnimation(
                glowing,
                Duration.millis(500),
                nbFrame,
                4,
                0, 0,
                width,
                height
        );
        animation.setCycleCount(1);

        PauseTransition pause = new PauseTransition(Duration.millis(1000));
        pause.setOnFinished(event -> {
            actionFin.run();
            jeu.gameWindow.getChildren().remove(pane);
        });

        animation.setOnFinished(event -> {
            pause.play();
        });
        animation.play();
    }

    /**
     * Indique si la grosse carte affichée au centre lors de son utilisation doit être
     * retournée à 180° pour le joueur p. Par défaut non (mode local : carte à l'endroit).
     */
    protected boolean retournerCarteJouee(Player p)
    {
        return false;
    }

    // Carte 3000
    public void displayIndic3000(Player p, Jeu jeu, EventCard c) {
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
                c.executerCarte(p, jeu, s, null);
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
    public void displayIndicEquipement(Player p, Jeu jeu, EquipementCard c) {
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
                    resetActionVariables(jeu, p);
                    System.out.println("Zone d'invocation cliquée : On joue " + c.getName());
                    c.executerCarte(p, jeu, null, charac);
                    event.consume();
                });

                charac.affichageInGame.getChildren().add(affichage);
            }
        }
    }

    public void removeIndicEquipement(Player p) {
        for (fr.cordonnier.tcg.models.character.Character charac: p.getCharac()) {
            if (charac.affichageInGame != null) {
                charac.affichageInGame.getChildren().removeIf(node -> "INDIC_EQUIPEMENT".equals(node.getId()));
            }
        }
    }

    public boolean conditionEquipement(EquipementCard c, Character charac) {
        System.out.println("Talent : " + charac.talent + " - Weapon : " + charac.weapon + " - Arte : " + charac.arte);

        // ✅ Vérification de l'emplacement (avec -> pour éviter le fall-through)
        switch (c.getType()) {
            case TALENT -> { if (charac.talent != null) return false; }
            case WEAPON -> { if (charac.weapon != null) return false; }
            case ARTEFACT -> { if (charac.arte != null) return false; }
        }

        // ✅ Cartes spécifiques à un personnage
        if (c.getId() == 2008 && charac.id != CharacterList.MONA) return false;
        if (c.getId() == 2009 && charac.id != CharacterList.KAMISATO_AYAKA) return false;
        if (c.getId() == 2010 && !charac.arme.equalsIgnoreCase("sword")) return false;

        return true;
    }

    // SUMMONS ET SUPPORT
    public void displayIndicSummSupp(Player p, Jeu jeu, Card c) {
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
            c.executerCarte(p, jeu, null, null);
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
    public void displayIndicWoodenSword(Player p, Jeu jeu, EventCard c) {
        for (fr.cordonnier.tcg.models.character.Character charac : p.getCharac()) {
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

            affichage.setOnMouseClicked(event -> {
                removeIndicWoodenSword(p);
                c.executerCarte(p, jeu, null, charac); // on passe le Character cliqué
                event.consume();
            });

            charac.affichageInGame.getChildren().add(affichage);
        }
    }

    public void removeIndicWoodenSword(Player p) {
        for (fr.cordonnier.tcg.models.character.Character charac : p.getCharac()) {
            if (charac.affichageInGame != null) {
                charac.affichageInGame.getChildren().removeIf(node -> "INDIC_WOODEN_SWORD".equals(node.getId()));
            }
        }
    }

    // QUICK KNIT
    public void displayIndicQuickKnit(Player p, Jeu jeu, EventCard c) {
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
                c.executerCarte(p, jeu, s, null);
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

    public FlowPane getSupport(Player p, Jeu jeu) {
        FlowPane flow = new FlowPane();

        flow.setHgap(20);
        flow.setVgap(20);
        flow.setPrefWrapLength(100);
        flow.setAlignment(Pos.CENTER);
        if (!p.getPlateau()[0].isEmpty()) {
            for (Card c : p.getPlateau()[0]) flow.getChildren().add(((SupportCard)c).affichageCardZone());
            return flow;
        }
        Region placeholder = new Region();
        placeholder.setMaxSize(150, 150);
        placeholder.setStyle("-fx-background-color: gray; -fx-border-color: red;");
        flow.getChildren().add(placeholder);
        return flow;
    }

    public FlowPane getSummons(Player p, Jeu jeu) {
        FlowPane flow = new FlowPane();

        flow.setHgap(10);
        flow.setVgap(10);
        flow.setPrefWrapLength(200);
        flow.setAlignment(Pos.CENTER);
        if (!p.getPlateau()[1].isEmpty()) {
            for (Card c : p.getPlateau()[1]) flow.getChildren().add(((Summons)c).affichageCardZone());
            return flow;
        }
        Region placeholder = new Region();
        placeholder.setPrefSize(150, 200);
        placeholder.setStyle("-fx-background-color: gray; -fx-border-color: red;");
        flow.getChildren().add(placeholder);
        return flow;
    }

    public HBox getCharacPlat(Player p, Jeu jeu, Runnable actionSuivante) {
        HBox hB = new HBox(50);
        if (isPlayer1(p)) hB.setAlignment(Pos.BOTTOM_CENTER);
        else hB.setAlignment(Pos.BOTTOM_CENTER);


        // On ajoute les personnages s'ils existent
        for (Character c : p.getCharac()) {
            if (c != null) {
                Node affichage = c.affichageCardJeu(p, jeu, actionSuivante);
                if (c.front) {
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

    public HBox getMainPlat(Player p, Jeu jeu) {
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
                p.hideSkills(jeu);
            });
            hB.setOnMouseExited(event -> {
                entring.stop();
                exiting.play();
                if (p.getFront() != null)
                    Platform.runLater(() -> {
                        p.getFront().displaySkillCharac(p, jeu);
                    });
            });


            for (Card c : p.getMain()) {
                Node affichage = c.affichageCardJeu(p, jeu);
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