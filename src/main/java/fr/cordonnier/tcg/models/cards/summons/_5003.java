package fr.cordonnier.tcg.models.cards.summons;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.scene.paint.Color;

import java.util.List;

public class _5003 extends Summons {
    public _5003() throws Exception {
        super(
                5003,
                "Reflection",
                "When your active character receives DMG: Decrease DMG by 1.\nWhen the Usage is depleted, this card will not be discarded.\nEnd Phase: Discard this card, deal 1 Hydro DMG.",
                false,
                List.of(new Cost(Element.MATCHING, 0)),
                1,
                1,
                DgtType.HYDRO
        );
    }

    @Override
    public void activation_hit(Jeu jeu, Player p, Character cible, double startX, double startY, double endX, double endY)
    {
        jeu.particleSystem.shot(startX, startY, endX, endY, DgtType.getColor(DgtType.HYDRO), 20);
        int dmgRecu = cible.calculDmgReceived(getDamage(), DgtType.HYDRO, p, jeu);
        cible.pv -= dmgRecu;
        cible.apply(DgtType.HYDRO);
        setDuration(0); // se supprime après l'attaque de fin de phase
        jeu.plt.updateCharac(jeu, () -> {});
        jeu.testFin();
    }
}
