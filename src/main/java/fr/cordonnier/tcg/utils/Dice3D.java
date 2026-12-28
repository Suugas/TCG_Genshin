package fr.cordonnier.tcg.utils;

import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

public class Dice3D {

    public static MeshView createOctahedron(float size) {
        TriangleMesh mesh = new TriangleMesh();

        // 1. DÉFINITION DES 6 SOMMETS
        mesh.getPoints().addAll(
                0, -size, 0,   // Point 0 : Sommet HAUT
                size, 0, 0,    // Point 1 : Pointe DROITE
                0, 0, size,    // Point 2 : Pointe ARRIÈRE
                -size, 0, 0,   // Point 3 : Pointe GAUCHE
                0, 0, -size,   // Point 4 : Pointe AVANT
                0, size, 0     // Point 5 : Sommet BAS
        );

        // 2. COORDONNÉES DE TEXTURE (UV Mapping)
        mesh.getTexCoords().addAll(
                // --- LIGNE DU HAUT ---
                // Omni (Face 0)
                0.125f, 0.26f,  0.03f, 0.45f,  0.22f, 0.45f,
                // Hydro (Face 1)
                0.375f, 0.26f,  0.28f, 0.45f,  0.47f, 0.45f,
                // Electro (Face 2)
                0.625f, 0.26f,  0.53f, 0.45f,  0.72f, 0.45f,
                // Dendro (Face 3)
                0.875f, 0.26f,  0.78f, 0.45f,  0.97f, 0.45f,

                // --- LIGNE DU BAS ---
                // Cryo (Face 4)
                0.125f, 0.65f,  0.03f, 0.813f,  0.22f, 0.813f,
                // Pyro (Face 5)
                0.375f, 0.65f,  0.28f, 0.813f,  0.47f, 0.813f,
                // Geo (Face 6)
                0.625f, 0.65f,  0.53f, 0.813f,  0.72f, 0.813f,
                // Anemo (Face 7)
                0.875f, 0.65f,  0.78f, 0.813f,  0.97f, 0.813f
        );

        // 3. APPLICATION SUR LES FACES (Ordre strict CCW)
        mesh.getFaces().addAll(
                // --- Moitié Supérieure ---
                0, 0,  4, 1,  1, 2,   // Omni
                0, 3,  1, 4,  2, 5,   // Hydro
                0, 6,  2, 7,  3, 8,   // Electro
                0, 9,  3, 10, 4, 11,  // Dendro

                // --- Moitié Inférieure ---
                // Les triangles pointant vers le bas (pointe = 5)
                5, 12, 1, 13, 4, 14,  // Cryo
                5, 15, 2, 16, 1, 17,  // Pyro
                5, 18, 3, 19, 2, 20,  // Geo
                5, 21, 4, 22, 3, 23   // Anemo
        );

        // 4. CRÉATION DE L'OBJET 3D
        MeshView octahedron = new MeshView(mesh);

        // 🌟 L'INSTRUCTION MAGIQUE : Désactive la transparence des faces ! 🌟
        octahedron.setCullFace(CullFace.NONE);

        // 5. APPLICATION DE LA TEXTURE
        PhongMaterial material = new PhongMaterial();
        // Vérifie que l'image est bien placée et que le nom correspond à la majuscule près
        material.setDiffuseMap(ImageCache.getImage("/images/dices/sprite_dices_8_faces.png"));
        material.setDiffuseColor(Color.WHITE); // Assure une luminosité normale
        octahedron.setMaterial(material);

        return octahedron;
    }

    public static void lancerLeDe(MeshView de, Rotate rx, Rotate ry, Rotate rz, int faceGagnante) {

        // 1. DÉFINIR L'ANGLE CIBLE SELON LA FACE
        // On ajoute 1080 degrés (3 tours complets) pour être sûr que le dé tourne beaucoup avant de s'arrêter.
        double tours = 1080;
        double cibleX = 0;
        double cibleY = 0;
        double cibleZ = 0; // Z reste souvent à 0, sauf si on veut donner un style

        // Calcul approximatif des faces de l'octaèdre pour faire face à la caméra (-Z)
        switch (faceGagnante) {
            // --- LIGNE DU HAUT (Pointes vers le haut, on incline X vers l'arrière) ---
            case 0: cibleX = tours - 35; cibleY = tours - 45;  break; // Omni
            case 1: cibleX = tours - 35; cibleY = tours - 135; break; // Hydro
            case 2: cibleX = tours - 35; cibleY = tours + 135; break; // Electro
            case 3: cibleX = tours - 35; cibleY = tours + 45;  break; // Dendro

            // --- LIGNE DU BAS (Pointes vers le bas, on incline X vers l'avant) ---
            case 4: cibleX = tours + 35; cibleY = tours - 45;  break; // Cryo
            case 5: cibleX = tours + 35; cibleY = tours - 135; break; // Pyro
            case 6: cibleX = tours + 35; cibleY = tours + 135; break; // Geo
            case 7: cibleX = tours + 35; cibleY = tours + 45;  break; // Anemo
        }

        // 2. CRÉER L'ANIMATION DE ROTATION (Le Chaos vers l'Ordre)
        // On utilise une Timeline pour animer les 3 axes en même temps pendant 1.5 seconde
        Timeline spinTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(rx.angleProperty(), rx.getAngle()),
                        new KeyValue(ry.angleProperty(), ry.getAngle()),
                        new KeyValue(rz.angleProperty(), rz.getAngle())
                ),
                new KeyFrame(Duration.seconds(1.5),
                        new KeyValue(rx.angleProperty(), cibleX),
                        new KeyValue(ry.angleProperty(), cibleY),
                        new KeyValue(rz.angleProperty(), cibleZ)
                )
        );

        // 3. CRÉER L'ANIMATION DE SAUT (Le rebond)
        TranslateTransition rebond = new TranslateTransition(Duration.seconds(0.75), de);
        rebond.setByY(-100); // Le dé monte de 100 pixels
        rebond.setAutoReverse(true); // Et il redescend tout seul
        rebond.setCycleCount(2); // Fait l'aller-retour

        // 4. JOUER LES DEUX EN MÊME TEMPS
        ParallelTransition lancer = new ParallelTransition(spinTimeline, rebond);

        double finalCibleX = cibleX;
        double finalCibleY = cibleY;
        lancer.setOnFinished(e -> {
            System.out.println("Le dé a atterri sur la face : " + faceGagnante);
            // Ici tu pourras déclencher la suite de ta "Roll Phase" (ajouter le dé à la réserve, etc.)

            // Optionnel : on remet les angles à leur valeur de base sans les "tours" superflus
            // pour ne pas avoir des nombres infinis si on relance le dé plus tard
            rx.setAngle(finalCibleX % 360);
            ry.setAngle(finalCibleY % 360);
            rz.setAngle(cibleZ % 360);
        });

        lancer.play();
    }
}