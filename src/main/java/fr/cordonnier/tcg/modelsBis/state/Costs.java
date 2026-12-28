package fr.cordonnier.tcg.modelsBis.state;

import java.util.*;

/** Calculs sur les coûts et le paiement en dés. Aucun état. */
public final class Costs {
    private Costs() {}

    /** Coût après réductions. Les réductions réellement employées sont ajoutées à {@code used}. */
    public static List<Cost> reduce(List<Cost> base, List<CostReduction> reductions, List<CostReduction> used) {
        List<Cost> result = new ArrayList<>(base);
        for (CostReduction r : reductions) {
            if (r.usesLeft == 0) continue;
            for (int i = 0; i < result.size(); i++) {
                Cost c = result.get(i);
                boolean applies = c.element() != Element.ENERGY && c.qte() > 0
                        && (r.element == Element.UNALIGNED || c.element() == r.element);
                if (!applies) continue;
                result.set(i, new Cost(c.element(), c.qte() - 1));
                if (used != null) used.add(r);
                break;
            }
        }
        return result;
    }

    public static int diceCount(List<Cost> costs) {
        return costs.stream().filter(c -> c.element() != Element.ENERGY).mapToInt(Cost::qte).sum();
    }

    public static int energy(List<Cost> costs) {
        return costs.stream().filter(c -> c.element() == Element.ENERGY).mapToInt(Cost::qte).sum();
    }

    /** Vrai si la réserve permet de payer (pas forcément avec tous ses dés). */
    public static boolean canPay(List<Element> pool, List<Cost> costs) {
        List<Element> left = new ArrayList<>(pool);
        for (Cost c : costs) {
            if (c.element() == Element.UNALIGNED || c.element() == Element.MATCHING || c.element() == Element.ENERGY) continue;
            for (int i = 0; i < c.qte(); i++)
                if (!left.remove(c.element()) && !left.remove(Element.OMNI)) return false;
        }
        for (Cost c : costs) {
            if (c.element() != Element.MATCHING || c.qte() == 0) continue;
            Element best = null;
            for (Element e : Element.values()) {
                if (e.ordinal() >= Element.FACES) break;
                long n = left.stream().filter(d -> d == e || d == Element.OMNI).count();
                if (n >= c.qte() && (best == null || e != Element.OMNI)) { best = e; break; }
            }
            if (best == null) return false;
            for (int i = 0; i < c.qte(); i++)
                if (!left.remove(best)) left.remove(Element.OMNI);
        }
        int free = costs.stream().filter(c -> c.element() == Element.UNALIGNED).mapToInt(Cost::qte).sum();
        return left.size() >= free;
    }

    /** Vrai si la sélection paie exactement le coût. */
    public static boolean paysExactly(List<Element> selection, List<Cost> costs) {
        return selection.size() == diceCount(costs) && canPay(selection, costs);
    }
}
