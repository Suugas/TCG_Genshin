package fr.cordonnier.tcg.models.character.characters.kamisato_ayaka;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.effect.Infusion;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.effect.effects.Kamisato_Art_Senho;

import java.util.List;

public class KamisatoAyaka extends Character {

    public KamisatoAyaka() {
        super(
                CharacterList.KAMISATO_AYAKA,
                "Kamisato Ayaka",
                10,
                10,
                List.of(new kamisato_ayaka_atk_1(), new kamisato_ayaka_skill_1(), new kamisato_ayaka_ult_1()),
                Element.CRYO,
                "sword"
        );
    }

    @Override
    public void onSwitchIn(Player p, GameEngine engine, Runnable actionFin) {
        // ✅ Passif Ayaka — Kamisato Art: Senho
        if (getEffect(EffectType.Kamisato_Art_Senho) == null) {
            listEffect.add(new Kamisato_Art_Senho());
            listEffect.add(new Infusion(Element.CRYO, -1));
        }
        super.onSwitchIn(p, engine, actionFin); // ✅ appelle les hooks cartes
    }

    @Override
    public void onEndRound(Player p, GameEngine engine, Runnable actionFin) {
        listEffect.removeIf(e -> e.getType() == EffectType.Kamisato_Art_Senho);
        listEffect.removeIf(e -> e.getType() == EffectType.INFUSION);
        super.onEndRound(p, engine, actionFin);
    }
}
