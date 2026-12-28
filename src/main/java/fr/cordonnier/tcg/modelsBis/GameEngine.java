package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.modelsBis.GameState.Phase;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.modelsBis.game_events.*;
import fr.cordonnier.tcg.modelsBis.state.*;
import java.util.*;

/** Porte d'entrée du modèle : valide et applique les commandes. Aucun JavaFX. */
public class GameEngine {
    private static final int DICE = 8;

    private final GameState state;
    private final Resolver resolver = new Resolver();
    private final SupportRules supports;
    private final DamageRules damage;
    private final SkillRules skills;
    private final CardRules cards;

    public GameEngine(GameState state) {
        this.state = state;
        this.supports = new SupportRules(state);
        this.damage = new DamageRules(state);
        this.skills = new SkillRules(state, damage, supports);
        this.cards = new CardRules(state, skills);
        for (int i = 0; i < 2; i++) state.draw(state.player(i), 5);
    }

    public GameState state() { return state; }

    // ---------------------------------------------------------------- consultation

    public boolean needsChoice(PlayerState p) {
        return state.phase == Phase.ACTION && resolver.isWaiting() && !p.front().isAlive();
    }

    public boolean isTurnOf(PlayerState p) {
        return state.phase == Phase.ACTION && !resolver.isWaiting() && state.turn == p.seat;
    }

    public List<Cost> skillCost(PlayerState p, Skill skill) {
        return Costs.reduce(skill.cost(), p.front().reductions, null);
    }

    public List<Cost> cardCost(PlayerState p, CardInfo card) {
        return Costs.reduce(card.cost, p.front().reductions, null);
    }

    public List<Cost> switchCost(PlayerState p) {
        if (needsChoice(p) || state.phase == Phase.SELECT) return List.of();
        return Costs.reduce(List.of(Cost.of(Element.UNALIGNED, 1)), switchReductions(p), null);
    }

    /** Dawn Winery ne compte que tant que la carte est posée. */
    private List<CostReduction> switchReductions(PlayerState p) {
        List<CostReduction> list = new ArrayList<>(p.switchReductions);
        for (Support s : p.supports) {
            if (s.card != CardInfo.DAWN_WINERY || s.counter <= 0) continue;
            CostReduction r = new CostReduction(Element.UNALIGNED, 2);
            r.usesLeft = s.counter;
            list.add(r);
        }
        return list;
    }

    public boolean canUseSkill(PlayerState p, Skill skill) {
        if (!isTurnOf(p) || p.front().effect(EffectType.FROZEN) != null) return false;
        return state.opponent(p).front() != null && p.front().info.skill(skill.id()) != null
                && p.front().energy >= Costs.energy(skill.cost());
    }

    public boolean canPlay(PlayerState p, CardInfo card, int target) {
        return isTurnOf(p) && cards.validTarget(p, card, target)
                && p.front().energy >= Costs.energy(card.cost);
    }

    public boolean isLegal(Command c) {
        PlayerState p = state.player(c.player());
        return switch (c) {
            case Ready r -> (state.phase == Phase.MULLIGAN || state.phase == Phase.ROLL) && !p.ready;
            case ChooseCharacter ch -> {
                Fighter f = p.fighter(ch.newCharacter());
                yield f != null && f.isAlive() && f != p.front()
                        && (state.phase == Phase.SELECT ? p.active < 0 : needsChoice(p) || isTurnOf(p));
            }
            case UseSkill s -> isTurnOf(p) && p.front().info.skill(s.skillId()) != null
                    && canUseSkill(p, p.front().info.skill(s.skillId()));
            case UseCard u -> canPlay(p, u.card(), u.target()) && (!p.local || p.hand.contains(u.card()));
            case TrashCard t -> isTurnOf(p) && (!p.local || p.hand.contains(t.card()));
            case EndRound e -> isTurnOf(p);
        };
    }

    // ---------------------------------------------------------------- dés (joueur local)

    /** Nombre de dés garantis (placés en tête de la réserve). */
    public int guaranteedDice(PlayerState p) {
        long n = p.fighters.stream().filter(f -> f.artefact == CardInfo.BLIZZARD_STRAYER
                || f.artefact == CardInfo.HEART_OF_DEPTH).count();
        return (int) Math.min(DICE, 2 * n);
    }

    public void rollDice(PlayerState p) {
        p.dice.clear();
        for (Fighter f : p.fighters) {
            Element fixed = f.artefact == CardInfo.BLIZZARD_STRAYER ? Element.CRYO
                    : f.artefact == CardInfo.HEART_OF_DEPTH ? Element.HYDRO : null;
            for (int i = 0; fixed != null && i < 2 && p.dice.size() < DICE; i++) p.dice.add(fixed);
        }
        while (p.dice.size() < DICE) p.dice.add(state.randomFace());
    }

