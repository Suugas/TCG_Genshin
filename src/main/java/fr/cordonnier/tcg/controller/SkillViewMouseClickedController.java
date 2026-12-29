package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
import java.util.ArrayList;
import java.util.List;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class SkillViewMouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.Player adversaire;
    private final java.util.List<fr.cordonnier.tcg.models.Cost> coutEffectif;
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final fr.cordonnier.tcg.models.character.Skill skill;

    public SkillViewMouseClickedController(fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.Player adversaire, java.util.List<fr.cordonnier.tcg.models.Cost> coutEffectif, fr.cordonnier.tcg.models.jeu.Jeu jeu, fr.cordonnier.tcg.models.character.Skill skill) {
        this.p = p;
        this.adversaire = adversaire;
        this.coutEffectif = coutEffectif;
        this.jeu = jeu;
        this.skill = skill;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
            if (p.playing && adversaire.getFront() != null) {

                // ✅ Bloqué si le front actif est Frozen
                if (p.getFront().isEffectApplied(EffectType.FROZEN)) {
                    System.out.println("Skill bloqué : " + p.getFront().name + " est Frozen !");
                    return;
                }

                List<Cost> coutDes = new ArrayList<>();
                int coutEnergy = 0;
                for (Cost c : coutEffectif) {
                    if (c.getElement() == Element.ENERGY) coutEnergy += c.getQte();
                    else coutDes.add(c);
                }

                if (coutEnergy > 0 && p.getFront().stackUlt < coutEnergy) {
                    System.out.println("Pas assez d'énergie ! (" + p.getFront().stackUlt + "/" + coutEnergy + ")");
                    return;
                }

                final int energyRequired = coutEnergy;
                jeu.plt.resetActionVariables(jeu, jeu.plt.getPlayingPlayer());

                jeu.displayDiceSelector(p, coutDes, true, () -> {
                    p.getFront().costReductions.forEach(cr -> {
                        if (cr.estDisponible()) cr.consommer();
                    });

                    if (energyRequired > 0) {
                        p.getFront().stackUlt = 0;
                    }

                    Character targetCharacter = adversaire.getFront();
                    if (targetCharacter != null) skill.lancerSkill(targetCharacter, p, jeu);
                    else System.err.println("Error: No active character to attack.");
                }, new SkillDescriptionView(skill));
            }
    }
}
