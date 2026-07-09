package fr.cordonnier.tcg.models.character.characters.kamisato_ayaka;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.effect.Infusion;

import java.util.List;

public class KamisatoAyaka extends Character {
    public KamisatoAyaka() {
        super(
                CharacterList.KAMISATO_AYAKA,
                "Kamisato Ayaka",
                10,
                10,
                List.of(new kamisato_ayaka_atk_1(),
                        new kamisato_ayaka_skill_1(),
                        new kamisato_ayaka_ult_1()),
                Element.CRYO,
                "sword"
        );
    }

    @Override
    public void onSwitchIn(Player p, Runnable actionFin){
        // ✅ Passif Ayaka — Kamisato Art: Senho
        if (getEffect(EffectType.Kamisato_Art_Senho) == null) {
            listEffect.add(
                    new Effect(EffectType.Kamisato_Art_Senho, 1, 1, 0, EffectTag.BUFF)
            );
            listEffect.add(
                    new Infusion(1, 1, 0, Element.CRYO)
            );
        }
        actionFin.run();
    }

    @Override
    public void onEndRound(Player p, Runnable actionFin){
        if (getEffect(EffectType.Kamisato_Art_Senho) != null) listEffect.remove(getEffect(EffectType.Kamisato_Art_Senho));
        if (getEffect(EffectType.INFUSION) != null) listEffect.remove(getEffect(EffectType.INFUSION));

        super.onEndRound(p, actionFin);
    }
}
