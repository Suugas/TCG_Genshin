package fr.cordonnier.tcg.models.cards.supports;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.models.cards.TypeSupport;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.effect.effects.Workout;

import java.util.List;

public class _4001 extends SupportCard {

    public _4001() throws Exception {
        super(
                4001,
                "Collective of Plenty",
                "When your character prepares a Skill: This character gains 3 Workout.\n" +
                        "After your character switches to become the active character: This character gains 2 Workout.\n" +
                        "(When Workout stacks reach 3, heal for 1 HP. When stacks reach 5, deal +1 DMG)",
                true,
                List.of(new Cost(Element.UNALIGNED, 3)),
                0, -1,
                TypeSupport.LOCATION
        );
    }

    @Override
    public void nouveauTour(Player p, GameEngine engine, Runnable actionFin) {
        if (duration > 0) duration -= 1;
        actionFin.run(); // ✅ BUG FIX — ne jamais oublier d'appeler actionFin
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card card, Character c) {
        // La carte est passive — aucune action immédiate à l'activation
        engine.board().updateSupp(engine, p);
    }

    // ✅ Quand un personnage utilise une compétence : +3 stacks Workout
    @Override
    public void onSkillUsed(String skillId, Character user, Player p, GameEngine engine) {
        appliquerWorkout(user, 3, engine, p);
    }

    // ✅ Quand un personnage devient actif : +2 stacks Workout
    @Override
    public void onSwitchIn(Character c, Player p, GameEngine engine) {
        appliquerWorkout(c, 2, engine, p);
    }

    private void appliquerWorkout(Character c, int stacks, GameEngine engine, Player p) {
        Workout workout = (Workout) c.getEffect(EffectType.WORKOUT);
        if (workout == null) {
            workout = new Workout();
            c.listEffect.add(workout);
        }
        workout.appliquerStacks(stacks, c);
        if (engine != null) engine.board().updateCharac(engine, () -> {});
    }
}