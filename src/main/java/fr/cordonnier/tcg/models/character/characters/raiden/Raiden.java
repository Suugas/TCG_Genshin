package fr.cordonnier.tcg.models.character.characters.raiden;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.CharacterList;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.effect.effects.ChakraDesiderata;
import fr.cordonnier.tcg.modelsBis.GameEngine;

import java.util.List;

public class Raiden extends Character {
    public Raiden() {
        super(
                CharacterList.RAIDEN,
                "Raiden Shogun",
                10,
                10,
                List.of(
                        new Raiden_atk_1(),
                        new Raiden_skill_1(),
                        new Raiden_ult_1()
                ),
                Element.ELECTRO,
                "polearm"
        );
    }

    @Override
    protected void onStartBattle(Player p, GameEngine engine, Runnable actionFin){
        this.applyEffect(new ChakraDesiderata());
        engine.board().updateCharac(engine, actionFin);
    }

    public void giveChakra(){
        this.getEffect(EffectType.Chakra_Desiderata).addValue(1);
    }

    public void resetChakra(){
        this.getEffect(EffectType.Chakra_Desiderata).setValue(0);
    }

    public int getChakra(){
        return this.getEffect(EffectType.Chakra_Desiderata).getValue();
    }
}
