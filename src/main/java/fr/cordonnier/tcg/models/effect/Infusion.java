package fr.cordonnier.tcg.models.effect;

import fr.cordonnier.tcg.models.Element;

public class Infusion extends Effect{
    public Element element;

    public Infusion(int value, int duration, int status, Element element){
        super(EffectType.INFUSION, value, duration, status, EffectTag.BUFF);
        this.element = element;
    }
}
