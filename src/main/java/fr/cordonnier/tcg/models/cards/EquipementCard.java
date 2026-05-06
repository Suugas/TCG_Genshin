package fr.cordonnier.tcg.models.cards;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.Character;

import java.util.List;

public class EquipementCard extends Card{
    private TypeEquipement type;
    @JsonIgnore
    public CostReduction costReductionRef = null;

    // Constructeur vide pour Jackson (JSON)
    public EquipementCard() throws Exception {
        super();
    }

    // 1. Le constructeur de copie spécifique à Summons
    public EquipementCard(EquipementCard s) {
        super(s); // Appelle Card(Card c) pour copier l'ID, le nom et le coût
    }

    // 2. On écrase la méthode copier()
    @Override
    public EquipementCard copier() {
        // Renvoie un vrai objet Summons !
        EquipementCard c = new EquipementCard(this);
        c.setType(this.type);
        return c;
    }

    public void executerCarte(Player p, Plateau plt, App app, Character c) {
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        plt.cardClicked = false;

        // ✅ Même correction
        List<Cost> coutEffectif = Cost.appliquerReduction(this.getCost(), p.getFront().getData().costReductions);

        Runnable action = () -> {
            p.useCard(this, plt, app, c);
            plt.updateMainP(app, p);
            plt.updateCharac(app, () -> {});
        };

        if (Cost.calculerQte(coutEffectif) == 0) {
            action.run();
        } else if (DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) != null
                || coutEffectif.getFirst().getElement() == Element.MATCHING) {
            app.displayDiceSelector(p, coutEffectif, true, action);
        } else {
            System.out.println("Vous n'avez pas assez de dés pour jouer la carte " + this.getName());
        }
    }

    @Override
    public void activation(Player p, Plateau plt, App app, Card card, Character charac) {
        switch (super.getId()) {

            // Wine-Stained Tricorne
            case 2004 -> {
                CostReduction reduction = new CostReduction(
                        List.of(new Cost(Element.HYDRO, 1)),
                        1,
                        1
                );
                charac.getData().costReductions.add(reduction);
                this.costReductionRef = reduction;
            }

            // Broken Rime's Echo
            case 2005 -> {
                CostReduction reduction = new CostReduction(
                        List.of(new Cost(Element.CRYO, 1)),
                        1,
                        1
                );
                charac.getData().costReductions.add(reduction);
                this.costReductionRef = reduction;
            }
            // Blizzard Strayer
            case 2006 -> {
                // 1. Réduction de 1 dé CRYO par manche
                CostReduction reduction = new CostReduction(
                        List.of(new Cost(Element.CRYO, 1)),
                        1,
                        1
                );
                charac.getData().costReductions.add(reduction);
                this.costReductionRef = reduction;
            }
            // Heart of Depth
            case 2007 -> {
                CostReduction reduction = new CostReduction(
                        List.of(new Cost(Element.HYDRO, 1)),
                        1,
                        1
                );
                charac.getData().costReductions.add(reduction);
                this.costReductionRef = reduction;
            }
        }
    }

    public TypeEquipement getType() {
        return type;
    }
    public void setType(TypeEquipement type) {
        this.type = type;
    }
}
