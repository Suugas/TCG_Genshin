package fr.cordonnier.tcg.models.cards.equipements;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import fr.cordonnier.tcg.models.cards.TypeEquipement;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.character.characters.keqing.Keqing_skill_1;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.modelsBis.GameEngine;
import javafx.application.Platform;

import java.util.List;

public class _2011 extends EquipementCard {
    public static final int ID = 2011;

    public _2011() throws Exception
    {
        super(
                ID,
                "Lightning Stiletto",
                "Combat Action: Switch your Keqing in to be your active character and immediately use Stellar Restoration once. This instance of Stellar Restoration will grant Keqing Electro Infusion without creating another Lightning Stiletto.\n" +
                        "(When Keqing uses Stellar Restoration with this card in Hand: Instead of creating another Lightning Stiletto, discard this card and Keqing gains Electro Infusion)",
                false,
                List.of(new Cost(Element.ELECTRO, 3)),
                TypeEquipement.TALENT
        );
    }

    @Override
    public EquipementCard copier() {
        try {
            return new _2011();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Seule Keqing, vivante et non gelée, peut l'utiliser. */
    @Override
    public boolean peutCibler(Character c) {
        return c.id == CharacterList.KEQING && c.pv > 0 && !c.isEffectApplied(EffectType.FROZEN);
    }

    /** La carte est consommée : elle n'occupe pas l'emplacement de talent. */
    @Override
    public boolean seFixe() {
        return false;
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character keqing)
    {
        // Différé : le plateau finit d'abord de se redessiner après la pose de la carte.
        Platform.runLater(() -> {
            // Changement gratuit, qui ne termine pas le tour à lui seul.
            if (p.getFront() != keqing) p.switchFront(keqing, engine);
            // La compétence termine le tour : c'est une action lourde.
            if (keqing.getSkillById("Keqing_skill_1") instanceof Keqing_skill_1 competence) {
                competence.lancerAvecStylet(engine.opponentOf(p).getFront(), p, engine);
            }
        });
    }
}