    public void reroll(PlayerState p, Collection<Integer> indexes) {
        indexes.forEach(i -> p.dice.set(i, state.randomFace()));
    }

    public void pay(PlayerState p, List<Element> selection) {
        selection.forEach(p.dice::remove);
    }

    /** Accorder une carte : le dé choisi prend l'élément du personnage actif. */
    public void tune(PlayerState p, Element die) {
        if (p.dice.remove(die)) p.dice.add(p.front().info.element);
    }

    public List<CardInfo> pendingCardChoice() { return supports.cardChoices.peek(); }

    public void chooseCard(CardInfo card) {
        PlayerState p = state.localPlayer();
        supports.cardChoices.poll();
        p.hand.add(card);
    }

    public void mulligan(PlayerState p, List<CardInfo> returned) {
        returned.forEach(c -> state.removeFromHand(p, c));
        state.draw(p, returned.size());
        p.deck.addAll(returned);
        p.deckCount += returned.size();
    }

    // ---------------------------------------------------------------- exécution

    public List<GameEvent> execute(Command c) {
        PlayerState p = state.player(c.player());
        List<GameEvent> events = new ArrayList<>();
        state.sink = events::add; // pour les effets immédiats (changement, défausse)
        switch (c) {
            case Ready r -> ready(p);
            case ChooseCharacter ch -> choose(p, ch.newCharacter());
            case UseSkill s -> {
                Skill skill = p.front().info.skill(s.skillId());
                consume(skill.cost(), p.front().reductions);
                if (Costs.energy(skill.cost()) > 0) p.front().energy = 0;
                resolver.add(ev -> skills.perform(p, skill, ev));
                resolver.add(this::checkDeaths);
                resolver.add(ev -> passTurn(p, ev));
            }
            case UseCard u -> {
                consume(u.card().cost, p.front().reductions);
                if (Costs.energy(u.card().cost) > 0) p.front().energy = 0;
                state.removeFromHand(p, u.card());
                resolver.add(ev -> ev.add(new CardPlayed(p.seat, u.card())));
                resolver.add(ev -> cards.play(p, u.card(), u.target(), ev));
                resolver.add(this::checkDeaths);
                if (u.card() == CardInfo.PROPHECY_OF_SUBMERSION) resolver.add(ev -> passTurn(p, ev));
            }
            case TrashCard t -> {
                state.removeFromHand(p, t.card());
                supports.onDiscard(p);
            }
            case EndRound e -> endRound(p, e.leftover());
        }
        state.sink = events::add;
        resolver.run(events);
        state.sink = null;
        return events;
    }

    private void consume(List<Cost> base, List<CostReduction> reductions) {
        List<CostReduction> used = new ArrayList<>();
        Costs.reduce(base, reductions, used);
        used.forEach(r -> r.usesLeft--);
    }

    private void ready(PlayerState p) {
        p.ready = true;
        if (!state.player(0).ready || !state.player(1).ready) return;
        state.player(0).ready = state.player(1).ready = false;
        if (state.phase == Phase.MULLIGAN) {
            resolver.add(events -> {
                state.phase = Phase.SELECT;
                events.add(new Announced(Announcement.SELECT_PHASE, -1, state.round));
            });
        } else {
            resolver.add(this::startActionPhase);
        }
    }

    private void choose(PlayerState p, CharacterList id) {
        int index = p.fighters.indexOf(p.fighter(id));
        if (state.phase == Phase.SELECT) {
            p.active = index;
            if (state.player(0).active >= 0 && state.player(1).active >= 0) {
                resolver.add(ev -> ev.add(new Announced(Announcement.START_ROUND, -1, state.round)));
                resolver.add(this::startRollPhase);
            }
            return;
        }
        if (needsChoice(p)) {
            switchTo(p, index);
            if (state.player(0).front().isAlive() && state.player(1).front().isAlive()) resolver.resume();
            return;
        }
        List<CostReduction> available = switchReductions(p);
        List<CostReduction> used = new ArrayList<>();
        Costs.reduce(List.of(Cost.of(Element.UNALIGNED, 1)), available, used);
        for (CostReduction r : used) {
            if (p.switchReductions.contains(r)) r.usesLeft--;
            else p.supports.stream().filter(s -> s.card == CardInfo.DAWN_WINERY && s.counter > 0)
                    .findFirst().ifPresent(s -> s.counter--);
        }
        switchTo(p, index);
        boolean fast = p.leaveItToMe;
        p.leaveItToMe = false;
        resolver.add(this::checkDeaths);
        if (!fast) resolver.add(events -> passTurn(p, events));
    }

