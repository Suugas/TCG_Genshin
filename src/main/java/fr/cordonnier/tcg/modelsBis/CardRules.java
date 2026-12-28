package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.modelsBis.game_events.CardsReturned;
import fr.cordonnier.tcg.modelsBis.game_events.GameEvent;
import fr.cordonnier.tcg.modelsBis.state.*;
import java.util.*;

/** Effet des cartes Évènement, Équipement et pose des Soutiens. */
final class CardRules {
    private final GameState state;
    private final SkillRules skills;

    CardRules(GameState state, SkillRules skills) {
        this.state = state;
        this.skills = skills;
    }

    /** Vrai si la carte peut viser cette cible. */
    boolean validTarget(PlayerState p, CardInfo card, int target) {
        if (card.target == CardInfo.Target.SUMMON) return target >= 0 && target < p.summons.size();
        if (card.target == CardInfo.Target.NONE)
            return card.kind != CardInfo.Kind.SUPPORT || p.supports.size() < PlayerState.MAX_ZONE;
        if (target < 0 || target >= p.fighters.size()) return false;
        Fighter f = p.fighters.get(target);
        if (!f.isAlive()) return false;
        if (card.isEquipment() && f.slot(card.kind) != null) return false;
        return switch (card) {
            case PROPHECY_OF_SUBMERSION -> f.id() == CharacterList.MONA && target == p.active
                    && state.opponent(p).front() != null && f.effect(EffectType.FROZEN) == null;
            case KANTEN_SENMYOU -> f.id() == CharacterList.KAMISATO_AYAKA;
            case SACRIFICIAL_SWORD -> f.info.weapon.equals("sword");
            default -> true;
        };
    }

    void play(PlayerState p, CardInfo card, int target, List<GameEvent> events) {
        if (card.kind == CardInfo.Kind.SUPPORT) {
            p.supports.add(new Support(card));
            return;
        }
        Fighter f = card.target == CardInfo.Target.CHARACTER ? p.fighters.get(target) : null;
        if (card.isEquipment()) equip(p, card, f, events);
        else event(p, card, target, f);
    }

    private void equip(PlayerState p, CardInfo card, Fighter f, List<GameEvent> events) {
        switch (card.kind) {
            case WEAPON -> f.weapon = card;
            case ARTEFACT -> f.artefact = card;
            default -> f.talent = card;
        }
        switch (card) {
            case WINE_STAINED_TRICORNE, HEART_OF_DEPTH -> f.reductions.add(new CostReduction(Element.HYDRO, 1));
            case BROKEN_RIMES_ECHO, BLIZZARD_STRAYER -> f.reductions.add(new CostReduction(Element.CRYO, 1));
            case KANTEN_SENMYOU -> p.switchReductions.add(new CostReduction(Element.UNALIGNED, 1));
            case SACRIFICIAL_SWORD -> f.effects.add(new Effect(EffectType.Sacrificial_Sword, 1));
            case PROPHECY_OF_SUBMERSION -> skills.perform(p, f.info.skill("mona_ult_1"), events);
            default -> { }
        }
    }

    private void event(PlayerState p, CardInfo card, int target, Fighter f) {
        switch (card) {
            case BLESSING_FROM_M -> blessing(p, target);
            case MORNING_MIST -> morningMist(p);
            case CALLED_IN_FOR_CLEANUP -> {
                Effect e = p.front().effect(EffectType.Called_In_For_Cleanup);
                if (e == null) p.front().effects.add(new Effect(EffectType.Called_In_For_Cleanup, 1));
                else e.value = Math.min(2, e.value + 1);
            }
            case WOODEN_TOY_SWORD -> {
                f.heal(2);
                state.createDie(p, state.randomFace());
                state.createDie(p, state.randomFace());
            }
            case CRANE_RETURNED -> p.craneReady = true;
            case LEAVE_IT_TO_ME -> p.leaveItToMe = true;
            case STRATEGIZE -> state.draw(p, 2);
            case BEST_TRAVEL_COMPANION -> {
                state.createDie(p, Element.OMNI);
                state.createDie(p, Element.OMNI);
            }
            case QUICK_KNIT -> p.summons.get(target).usages++;
            case WOVEN_ICE -> state.createDie(p, Element.CRYO);
            default -> { }
        }
    }

    private void blessing(PlayerState p, int target) {
        int usages = p.summons.remove(target).usages;
        Element first = state.randomFace();
        if (usages >= 1) state.createDie(p, first);
        if (usages >= 2) {
            Element second = state.randomFace();
            while (second == first) second = state.randomFace();
            state.createDie(p, second);
        }
        if (usages >= 3)
            p.fighters.stream().filter(Fighter::isAlive)
                    .max(Comparator.comparingInt(x -> x.info.pvMax - x.pv))
                    .ifPresent(x -> x.heal(2));
    }

    private void morningMist(PlayerState p) {
        if (!p.local) return;
        List<CardInfo> cheapest = p.hand.stream()
                .sorted(Comparator.comparingInt(c -> Costs.diceCount(c.cost))).limit(2).toList();
        cheapest.forEach(c -> state.removeFromHand(p, c));
        p.deck.addAll(cheapest);
        state.emit(new CardsReturned(p.seat, cheapest));
        p.deckCount += cheapest.size();
        state.draw(p, cheapest.size());
    }
}
