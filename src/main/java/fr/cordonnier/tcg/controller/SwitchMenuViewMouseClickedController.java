package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.DicePool;
import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;
import java.util.List;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class SwitchMenuViewMouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final fr.cordonnier.tcg.models.character.Character c;
    private final javafx.scene.layout.StackPane layout;
    private final javafx.scene.layout.VBox menu;

    public SwitchMenuViewMouseClickedController(fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.jeu.Jeu jeu, fr.cordonnier.tcg.models.character.Character c, javafx.scene.layout.StackPane layout, javafx.scene.layout.VBox menu) {
        this.p = p;
        this.jeu = jeu;
        this.c = c;
        this.layout = layout;
        this.menu = menu;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent e) {
            // ✅ Coût de base avec réduction Dawn Winery
            List<Cost> coutBase = List.of(new Cost(Element.UNALIGNED, 1));
            List<Cost> coutEffectif = Cost.appliquerReduction(coutBase, p.switchReductions);

            if (Cost.calculerQte(coutEffectif) > 0 &&
                    DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) == null) {
                System.out.println("Pas assez de dés pour switcher !");
                e.consume();
                return;
            }

            Runnable effectuerSwitch = () -> {
                // ✅ Consommer la réduction si utilisée
                if (Cost.calculerQte(coutEffectif) < Cost.calculerQte(coutBase)) {
                    p.switchReductions.forEach(cr -> { if (cr.estDisponible()) cr.consommer(); });
                }
                jeu.sendToNet(CommandCodec.encode(new ChooseCharacter(c.id)));
                p.effectuerSwitch(jeu, c, () -> {
                    p.boutonSwitchActive = false;
                    p.switchFront(c, jeu);
                    c.displaySkillCharac(p, jeu);
                    layout.getChildren().remove(menu);
                });
            };

            if (Cost.calculerQte(coutEffectif) == 0) {
                effectuerSwitch.run(); // ✅ Switch gratuit
            } else {
                jeu.displayDiceSelector(p, coutEffectif, true, effectuerSwitch, new Pane());
            }

            e.consume();
    }
}
