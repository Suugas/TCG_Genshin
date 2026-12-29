package fr.cordonnier.tcg.utils;

public interface GameAction {
    // Une action a besoin d'une méthode "onFinished" pour dire à la file "C'est bon, passe au suivant !"
    void executer(Runnable onFinished);
}