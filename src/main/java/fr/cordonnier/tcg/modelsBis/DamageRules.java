package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.modelsBis.game_events.*;
import fr.cordonnier.tcg.modelsBis.state.*;
import java.util.*;

/** Effets, réactions élémentaires et perte de PV. */
final class DamageRules {
    private final GameState state;

    DamageRules(GameState state) { this.state = state; }

    /** Bonus de l'attaquant (les effets consommables sont retirés). */
    int outgoing(PlayerState p, Fighter f, int dmg, DgtType type, String skillId) {
        for (Effect e : new ArrayList<>(f.effects)) {
            switch (e.type) {
                case Called_In_For_Cleanup -> { dmg += e.value; f.effects.remove(e); }
                case Flower_Feather -> dmg += e.value;
                case Sacrificial_Sword -> dmg += 1;
                case Illusory_Bubble_Buff -> {
                    if (skillId.contains("skill")) { dmg *= 2; f.effects.remove(e); }
                }
                case WORKOUT -> {
                    if (e.value >= 5 && e.status != 2) { dmg++; e.status = 2; }
                }
                case DENDRO_CORE_BUFF -> {
                    if (type == DgtType.ELECTRO || type == DgtType.PYRO) {
                        dmg += 2;
                        p.fighters.forEach(x -> x.removeEffect(EffectType.DENDRO_CORE_BUFF));
                    }
                }
                case Catalyzing_Field_Buff -> {
                    if (type == DgtType.ELECTRO || type == DgtType.DENDRO) {
                        dmg++;
                        if (--e.value <= 0) p.fighters.forEach(x -> x.removeEffect(EffectType.Catalyzing_Field_Buff));
                    }
                }
                default -> { }
            }
        }
        return dmg;
    }

    /** Inflige des dégâts au personnage {@code index} du défenseur. */
    void hit(PlayerState attacker, PlayerState defender, int index, int dmg, DgtType type, List<GameEvent> events) {
        Fighter target = defender.fighters.get(index);
        if (!target.isAlive()) return;
        boolean overload = false;
        if (type != DgtType.PIERCING) {
            if (target.effect(EffectType.FROZEN) != null && (type == DgtType.PHYSICAL || type == DgtType.PYRO)) {
                dmg += 2;
                target.removeEffect(EffectType.FROZEN);
            }
            dmg = shields(defender, index, dmg);
            boolean electroPyro = target.applied.contains(Element.ELECTRO) && target.applied.contains(Element.PYRO)
                    && !(target.applied.contains(Element.CRYO) && target.applied.contains(Element.PYRO))
                    && !(target.applied.contains(Element.HYDRO) && target.applied.contains(Element.PYRO));
            overload = electroPyro && index == defender.active;
            dmg += react(attacker, defender, target, events);
        }
        lose(defender, index, dmg, type, events);
        if (overload && target.isAlive()) defender.active = defender.nextAlive();
    }

    private int shields(PlayerState defender, int index, int dmg) {
        Fighter f = defender.fighters.get(index);
        for (Effect e : new ArrayList<>(f.effects)) {
            if (dmg <= 0) break;
            if (e.type == EffectType.SHIELD_Crystallize) {
                int absorbed = Math.min(e.value, dmg);
                dmg -= absorbed;
                if ((e.value -= absorbed) <= 0) f.effects.remove(e);
            } else if (e.type == EffectType.Ice_Lotus) {
                dmg--;
                if (--e.value <= 0) f.effects.remove(e);
            }
        }
        if (index == defender.active) {
            for (Summon s : defender.summons) {
                if (s.info == SummonInfo.REFLECTION && s.usages > 0 && dmg > 0) {
                    s.usages--;
                    return dmg - 1;
                }
            }
        }
        return dmg;
    }

