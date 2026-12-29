package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.util.Duration;
import java.util.List;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopAction3Controller implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.scene.control.Button btnConfirmer;
    private final java.util.List<fr.cordonnier.tcg.models.Dice> desDuJoueur;
    private final boolean[] relanceFaite;
    private final java.util.List<java.util.List<fr.cordonnier.tcg.models.Dice>> desParJoueur;
    private final javafx.scene.SubScene vue3D;
    private final javafx.scene.layout.Pane layerUI;
    private final java.lang.Runnable fin;
    public final fr.cordonnier.tcg.models.jeu.JeuCoop owner;

    public JeuCoopAction3Controller(javafx.scene.control.Button btnConfirmer, java.util.List<fr.cordonnier.tcg.models.Dice> desDuJoueur, boolean[] relanceFaite, java.util.List<java.util.List<fr.cordonnier.tcg.models.Dice>> desParJoueur, javafx.scene.SubScene vue3D, javafx.scene.layout.Pane layerUI, java.lang.Runnable fin, fr.cordonnier.tcg.models.jeu.JeuCoop owner) {
        this.btnConfirmer = btnConfirmer;
        this.desDuJoueur = desDuJoueur;
        this.relanceFaite = relanceFaite;
        this.desParJoueur = desParJoueur;
        this.vue3D = vue3D;
        this.layerUI = layerUI;
        this.fin = fin;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                        btnConfirmer.setDisable(true);
                        btnConfirmer.setText("Prêt !");

                        int desARelancer = 0;
                        for (Dice d : desDuJoueur) if (d.isClicked) desARelancer++;

                        if (desARelancer > 0) {
                            final int totalRebonds = desARelancer;
                            int[] rebondsFinis = {0};

                            for (Dice d : desDuJoueur) {
                                if (d.isClicked) {
                                    ((PhongMaterial) d.getVue3D().getMaterial()).setDiffuseColor(Color.WHITE);
                                    d.relancerDeAnimation(() -> {
                                        rebondsFinis[0]++;
                                        if (rebondsFinis[0] == totalRebonds) {
                                            relanceFaite[1] = true;
                                            // ❌ RETIRE pollRemote.stop(); ICI
                                            owner.verifierFinPhase(relanceFaite, desParJoueur, vue3D, layerUI, owner.fog, fin);
                                        }
                                    });
                                    d.isClicked = false;
                                    PauseTransition pause = new PauseTransition(Duration.seconds(1));
                                    pause.setOnFinished(new fr.cordonnier.tcg.controller.JeuCoopAction3FinishedController(this));
                                    pause.play();
                                }
                            }
                        } else {
                            relanceFaite[1] = true;
                            // ❌ RETIRE pollRemote.stop(); ICI
                            owner.verifierFinPhase(relanceFaite, desParJoueur, vue3D, layerUI, owner.fog, fin);
                            owner.sendToNet(CommandCodec.encode(new PhaseOver()));
                        }
    }
}
