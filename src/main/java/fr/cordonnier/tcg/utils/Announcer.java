package fr.cordonnier.tcg.utils;

import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.Player;
import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.Reflection;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import fr.cordonnier.tcg.utils.GameAction;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.application.Application;
import javafx.geometry.Point3D;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Label;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.geometry.Side;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javax.swing.event.ListDataEvent;
import javafx.scene.Node;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.scene.layout.FlowPane;
import javafx.scene.Cursor;
import javafx.util.Duration;
import javafx.scene.text.Text;


public enum Announcer {
        START_ROUND,
        ENDING_ROUND,
        SELECT_PHASE,
        ROLL_PHASE,
        ACTION_PHASE,
        TURN,
        END_PHASE,
        CHOOSING_CHARAC_IF_DEAD;

    public static int getAnnouncer(Announcer announcer, App app, Player player) {
        switch (announcer) {
            case START_ROUND -> {
                    // On DEFINIT
                    ImageView icon = new ImageView(ImageCache.getImage("/images/Achievement_Genius_Invokation_TCG.png"));
                    icon.setFitHeight(75);
                    icon.setPreserveRatio(true);
                    Label titre = new Label("You attack first");
                    titre.setStyle(
                            "-fx-font-size: 100px;" +
                                    "-fx-text-fill: white;" +
                                    "-fx-border-width: 0 0 2px 0;" +
                                    "-fx-border-color: rgba(255, 200, 122.4, 1);");
                    Label sousTitre = new Label("Round " + app.nbRound);
                    sousTitre.setStyle(
                            "-fx-font-size: 30px;" +
                                    "-fx-text-fill: rgba(255, 200, 122.4);" +
                                    "-fx-font-weight: bold;"
                    );
                    VBox txt = new VBox(5, icon, titre, sousTitre);
                    txt.setAlignment(Pos.CENTER);
                    StackPane.setAlignment(txt, Pos.CENTER);
                    // Fond
                    Region fond = new Region();
                    fond.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                    fond.setStyle("-fx-background-color: rgba(0,0,0,0.8)");

                    StackPane root = new StackPane(fond, txt);
                    root.setId("Announcer");
                    root.setOpacity(0);
                    //if (player != null) if (app.plt.isPlayer1(player)) root.setRotate(180);
                    System.out.println(player);
                    app.gameWindow.getChildren().add(root);

                    // ANIMATION
                    Timeline animation = new Timeline();
                    for (int i = 0; i < (2 * 24); i++) {
                        int finalI = i;
                        KeyFrame frame = new KeyFrame(Duration.seconds(i * (1 / 24.0)), event -> {
                            if (finalI <= 10) {
                                root.setOpacity(finalI / 10.0);
                            } else if (finalI >= (2 * 24 - 10)) {
                                root.setOpacity((2 * 24 - finalI) / 10.0 - 0.1);
                                double size = titre.getFont().getSize();
                                titre.setStyle("-fx-font-size:" + (size+2) + ";");
                            }
                            //i/10
                        });
                        animation.getKeyFrames().add(frame);
                    }
                    animation.setOnFinished(e -> {
                        app.gameWindow.getChildren().remove(root);
                    });
                    animation.play();
                }
            case ENDING_ROUND -> {
                    // --- 1. SETUP VISUEL (Séparation du fond et du texte) ---
                    // Le TEXTE
                    Label titre = new Label("I'm ending my Round.");
                    titre.setStyle(
                            "-fx-font-size: 30px;" +
                                    "-fx-text-fill: rgb(153, 106, 59.9);" +
                                    "-fx-font-weight: bold;"
                    );
                    // La BANNIÈRE (Le fond brun)
                    Region fondBanniere = new Region();
                    fondBanniere.setStyle(
                            "-fx-background-color: rgba(255, 255, 205, 0.9);"
                    );
                    fondBanniere.setMaxSize(Double.MAX_VALUE, 53.33); // Hauteur fixe de 60px
                    fondBanniere.setMinHeight(53.33);

                    ImageView icon =  new ImageView(ImageCache.getImage("/images/ending_round_icon.png"));
                    icon.setFitHeight(50);
                    icon.setPreserveRatio(true);

                    // Le CONTENEUR GLOBAL (Superpose le texte sur la bannière)
                    StackPane root = new StackPane(fondBanniere, titre,  icon);
                    root.setId("Announcer");
                    root.setMouseTransparent(true); // Ne bloque pas les clics

                    // --- ÉTATS INITIAUX ---
                    fondBanniere.setScaleY(0); // La bannière est fermée (écrasée à 0%)
                    titre.setTranslateX(50);   // Le texte est caché à droite (+50px)
                    titre.setOpacity(0);       // Le texte est invisible
                    icon.setTranslateY(0);
                    icon.setOpacity(0);

                    if (player != null) if (app.plt.isPlayer1(player)) root.setRotate(180);
                    app.gameWindow.getChildren().add(root);

                    // --- 2. CHORÉGRAPHIE DES ANIMATIONS ---

                    // Étape A : La bannière s'ouvre verticalement
                    ScaleTransition openBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    openBanner.setToY(1); // Atteint sa taille normale (100%)

                    TranslateTransition slideIcon1 =  new TranslateTransition(Duration.seconds(0.2), icon);
                    slideIcon1.setToY(-45);
                    FadeTransition fadeIcon1 = new FadeTransition(Duration.seconds(0.2), icon);
                    fadeIcon1.setToValue(1);

                    // Étape B : Le texte entre (Glisse de la droite vers la gauche + Fondu)
                    TranslateTransition slideInText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideInText.setToX(0); // Atteint le centre parfait

                    FadeTransition fadeInText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeInText.setToValue(1);

                    ParallelTransition textIn = new ParallelTransition(slideInText, slideIcon1, fadeIcon1, fadeInText); // Joués en même temps

                    // Étape C : Pause (On laisse le joueur lire)
                    PauseTransition pause = new PauseTransition(Duration.seconds(1.5));

                    // Étape D : Le texte sort (Glisse vers la droite + Fondu)
                    TranslateTransition slideOutText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideOutText.setToX(-50); // Repart vers la droite (+50px)

                    FadeTransition fadeOutText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeOutText.setToValue(0);

                    ParallelTransition textOut = new ParallelTransition(slideOutText, fadeOutText); // Joués en même temps

                    // Étape E : La bannière se referme
                    ScaleTransition closeBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    closeBanner.setToY(0); // S'écrase de nouveau à 0%

                    TranslateTransition slideIcon2 =  new TranslateTransition(Duration.seconds(0.2), icon);
                    slideIcon2.setToY(0);
                    FadeTransition fadeIcon2 = new FadeTransition(Duration.seconds(0.2), icon);
                    fadeIcon2.setToValue(0);

                    ParallelTransition close = new ParallelTransition(closeBanner, slideIcon2, fadeIcon2);

                    // --- 3. EXÉCUTION EN SÉQUENCE STRICTE ---
                    SequentialTransition sequence = new SequentialTransition(
                            openBanner,  // 1. Ouvre la bannière
                            textIn,      // 2. Quand elle est ouverte, le texte arrive
                            pause,       // 3. On patiente
                            textOut,     // 4. Le texte repart vers la droite
                            close  // 5. Quand le texte est parti, la bannière se ferme
                    );

                    // Nettoyage de la fenêtre à la fin
                    sequence.setOnFinished(e -> app.gameWindow.getChildren().remove(root));

                    sequence.play(); // Moteur... Action ! 🎬
                }
            case SELECT_PHASE -> {
                    // --- 1. SETUP VISUEL (Séparation du fond et du texte) ---

                    // Le TEXTE
                    Label titre = new Label("Select your first character");
                    titre.setStyle(
                            "-fx-font-size: 30px;" +
                                    "-fx-text-fill: rgb(250, 230, 204);" +
                                    "-fx-font-weight: bold;"
                    );
                    Reflection reflet = new Reflection();
                    reflet.setTopOpacity(1.0);
                    reflet.setBottomOpacity(1.0);
                    reflet.setFraction(1);
                    reflet.setTopOffset(0.0);
                    titre.setEffect(reflet);
                    StackPane.setMargin(titre, new Insets(0, 0, 45, 0));

                    // La BANNIÈRE (Le fond brun)
                    Region fondBanniere = new Region();
                    fondBanniere.setStyle(
                            "-fx-background-color: rgba(102, 75, 52, 0.9);" +
                                    "-fx-border-width: 2px 0 2px 0;" +
                                    "-fx-border-color: rgb(250, 230, 204);"
                    );
                    fondBanniere.setMaxSize(Double.MAX_VALUE, 90); // Hauteur fixe de 60px
                    fondBanniere.setMinHeight(90);

                    // Le CONTENEUR GLOBAL (Superpose le texte sur la bannière)
                    StackPane root = new StackPane(fondBanniere, titre);
                    root.setId("Announcer");
                    root.setMouseTransparent(true); // Ne bloque pas les clics

                    // --- ÉTATS INITIAUX ---
                    fondBanniere.setScaleY(0); // La bannière est fermée (écrasée à 0%)
                    titre.setTranslateX(50);   // Le texte est caché à droite (+50px)
                    titre.setOpacity(0);       // Le texte est invisible

                    app.gameWindow.getChildren().add(root);

                    // --- 2. CHORÉGRAPHIE DES ANIMATIONS ---

                    // Étape A : La bannière s'ouvre verticalement
                    ScaleTransition openBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    openBanner.setToY(1); // Atteint sa taille normale (100%)

                    // Étape B : Le texte entre (Glisse de la droite vers la gauche + Fondu)
                    TranslateTransition slideInText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideInText.setToX(0); // Atteint le centre parfait

                    FadeTransition fadeInText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeInText.setToValue(1);

                    ParallelTransition textIn = new ParallelTransition(slideInText, fadeInText); // Joués en même temps

                    // Étape C : Pause (On laisse le joueur lire)
                    PauseTransition pause = new PauseTransition(Duration.seconds(1.5));

                    // Étape D : Le texte sort (Glisse vers la droite + Fondu)
                    TranslateTransition slideOutText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideOutText.setToX(-50); // Repart vers la droite (+50px)

                    FadeTransition fadeOutText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeOutText.setToValue(0);

                    ParallelTransition textOut = new ParallelTransition(slideOutText, fadeOutText); // Joués en même temps

                    // Étape E : La bannière se referme
                    ScaleTransition closeBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    closeBanner.setToY(0); // S'écrase de nouveau à 0%

                    // --- 3. EXÉCUTION EN SÉQUENCE STRICTE ---
                    SequentialTransition sequence = new SequentialTransition(
                            openBanner,  // 1. Ouvre la bannière
                            textIn,      // 2. Quand elle est ouverte, le texte arrive
                            pause,       // 3. On patiente
                            textOut,     // 4. Le texte repart vers la droite
                            closeBanner  // 5. Quand le texte est parti, la bannière se ferme
                    );

                    // Nettoyage de la fenêtre à la fin
                    sequence.setOnFinished(e -> app.gameWindow.getChildren().remove(root));

                    sequence.play(); // Moteur... Action ! 🎬
                }
            case ROLL_PHASE -> {
                    // --- 1. SETUP VISUEL (Séparation du fond et du texte) ---

                    // Le TEXTE
                    Label titre = new Label("Roll Phase");
                    titre.setStyle(
                            "-fx-font-size: 30px;" +
                                    "-fx-text-fill: rgb(250, 230, 204);" +
                                    "-fx-font-weight: bold;"
                    );
                    Reflection reflet = new Reflection();
                    reflet.setTopOpacity(1.0);
                    reflet.setBottomOpacity(1.0);
                    reflet.setFraction(1);
                    reflet.setTopOffset(0.0);
                    titre.setEffect(reflet);
                    StackPane.setMargin(titre, new Insets(0, 0, 45, 0));

                    // La BANNIÈRE (Le fond brun)
                    Region fondBanniere = new Region();
                    fondBanniere.setStyle(
                            "-fx-background-color: rgba(102, 75, 52, 0.9);" +
                                    "-fx-border-width: 2px 0 2px 0;" +
                                    "-fx-border-color: rgb(250, 230, 204);"
                    );
                    fondBanniere.setMaxSize(Double.MAX_VALUE, 90); // Hauteur fixe de 60px
                    fondBanniere.setMinHeight(90);

                    // Le CONTENEUR GLOBAL (Superpose le texte sur la bannière)
                    StackPane root = new StackPane(fondBanniere, titre);
                    root.setId("Announcer");
                    root.setMouseTransparent(true); // Ne bloque pas les clics

                    // --- ÉTATS INITIAUX ---
                    fondBanniere.setScaleY(0); // La bannière est fermée (écrasée à 0%)
                    titre.setTranslateX(50);   // Le texte est caché à droite (+50px)
                    titre.setOpacity(0);       // Le texte est invisible

                    app.gameWindow.getChildren().add(root);

                    // --- 2. CHORÉGRAPHIE DES ANIMATIONS ---

                    // Étape A : La bannière s'ouvre verticalement
                    ScaleTransition openBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    openBanner.setToY(1); // Atteint sa taille normale (100%)

                    // Étape B : Le texte entre (Glisse de la droite vers la gauche + Fondu)
                    TranslateTransition slideInText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideInText.setToX(0); // Atteint le centre parfait

                    FadeTransition fadeInText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeInText.setToValue(1);

                    ParallelTransition textIn = new ParallelTransition(slideInText, fadeInText); // Joués en même temps

                    // Étape C : Pause (On laisse le joueur lire)
                    PauseTransition pause = new PauseTransition(Duration.seconds(1.5));

                    // Étape D : Le texte sort (Glisse vers la droite + Fondu)
                    TranslateTransition slideOutText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideOutText.setToX(-50); // Repart vers la droite (+50px)

                    FadeTransition fadeOutText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeOutText.setToValue(0);

                    ParallelTransition textOut = new ParallelTransition(slideOutText, fadeOutText); // Joués en même temps

                    // Étape E : La bannière se referme
                    ScaleTransition closeBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    closeBanner.setToY(0); // S'écrase de nouveau à 0%

                    // --- 3. EXÉCUTION EN SÉQUENCE STRICTE ---
                    SequentialTransition sequence = new SequentialTransition(
                            openBanner,  // 1. Ouvre la bannière
                            textIn,      // 2. Quand elle est ouverte, le texte arrive
                            pause,       // 3. On patiente
                            textOut,     // 4. Le texte repart vers la droite
                            closeBanner  // 5. Quand le texte est parti, la bannière se ferme
                    );

                    // Nettoyage de la fenêtre à la fin
                    sequence.setOnFinished(e -> app.gameWindow.getChildren().remove(root));

                    sequence.play(); // Moteur... Action ! 🎬
                }
            case ACTION_PHASE -> {
                    // --- 1. SETUP VISUEL (Séparation du fond et du texte) ---

                    // Le TEXTE
                    Label titre = new Label("Action Phase");
                    titre.setStyle(
                            "-fx-font-size: 30px;" +
                                    "-fx-text-fill: rgb(250, 230, 204);" +
                                    "-fx-font-weight: bold;"
                    );
                    Reflection reflet = new Reflection();
                    reflet.setTopOpacity(1.0);
                    reflet.setBottomOpacity(1.0);
                    reflet.setFraction(1);
                    reflet.setTopOffset(0.0);
                    titre.setEffect(reflet);
                    StackPane.setMargin(titre, new Insets(0, 0, 45, 0));

                    // La BANNIÈRE (Le fond brun)
                    Region fondBanniere = new Region();
                    fondBanniere.setStyle(
                            "-fx-background-color: rgba(102, 75, 52, 0.9);" +
                                    "-fx-border-width: 2px 0 2px 0;" +
                                    "-fx-border-color: rgb(250, 230, 204);"
                    );
                    fondBanniere.setMaxSize(Double.MAX_VALUE, 90); // Hauteur fixe de 60px
                    fondBanniere.setMinHeight(90);

                    // Le CONTENEUR GLOBAL (Superpose le texte sur la bannière)
                    StackPane root = new StackPane(fondBanniere, titre);
                    root.setId("Announcer");
                    root.setMouseTransparent(true); // Ne bloque pas les clics

                    // --- ÉTATS INITIAUX ---
                    fondBanniere.setScaleY(0); // La bannière est fermée (écrasée à 0%)
                    titre.setTranslateX(50);   // Le texte est caché à droite (+50px)
                    titre.setOpacity(0);       // Le texte est invisible

                    app.gameWindow.getChildren().add(root);

                    // --- 2. CHORÉGRAPHIE DES ANIMATIONS ---

                    // Étape A : La bannière s'ouvre verticalement
                    ScaleTransition openBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    openBanner.setToY(1); // Atteint sa taille normale (100%)

                    // Étape B : Le texte entre (Glisse de la droite vers la gauche + Fondu)
                    TranslateTransition slideInText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideInText.setToX(0); // Atteint le centre parfait

                    FadeTransition fadeInText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeInText.setToValue(1);

                    ParallelTransition textIn = new ParallelTransition(slideInText, fadeInText); // Joués en même temps

                    // Étape C : Pause (On laisse le joueur lire)
                    PauseTransition pause = new PauseTransition(Duration.seconds(1.5));

                    // Étape D : Le texte sort (Glisse vers la droite + Fondu)
                    TranslateTransition slideOutText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideOutText.setToX(-50); // Repart vers la droite (+50px)

                    FadeTransition fadeOutText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeOutText.setToValue(0);

                    ParallelTransition textOut = new ParallelTransition(slideOutText, fadeOutText); // Joués en même temps

                    // Étape E : La bannière se referme
                    ScaleTransition closeBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    closeBanner.setToY(0); // S'écrase de nouveau à 0%

                    // --- 3. EXÉCUTION EN SÉQUENCE STRICTE ---
                    SequentialTransition sequence = new SequentialTransition(
                            openBanner,  // 1. Ouvre la bannière
                            textIn,      // 2. Quand elle est ouverte, le texte arrive
                            pause,       // 3. On patiente
                            textOut,     // 4. Le texte repart vers la droite
                            closeBanner  // 5. Quand le texte est parti, la bannière se ferme
                    );

                    // Nettoyage de la fenêtre à la fin
                    sequence.setOnFinished(e -> app.gameWindow.getChildren().remove(root));

                    sequence.play(); // Moteur... Action ! 🎬
                }
            case TURN -> {
                    // --- 1. SETUP VISUEL (Séparation du fond et du texte) ---

                    // Le TEXTE
                    Label titre = new Label("Your Turn");
                    titre.setStyle(
                            "-fx-font-size: 30px;" +
                                    "-fx-text-fill: rgb(153, 106, 59.9);" +
                                    "-fx-font-weight: bold;"
                    );

                    // La BANNIÈRE (Le fond brun)
                    Region fondBanniere = new Region();
                    fondBanniere.setStyle(
                            "-fx-background-color: rgba(255, 255, 205, 0.9);"
                    );
                    fondBanniere.setMaxSize(Double.MAX_VALUE, 53.33); // Hauteur fixe de 60px
                    fondBanniere.setMinHeight(53.33);

                    ImageView icon =  new ImageView(ImageCache.getImage("/images/next_turn_icon.png"));
                    icon.setFitHeight(50);
                    icon.setPreserveRatio(true);

                    // Le CONTENEUR GLOBAL (Superpose le texte sur la bannière)
                    StackPane root = new StackPane(fondBanniere, titre,  icon);
                    root.setId("Announcer");
                    root.setMouseTransparent(true); // Ne bloque pas les clics

                    // --- ÉTATS INITIAUX ---
                    fondBanniere.setScaleY(0); // La bannière est fermée (écrasée à 0%)
                    titre.setTranslateX(50);   // Le texte est caché à droite (+50px)
                    titre.setOpacity(0);       // Le texte est invisible
                    icon.setTranslateY(0);
                    icon.setOpacity(0);

                    if (player != null) if (app.plt.isPlayer1(player)) root.setRotate(180);
                    app.gameWindow.getChildren().add(root);

                    // --- 2. CHORÉGRAPHIE DES ANIMATIONS ---

                    // Étape A : La bannière s'ouvre verticalement
                    ScaleTransition openBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    openBanner.setToY(1); // Atteint sa taille normale (100%)

                    TranslateTransition slideIcon1 =  new TranslateTransition(Duration.seconds(0.2), icon);
                    slideIcon1.setToY(-45);
                    FadeTransition fadeIcon1 = new FadeTransition(Duration.seconds(0.2), icon);
                    fadeIcon1.setToValue(1);

                    // Étape B : Le texte entre (Glisse de la droite vers la gauche + Fondu)
                    TranslateTransition slideInText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideInText.setToX(0); // Atteint le centre parfait

                    FadeTransition fadeInText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeInText.setToValue(1);

                    ParallelTransition textIn = new ParallelTransition(slideInText, slideIcon1, fadeIcon1, fadeInText); // Joués en même temps

                    // Étape C : Pause (On laisse le joueur lire)
                    PauseTransition pause = new PauseTransition(Duration.seconds(1.5));

                    // Étape D : Le texte sort (Glisse vers la droite + Fondu)
                    TranslateTransition slideOutText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideOutText.setToX(-50); // Repart vers la droite (+50px)

                    FadeTransition fadeOutText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeOutText.setToValue(0);

                    ParallelTransition textOut = new ParallelTransition(slideOutText, fadeOutText); // Joués en même temps

                    // Étape E : La bannière se referme
                    ScaleTransition closeBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    closeBanner.setToY(0); // S'écrase de nouveau à 0%

                    TranslateTransition slideIcon2 =  new TranslateTransition(Duration.seconds(0.2), icon);
                    slideIcon2.setToY(0);
                    FadeTransition fadeIcon2 = new FadeTransition(Duration.seconds(0.2), icon);
                    fadeIcon2.setToValue(0);

                    ParallelTransition close = new ParallelTransition(closeBanner, slideIcon2, fadeIcon2);

                    // --- 3. EXÉCUTION EN SÉQUENCE STRICTE ---
                    SequentialTransition sequence = new SequentialTransition(
                            openBanner,  // 1. Ouvre la bannière
                            textIn,      // 2. Quand elle est ouverte, le texte arrive
                            pause,       // 3. On patiente
                            textOut,     // 4. Le texte repart vers la droite
                            close  // 5. Quand le texte est parti, la bannière se ferme
                    );

                    // Nettoyage de la fenêtre à la fin
                    sequence.setOnFinished(e -> app.gameWindow.getChildren().remove(root));

                    sequence.play(); // Moteur... Action ! 🎬
                }
            case END_PHASE -> {
                    // --- 1. SETUP VISUEL (Séparation du fond et du texte) ---

                    // Le TEXTE
                    Label titre = new Label("End Phase");
                    titre.setStyle(
                            "-fx-font-size: 30px;" +
                                    "-fx-text-fill: rgb(250, 230, 204);" +
                                    "-fx-font-weight: bold;"
                    );
                    Reflection reflet = new Reflection();
                    reflet.setTopOpacity(1.0);
                    reflet.setBottomOpacity(1.0);
                    reflet.setFraction(1);
                    reflet.setTopOffset(0.0);
                    titre.setEffect(reflet);
                    StackPane.setMargin(titre, new Insets(0, 0, 45, 0));

                    // La BANNIÈRE (Le fond brun)
                    Region fondBanniere = new Region();
                    fondBanniere.setStyle(
                            "-fx-background-color: rgba(102, 75, 52, 0.9);" +
                                    "-fx-border-width: 2px 0 2px 0;" +
                                    "-fx-border-color: rgb(250, 230, 204);"
                    );
                    fondBanniere.setMaxSize(Double.MAX_VALUE, 90); // Hauteur fixe de 60px
                    fondBanniere.setMinHeight(90);

                    // Le CONTENEUR GLOBAL (Superpose le texte sur la bannière)
                    StackPane root = new StackPane(fondBanniere, titre);
                    root.setId("Announcer");
                    root.setMouseTransparent(true); // Ne bloque pas les clics

                    // --- ÉTATS INITIAUX ---
                    fondBanniere.setScaleY(0); // La bannière est fermée (écrasée à 0%)
                    titre.setTranslateX(50);   // Le texte est caché à droite (+50px)
                    titre.setOpacity(0);       // Le texte est invisible

                    app.gameWindow.getChildren().add(root);

                    // --- 2. CHORÉGRAPHIE DES ANIMATIONS ---

                    // Étape A : La bannière s'ouvre verticalement
                    ScaleTransition openBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    openBanner.setToY(1); // Atteint sa taille normale (100%)

                    // Étape B : Le texte entre (Glisse de la droite vers la gauche + Fondu)
                    TranslateTransition slideInText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideInText.setToX(0); // Atteint le centre parfait

                    FadeTransition fadeInText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeInText.setToValue(1);

                    ParallelTransition textIn = new ParallelTransition(slideInText, fadeInText); // Joués en même temps

                    // Étape C : Pause (On laisse le joueur lire)
                    PauseTransition pause = new PauseTransition(Duration.seconds(1.5));

                    // Étape D : Le texte sort (Glisse vers la droite + Fondu)
                    TranslateTransition slideOutText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideOutText.setToX(-50); // Repart vers la droite (+50px)

                    FadeTransition fadeOutText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeOutText.setToValue(0);

                    ParallelTransition textOut = new ParallelTransition(slideOutText, fadeOutText); // Joués en même temps

                    // Étape E : La bannière se referme
                    ScaleTransition closeBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    closeBanner.setToY(0); // S'écrase de nouveau à 0%

                    // --- 3. EXÉCUTION EN SÉQUENCE STRICTE ---
                    SequentialTransition sequence = new SequentialTransition(
                            openBanner,  // 1. Ouvre la bannière
                            textIn,      // 2. Quand elle est ouverte, le texte arrive
                            pause,       // 3. On patiente
                            textOut,     // 4. Le texte repart vers la droite
                            closeBanner  // 5. Quand le texte est parti, la bannière se ferme
                    );

                    // Nettoyage de la fenêtre à la fin
                    sequence.setOnFinished(e -> app.gameWindow.getChildren().remove(root));

                    sequence.play(); // Moteur... Action ! 🎬
                }
            case CHOOSING_CHARAC_IF_DEAD -> {
                    // --- 1. SETUP VISUEL (Séparation du fond et du texte) ---

                    // Le TEXTE
                    Label titre = new Label("Select a character to take the field");
                    titre.setStyle(
                            "-fx-font-size: 30px;" +
                                    "-fx-text-fill: rgb(250, 230, 204);" +
                                    "-fx-font-weight: bold;"
                    );
                    Reflection reflet = new Reflection();
                    reflet.setTopOpacity(1.0);
                    reflet.setBottomOpacity(1.0);
                    reflet.setFraction(1);
                    reflet.setTopOffset(0.0);
                    titre.setEffect(reflet);
                    StackPane.setMargin(titre, new Insets(0, 0, 45, 0));

                    // La BANNIÈRE (Le fond brun)
                    Region fondBanniere = new Region();
                    fondBanniere.setStyle(
                            "-fx-background-color: rgba(102, 75, 52, 0.9);" +
                                    "-fx-border-width: 2px 0 2px 0;" +
                                    "-fx-border-color: rgb(250, 230, 204);"
                    );
                    fondBanniere.setMaxSize(Double.MAX_VALUE, 90); // Hauteur fixe de 60px
                    fondBanniere.setMinHeight(90);

                    // Le CONTENEUR GLOBAL (Superpose le texte sur la bannière)
                    StackPane root = new StackPane(fondBanniere, titre);
                    root.setId("Announcer");
                    root.setMouseTransparent(true); // Ne bloque pas les clics

                    // --- ÉTATS INITIAUX ---
                    fondBanniere.setScaleY(0); // La bannière est fermée (écrasée à 0%)
                    titre.setTranslateX(50);   // Le texte est caché à droite (+50px)
                    titre.setOpacity(0);       // Le texte est invisible

                    app.gameWindow.getChildren().add(root);

                    // --- 2. CHORÉGRAPHIE DES ANIMATIONS ---

                    // Étape A : La bannière s'ouvre verticalement
                    ScaleTransition openBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    openBanner.setToY(1); // Atteint sa taille normale (100%)

                    // Étape B : Le texte entre (Glisse de la droite vers la gauche + Fondu)
                    TranslateTransition slideInText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideInText.setToX(0); // Atteint le centre parfait

                    FadeTransition fadeInText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeInText.setToValue(1);

                    ParallelTransition textIn = new ParallelTransition(slideInText, fadeInText); // Joués en même temps

                    // Étape C : Pause (On laisse le joueur lire)
                    PauseTransition pause = new PauseTransition(Duration.seconds(1.5));

                    // Étape D : Le texte sort (Glisse vers la droite + Fondu)
                    TranslateTransition slideOutText = new TranslateTransition(Duration.seconds(0.3), titre);
                    slideOutText.setToX(-50); // Repart vers la droite (+50px)

                    FadeTransition fadeOutText = new FadeTransition(Duration.seconds(0.3), titre);
                    fadeOutText.setToValue(0);

                    ParallelTransition textOut = new ParallelTransition(slideOutText, fadeOutText); // Joués en même temps

                    // Étape E : La bannière se referme
                    ScaleTransition closeBanner = new ScaleTransition(Duration.seconds(0.2), fondBanniere);
                    closeBanner.setToY(0); // S'écrase de nouveau à 0%

                    // --- 3. EXÉCUTION EN SÉQUENCE STRICTE ---
                    SequentialTransition sequence = new SequentialTransition(
                            openBanner,  // 1. Ouvre la bannière
                            textIn,      // 2. Quand elle est ouverte, le texte arrive
                            pause,       // 3. On patiente
                            textOut,     // 4. Le texte repart vers la droite
                            closeBanner  // 5. Quand le texte est parti, la bannière se ferme
                    );

                    // Nettoyage de la fenêtre à la fin
                    sequence.setOnFinished(e -> app.gameWindow.getChildren().remove(root));

                    sequence.play(); // Moteur... Action ! 🎬
                }
        }
        return 2;
    }
}
