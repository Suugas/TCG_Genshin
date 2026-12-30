package fr.cordonnier.tcg.models.cards.events;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Dice;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.cards.Summons;
import fr.cordonnier.tcg.models.character.Character;

import java.util.List;

public class _3000 extends EventCard {

    public _3000() throws Exception {
        super(
                3000,
                "\"A Blessing From 'M'\"",
                "Select a summon on your side to discard, convert its Usage(s) into up to 2 basic Elemental Dice of different types. If its usage count is no less than 3, then heal the most damaged character on your side for 2 HP.",
                true,
                List.of(new Cost(Element.MATCHING, 0))
        );
    }

    @Override
    public void onPlay(Player p, GameEngine engine, Card ca, Character charac) {
        Summons card = (Summons)ca;
        System.out.println("Carte 3000");
        int nbD = ((Summons)card).getDuration();

        // GAIN des DES
        Dice d1 = new Dice(Dice.lancer());
        if (nbD > 1) {
            System.out.println("2 durée");
            Dice d2 = new Dice(Dice.lancer());
            while (d2.getFace() == d1.getFace()) d2 = new Dice(Dice.lancer());
            p.getPool().getPool().add(d2);
        }
        p.getPool().getPool().add(d1);

        // HEAL
        if (nbD >= 3) {
            System.out.println("heal");
            Character persoAHeal = p.getFront();
            for (Character c: p.getCharac()) if (c.pv < persoAHeal.pv) persoAHeal = c;
            persoAHeal.pv += 2;
        }
        p.getSum().remove(card);
        engine.board().updateSumm(engine, p);
        engine.board().updatePool(p, engine);
        engine.board().updateCharac(engine, () -> {});
    }

}