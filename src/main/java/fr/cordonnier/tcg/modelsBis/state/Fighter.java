package fr.cordonnier.tcg.modelsBis.state;

import java.util.*;

/** Un personnage en cours de partie. */
public class Fighter {
    public final CharacterInfo info;
    public int pv;
    public int energy;
    public final Set<Element> applied = EnumSet.noneOf(Element.class);
    public final List<Effect> effects = new ArrayList<>();
    public final List<CostReduction> reductions = new ArrayList<>();
    public CardInfo weapon, artefact, talent;

    public Fighter(CharacterList id) {
        this.info = CharacterInfo.get(id);
        this.pv = info.pvMax;
    }

    public CharacterList id() { return info.id; }
    public boolean isAlive() { return pv > 0; }
    public void heal(int n) { if (isAlive()) pv = Math.min(info.pvMax, pv + n); }

    public Effect effect(EffectType type) {
        return effects.stream().filter(e -> e.type == type).findFirst().orElse(null);
    }

    public void removeEffect(EffectType type) { effects.removeIf(e -> e.type == type); }

    public CardInfo slot(CardInfo.Kind kind) {
        return switch (kind) {
            case WEAPON -> weapon;
            case ARTEFACT -> artefact;
            case TALENT -> talent;
            default -> null;
        };
    }
}