    private void lose(PlayerState p, int index, int dmg, DgtType type, List<GameEvent> events) {
        Fighter f = p.fighters.get(index);
        if (!f.isAlive() || dmg <= 0) return;
        f.pv = Math.max(0, f.pv - dmg);
        events.add(new Damaged(p.seat, index, dmg, f.pv, type));
        if (!f.isAlive()) {
            f.effects.clear();
            f.applied.clear();
            f.energy = 0;
        }
    }

    private void splash(PlayerState defender, Fighter except, int dmg, List<GameEvent> events) {
        for (int i = 0; i < defender.fighters.size(); i++)
            if (defender.fighters.get(i) != except) lose(defender, i, dmg, DgtType.PIERCING, events);
    }

    private static boolean consume(Fighter f, Element a, Element b) {
        if (!f.applied.contains(a) || !f.applied.contains(b)) return false;
        f.applied.remove(a);
        f.applied.remove(b);
        return true;
    }

    /** Renvoie les dégâts bonus de la réaction déclenchée. */
    private int react(PlayerState attacker, PlayerState defender, Fighter t, List<GameEvent> events) {
        Fighter front = attacker.front();
        int prophecy = front != null && front.talent == CardInfo.PROPHECY_OF_SUBMERSION ? 2 : 0;
        if (consume(t, Element.CRYO, Element.PYRO)) return 2;
        if (consume(t, Element.HYDRO, Element.PYRO)) return 2 + prophecy;
        if (consume(t, Element.ELECTRO, Element.PYRO)) return 2;
        if (consume(t, Element.CRYO, Element.ELECTRO)) { splash(defender, t, 1, events); return 1; }
        if (consume(t, Element.HYDRO, Element.ELECTRO)) { splash(defender, t, 1, events); return 1 + prophecy; }
        if (consume(t, Element.CRYO, Element.HYDRO)) {
            t.effects.add(new Effect(EffectType.FROZEN, 1));
            return 1 + prophecy;
        }
        Element swirlable = null;
        for (Element e : List.of(Element.ELECTRO, Element.PYRO, Element.HYDRO, Element.CRYO))
            if (swirlable == null && t.applied.contains(e)) swirlable = e;
        if (swirlable != null && consume(t, swirlable, Element.ANEMO)) {
            for (Fighter other : defender.fighters)
                if (other != t && other.isAlive()) other.applied.add(swirlable);
            splash(defender, t, 1, events);
            return 0;
        }
        if (swirlable != null && consume(t, swirlable, Element.GEO)) {
            if (front != null && front.effects.stream().filter(e -> e.type == EffectType.SHIELD_Crystallize).count() < 2)
                front.effects.add(new Effect(EffectType.SHIELD_Crystallize, 1));
            return 1;
        }
        if (consume(t, Element.PYRO, Element.DENDRO)) {
            summon(attacker, SummonInfo.BURNING_FLAME);
            return 1;
        }
        if (consume(t, Element.HYDRO, Element.DENDRO)) {
            grant(attacker, EffectType.DENDRO_CORE_BUFF, 1);
            summon(attacker, SummonInfo.DENDRO_CORE);
            return 1 + prophecy;
        }
        if (consume(t, Element.ELECTRO, Element.DENDRO)) {
            grant(attacker, EffectType.Catalyzing_Field_Buff, 2);
            return 1;
        }
        return 0;
    }

    private void grant(PlayerState p, EffectType type, int value) {
        for (Fighter f : p.fighters)
            if (f.isAlive() && f.effect(type) == null) f.effects.add(new Effect(type, value));
    }

    void summon(PlayerState p, SummonInfo info) {
        if (p.summons.size() >= PlayerState.MAX_ZONE) return;
        Summon s = new Summon(info);
        if (p.supports.stream().anyMatch(x -> x.card == CardInfo.PEOPLE_OF_THE_SPRINGS)) {
            s.usages++;
            Support springs = p.supports.stream().filter(x -> x.card == CardInfo.PEOPLE_OF_THE_SPRINGS).findFirst().get();
            if (--springs.counter <= 0) p.supports.remove(springs);
        }
        p.summons.add(s);
    }
}
