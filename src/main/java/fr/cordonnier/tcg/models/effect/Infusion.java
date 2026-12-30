package fr.cordonnier.tcg.models.effect;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;

public class Infusion extends Effect {
    public Element element;

    public Infusion(Element element, int duration) {
        super(EffectType.INFUSION, duration, "/images/effect/UI_Gcg_Buff_Element_Enchant_" + element + ".png");
        this.element = element;
    }

    // ✅ Convertit les dégâts PHYSICAL en dégâts de l'élément infusé
    @Override
    public DgtType onModifyDgtType(DgtType dgtType, String skillId, Player p, GameEngine engine, Character owner) {
        if (dgtType == DgtType.PHYSICAL) {
            try { return DgtType.valueOf(element.name()); }
            catch (IllegalArgumentException e) { return dgtType; }
        }
        return dgtType;
    }
}