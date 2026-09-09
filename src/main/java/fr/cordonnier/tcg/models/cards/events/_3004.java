package fr.cordonnier.tcg.models.cards.events;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Dice;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EventCard;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.jeu.Jeu;

import java.util.List;

public class _3004 extends EventCard {

    public _3004() throws Exception {
        super(
                3004,
                "Wooden Toy Sword",
                "Heals the target character for 2 HP and creates 2 basic Elemental Dice.",
                true,
                List.of(new Cost(Element.MATCHING, 1))
        );
    }

    @Override
    public void activation(Player p, Jeu jeu, Card ca, Character charac) {
        // Le personnage cible est passé via le paramètre `ca`
        // (même principe que la carte 3000 qui reçoit une Summons)
        // Ici on cast en Character
        Character cible = charac;

        // 1. Heal de 2 PV (sans dépasser le max)
        int nouveauxHp = Math.min(
                cible.pv + 2,
                cible.pvMax
        );
        cible.pv = nouveauxHp;

        // 2. Générer 2 dés élémentaires aléatoires
        Dice d1 = new Dice(Dice.lancer());
        Dice d2 = new Dice(Dice.lancer());
        p.getPool().getPool().add(d1);
        p.getPool().getPool().add(d2);

        // 3. Mise à jour de l'affichage
        jeu.plt.updateCharac(jeu, () -> {});
        jeu.plt.updatePool(p, jeu);
    }

}