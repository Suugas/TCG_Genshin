package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.EffectType;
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
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final fr.cordonnier.tcg.models.character.Skill skill;

    public SkillViewMouseClickedController(fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.Player adversaire, java.util.List<fr.cordonnier.tcg.models.Cost> coutEffectif, fr.cordonnier.tcg.modelsBis.GameEngine engine, fr.cordonnier.tcg.models.character.Skill skill) {
        this.p = p;
        this.adversaire = adversaire;
        this.coutEffectif = coutEffectif;
        this.engine = engine;
        this.skill = skill;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
        engine.useSkill(p, skill, coutEffectif);
    }
}
