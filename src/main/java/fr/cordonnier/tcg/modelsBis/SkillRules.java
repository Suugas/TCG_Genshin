package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.modelsBis.game_events.*;
import fr.cordonnier.tcg.modelsBis.state.*;
import java.util.List;

/** Déroulement d'une compétence, et ses effets propres. */
final class SkillRules {
    private final GameState state;
    private final DamageRules damage;
    private final SupportRules supports;

    SkillRules(GameState state, DamageRules damage, SupportRules supports) {
        this.state = state;
        this.damage = damage;
        this.supports = supports;
    }

    void perform(PlayerState p, Skill skill, List<GameEvent> events) {
        PlayerState foe = state.opponent(p);
        Fighter me = p.front();
        int targetIndex = foe.active;
        Fighter target = foe.front();
        DgtType type = skill.type();
        if (skill.id().equals("kamisato_ayaka_atk_1") && me.effect(EffectType.Kamisato_Art_Senho) != null) {
            type = DgtType.CRYO;
            me.removeEffect(EffectType.Kamisato_Art_Senho);
        }
        int dmg = damage.outgoing(p, me, skill.dmg(), type, skill.id());
        if (type.element() != null) target.applied.add(type.element());
        if (skill.givesEnergy()) me.energy = Math.min(me.info.maxEnergy(), me.energy + 1);

        events.add(new SkillUsed(p.seat, p.active, foe.seat, targetIndex, skill.id(), type));
        damage.hit(p, foe, targetIndex, dmg, type, events);
        special(p, foe, me, target, skill, events);

        Effect sword = me.effect(EffectType.Sacrificial_Sword);
        if (sword != null && sword.status == 0 && skill.id().contains("skill")) {
            state.createDie(p, me.info.element);
            sword.status = 1;
        }
        supports.onSkillUsed(p, me);
        if (p.craneReady && skill.id().contains("skill")) {
            p.craneReady = false;
            p.active = p.nextAlive();
        }
    }

    private void special(PlayerState p, PlayerState foe, Fighter me, Fighter target, Skill skill, List<GameEvent> events) {
        switch (skill.id()) {
            case "ganyu_skill_1" -> {
                Effect lotus = me.effect(EffectType.Ice_Lotus);
                if (lotus == null) me.effects.add(new Effect(EffectType.Ice_Lotus, 2));
                else lotus.value = 2;
            }
            case "ganyu_atk_2" -> pierce(p, foe, target, 2, events);
            case "ganyu_ult_1" -> {
                pierce(p, foe, target, 1, events);
                damage.summon(p, SummonInfo.SACRED_PEARL);
            }
            case "kamisato_ayaka_ult_1" -> damage.summon(p, SummonInfo.FROSTFLAKE);
            case "mona_skill_1" -> damage.summon(p, SummonInfo.REFLECTION);
            case "mona_ult_1" -> me.effects.add(new Effect(EffectType.Illusory_Bubble_Buff, 1));
            default -> { }
        }
    }

    void pierce(PlayerState p, PlayerState foe, Fighter except, int dmg, List<GameEvent> events) {
        for (int i = 0; i < foe.fighters.size(); i++)
            if (foe.fighters.get(i) != except) damage.hit(p, foe, i, dmg, DgtType.PIERCING, events);
    }
}