    private void switchTo(PlayerState p, int index) {
        Fighter old = p.front();
        if (old != null && old.isAlive() && old.id() == CharacterList.MONA && !p.monaPassiveUsed) {
            p.leaveItToMe = true;
            p.monaPassiveUsed = true;
        }
        p.active = index;
        Fighter f = p.front();
        if (f.id() == CharacterList.KAMISATO_AYAKA && f.effect(EffectType.Kamisato_Art_Senho) == null)
            f.effects.add(new Effect(EffectType.Kamisato_Art_Senho, 1));
        supports.onSwitchIn(p, f);
    }

    private void passTurn(PlayerState p, List<GameEvent> events) {
        if (state.phase != Phase.ACTION) return;
        if (!state.opponent(p).endedRound) state.turn = 1 - p.seat;
        events.add(new Announced(Announcement.TURN, state.turn, state.round));
    }

    private void checkDeaths(List<GameEvent> events) {
        for (int i = 0; i < 2; i++) {
            if (state.player(i).alive()) continue;
            state.phase = Phase.OVER;
            resolver.clear();
            events.add(new GameOver(1 - i));
            return;
        }
        for (int i = 0; i < 2; i++) {
            if (state.player(i).front().isAlive()) continue;
            resolver.pause();
            events.add(new ChoiceRequired(i));
        }
    }

    private void startRollPhase(List<GameEvent> events) {
        state.phase = Phase.ROLL;
        PlayerState me = state.localPlayer();
        rollDice(me);
        events.add(new Announced(Announcement.ROLL_PHASE, -1, state.round));
    }

    private void startActionPhase(List<GameEvent> events) {
        state.phase = Phase.ACTION;
        state.turn = Math.max(0, state.nextStarter);
        state.nextStarter = -1;
        events.add(new Announced(Announcement.ACTION_PHASE, -1, state.round));
        supports.actionPhase(state.player(state.turn));
        supports.actionPhase(state.player(1 - state.turn));
        events.add(new Announced(Announcement.TURN, state.turn, state.round));
    }

    private void endRound(PlayerState p, List<Element> leftover) {
        p.endedRound = true;
        supports.collect(p, leftover);
        p.dice.clear();
        if (state.nextStarter < 0) state.nextStarter = p.seat;
        PlayerState foe = state.opponent(p);
        resolver.add(ev -> ev.add(new Announced(Announcement.ENDING_ROUND, p.seat, state.round)));
        if (!foe.endedRound) {
            resolver.add(events -> passTurn(p, events));
            return;
        }
        // Phase de fin : même ordre sur les deux machines (le premier à avoir fini d'abord).
        resolver.add(ev -> ev.add(new Announced(Announcement.END_PHASE, -1, state.round)));
        for (int seat : new int[]{state.nextStarter, 1 - state.nextStarter}) endPhaseSteps(state.player(seat));
        resolver.add(this::newRound);
    }

    /** Les invocations agissent une par une : un K.O. suspend la file jusqu'au remplacement. */
    private void endPhaseSteps(PlayerState p) {
        resolver.add(events -> {
            List<Summon> list = new ArrayList<>(p.summons);
            // react() empile devant : on parcourt à l'envers pour garder l'ordre de pose.
            resolver.react(ev -> p.summons.removeIf(s -> s.usages <= 0));
            for (int i = list.size() - 1; i >= 0; i--) {
                Summon s = list.get(i);
                resolver.react(ev -> {
                    act(p, s, ev);
                    resolver.react(this::checkDeaths);
                });
            }
        });
        resolver.add(events -> supports.endPhase(p));
    }

    private void act(PlayerState p, Summon s, List<GameEvent> events) {
        PlayerState foe = state.opponent(p);
        Fighter target = foe.front();
        if (s.info == SummonInfo.REFLECTION) {
            s.usages = 0;
            target.applied.add(Element.HYDRO);
        } else {
            s.usages--;
        }
        events.add(new SummonActed(p.seat, p.summons.indexOf(s), s.info, foe.active));
        damage.hit(p, foe, foe.active, s.info.dmg, s.info.type, events);
        if (s.info == SummonInfo.SACRED_PEARL) skills.pierce(p, foe, target, 1, events);
    }

    private void newRound(List<GameEvent> events) {
        for (int i = 0; i < 2; i++) {
            PlayerState p = state.player(i);
            p.endedRound = false;
            p.monaPassiveUsed = false;
            p.switchReductions.forEach(CostReduction::newRound);
            for (Fighter f : p.fighters) {
                f.reductions.forEach(CostReduction::newRound);
                f.removeEffect(EffectType.FROZEN);
                f.removeEffect(EffectType.Kamisato_Art_Senho);
                Effect sword = f.effect(EffectType.Sacrificial_Sword);
                if (sword != null) sword.status = 0;
            }
            state.draw(p, 2);
        }
        state.round++;
        events.add(new Announced(Announcement.START_ROUND, -1, state.round));
        startRollPhase(events);
    }
}
