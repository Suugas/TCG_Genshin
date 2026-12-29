package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.jeu.JeuLocal;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import javafx.animation.PauseTransition;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class CharacterViewMouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.character.Character c;
    private final java.lang.Runnable actionSuivante;
    private final javafx.scene.layout.StackPane cardLayout;

    public CharacterViewMouseClickedController(fr.cordonnier.tcg.models.jeu.Jeu jeu, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.character.Character c, java.lang.Runnable actionSuivante, javafx.scene.layout.StackPane cardLayout) {
        this.jeu = jeu;
        this.p = p;
        this.c = c;
        this.actionSuivante = actionSuivante;
        this.cardLayout = cardLayout;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
            // On update les cartes si elles sont cliqués
            if (jeu.plt.cardClicked && jeu.gameState == 1){
                jeu.plt.cardClicked = false;
                jeu.plt.updateMain(jeu);
            }
            if (p.getFront() == null && jeu.plt != null && (!jeu.plt.isPlayer1(p) || jeu instanceof JeuLocal)) {
                if (jeu.gameState == 0){
                    System.out.println(p);
                    p.switchFront(c, jeu);
                    jeu.sendToNet(CommandCodec.encode(new ChooseCharacter(c.id)));
                    System.out.println("Carte cliquée : " + c.name + " (ID: " + c.id + ")");
                    if (jeu.plt.getOtherPlayer(p).getFront() != null) {
                        ActionManager actionManager = new ActionManager();
                        actionManager.ajouterAction(fin -> {
                            PauseTransition pauseDemarrage = new PauseTransition(Duration.seconds(Announcer.getAnnouncer(Announcer.START_ROUND, jeu, jeu.plt.getPlayingPlayer())));
                            pauseDemarrage.setOnFinished(new fr.cordonnier.tcg.controller.CharacterViewMouseClickedFinishedController(fin));
                            pauseDemarrage.play();
                        });
                        actionManager.jouerProchaineAction(() -> {
                            jeu.rollPhase(() -> {
                            });
                        });
                    };
                    jeu.plt.updateCharac(jeu, () -> {});
                    c.displaySkillCharac(p, jeu);
                }else if (jeu.gameState == 2 || jeu.gameState == 1){
                    System.out.println(p);
                    p.switchFront(c, jeu);
                    System.out.println("Carte cliquée : " + c.name + " (ID: " + c.name + ")");
                    jeu.plt.updateCharac(jeu, () -> {});
                    c.displaySkillCharac(p, jeu);
                    actionSuivante.run();
                }
            }
            if (p.isPlaying()) {    //------------------Quand JOUE------------------------------
                if(jeu.gameState == 1) {
                    jeu.plt.resetActionVariables(jeu, p);
                    // CAS 1 : LE JOUEUR EST EN TRAIN D'ÉQUIPER UNE CARTE
                    if (p.carteSelected != null) {
                        if (p.carteSelected instanceof EquipementCard) {
                            switch (((EquipementCard) p.carteSelected).getType()){
                                case TALENT -> { if (c.talent != null) return; }
                                case WEAPON -> { if (c.weapon != null) return; }
                                case ARTEFACT -> { if (c.arte != null) return; }
                            }
                        }
                        return; // 🌟 On arrête ici, on ne veut SURTOUT PAS ouvrir le menu de switch
                    }

                    // CAS 2 : LE PERSONNAGE ACTIF EST MORT (Remplacement forcé)
                    if (p.getFront().pv <= 0) {
                        p.switchFront(c, jeu);
                        jeu.plt.updateCharac(jeu, () -> {});
                        c.displaySkillCharac(p, jeu);
                        return; // 🌟 On s'arrête ici
                    }

                    // CAS 3 : CHANGEMENT DE PERSONNAGE VOLONTAIRE (Le Switch)
                    if (!p.getFront().equals(c)) {

                        // Sécurité : On ignore le clic si l'indicateur doré est par-dessus
                        boolean aIndicateur = cardLayout.getChildren().stream()
                                .anyMatch(n -> "INDIC_EQUIPEMENT".equals(n.getId()));
                        if (aIndicateur) return;

                        jeu.plt.resetActionVariables(jeu, jeu.plt.getPlayingPlayer());

                        // On vérifie si CETTE carte a déjà le menu d'ouvert
                        boolean aDejaLeMenu = cardLayout.getChildren().stream()
                                .anyMatch(n -> "MENU_SWITCH".equals(n.getId()));

                        if (!aDejaLeMenu) {
                            // On ferme les autres menus de switch
                            for (Character other : p.getCharac()) {
                                if (other != c && other.affichageInGame != null) {
                                    other.affichageInGame.getChildren().removeIf(n -> "MENU_SWITCH".equals(n.getId()));
                                }
                            }

                            // On ouvre CE menu
                            p.boutonSwitchActive = true;
                            jeu.plt.updateMainP(jeu, p);
                            cardLayout.getChildren().add(new SwitchMenuView(cardLayout, c, p, jeu));

                        } else {
                            // On ferme CE menu si on reclique dessus
                            cardLayout.getChildren().removeIf(n -> "MENU_SWITCH".equals(n.getId()));
                            p.boutonSwitchActive = false;
                        }
                    }
                }
            }
    }
}
