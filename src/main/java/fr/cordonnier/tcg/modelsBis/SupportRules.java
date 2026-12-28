package fr.cordonnier.tcg.modelsBis;

import fr.cordonnier.tcg.modelsBis.state.*;
import java.util.*;

/** Réactions des cartes Soutien aux évènements de la partie. */
final class SupportRules {
    private final GameState state;
    /** Choix en attente (Masters of the Night-Wind), pour le joueur local uniquement. */
    final Deque<List<CardInfo>> cardChoices = new ArrayDeque<>();

    SupportRules(GameState state) { this.state = state; }

    private static boolean has(PlayerState p, CardInfo card) {
        return p.supports.stream().anyMatch(s -> s.card == card);
    }

    private void workout(Fighter f, int stacks) {
        Effect e = f.effect(EffectType.WORKOUT);
        if (e == null) f.effects.add(e = new Effect(EffectType.WORKOUT, 0));
        if (e.status == 2) return;
        e.value += stacks;
        if (e.value >= 3 && e.status == 0) {
            f.heal(1);
            e.status = 1;
        }
    }

    void onSkillUsed(PlayerState p, Fighter user) {
        if (has(p, CardInfo.COLLECTIVE_OF_PLENTY) && user.isAlive()) workout(user, 3);
    }

    void onSwitchIn(PlayerState p, Fighter f) {
        if (has(p, CardInfo.COLLECTIVE_OF_PLENTY)) workout(f, 2);
        Effect feather = f.effect(EffectType.Flower_Feather);
        if (feather != null) {
            if (--feather.value <= 0) f.effects.remove(feather);
            state.createDie(p, f.info.element);
        }
    }

    void onDiscard(PlayerState p) {
        for (Support s : p.supports) {
            if (s.card != CardInfo.FLOWER_FEATHER_CLAN || ++s.counter < 2) continue;
            s.counter = 0;
            Fighter next = p.fighters.get(p.nextAlive());
            Effect feather = next.effect(EffectType.Flower_Feather);
            if (feather == null) next.effects.add(new Effect(EffectType.Flower_Feather, 1));
            else feather.value++;
        }
    }

    /** Liben ramasse un dé de chaque type parmi les dés inutilisés (3 au maximum). */
    void collect(PlayerState p, List<Element> leftover) {
        for (Support s : p.supports) {
            if (s.card != CardInfo.LIBEN) continue;
            for (Element e : leftover)
                if (e != Element.OMNI && s.collected.size() < 3 && s.collected.add(e)) s.counter++;
        }
    }

    void endPhase(PlayerState p) {
        for (Support s : new ArrayList<>(p.supports)) {
            switch (s.card) {
                case NIGHT_WIND_MASTERS -> { if (s.counter > 0) s.counter--; }
                case TIMMIE -> s.counter++;
                case PEOPLE_OF_THE_SPRINGS -> { if (--s.counter <= 0) p.supports.remove(s); }
                case LIYUE_HARBOR -> {
                    state.draw(p, 2);
                    if (--s.counter <= 0) p.supports.remove(s);
                }
                case DAWN_WINERY -> s.counter = 2;
                default -> { }
            }
        }
    }

    void actionPhase(PlayerState p) {
        for (Support s : new ArrayList<>(p.supports)) {
            switch (s.card) {
                case PAIMON, LIU_SU -> {
                    omni(p, 2);
                    if (--s.counter <= 0) p.supports.remove(s);
                }
                case LIBEN -> {
                    if (s.counter < 3) continue;
                    omni(p, 2);
                    p.supports.remove(s);
                    state.draw(p, 2);
                }
                case TIMMIE -> {
                    if (s.counter < 3) continue;
                    omni(p, 1);
                    p.supports.remove(s);
                    state.draw(p, 1);
                }
                case NIGHT_WIND_MASTERS -> {
                    if (s.counter > 0) continue;
                    p.supports.remove(s);
                    offerSupports(p);
                }
                default -> { }
            }
        }
    }

    private void omni(PlayerState p, int n) {
        for (int i = 0; i < n; i++) state.createDie(p, Element.OMNI);
    }

    /** L'adversaire recevra une carte, sans que l'on sache laquelle. */
    private void offerSupports(PlayerState p) {
        if (p.handCount >= PlayerState.MAX_HAND) return;
        p.handCount++; // place réservée tout de suite, sur les deux machines
        if (!p.local) return;
        List<CardInfo> pool = Arrays.stream(CardInfo.values())
                .filter(c -> c.kind == CardInfo.Kind.SUPPORT && Costs.diceCount(c.cost) == 2).toList();
        List<CardInfo> offer = new ArrayList<>();
        for (int i = 0; i < 3; i++) offer.add(pool.get(state.random.nextInt(pool.size())));
        cardChoices.add(offer);
    }
}
