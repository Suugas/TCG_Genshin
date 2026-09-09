package fr.cordonnier.tcg.models.effect;

import fr.cordonnier.tcg.models.DgtType;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;

public class Infusion extends Effect {
    public Element element;

    public Infusion(Element element) {
        super(EffectType.INFUSION, -1, "/images/effect/Icon_Buff.png");
        this.element = element;
    }

    // ✅ Convertit les dégâts PHYSICAL en dégâts de l'élément infusé
    @Override
    public DgtType onModifyDgtType(DgtType dgtType, String skillId, Player p, Jeu jeu, Character owner) {
        if (dgtType == DgtType.PHYSICAL) {
            try { return DgtType.valueOf(element.name()); }
            catch (IllegalArgumentException e) { return dgtType; }
        }
        return dgtType;
    }
}