package fr.cordonnier.tcg.utils;

import javafx.scene.image.Image;
import java.util.HashMap;
import java.util.Map;

public class ImageCache {

    // Le "coffre-fort" qui va stocker les images déjà chargées
    private static final Map<String, Image> cache = new HashMap<>();

    public static Image getImage(String path) {
        // 1. Si on a DÉJÀ chargé cette image avant, on la donne instantanément !
        if (cache.containsKey(path)) {
            return cache.get(path);
        }

        // 2. Si c'est la TOUTE PREMIÈRE FOIS, on va la chercher sur le disque dur
        var stream = ImageCache.class.getResourceAsStream(path);
        if (stream != null) {
            Image nouvelleImage = new Image(stream);
            cache.put(path, nouvelleImage); // On la sauvegarde dans le coffre
            return nouvelleImage;
        } else {
            System.err.println("❌ Fichier introuvable : " + path);
            return null;
        }
    }
}