package fr.cordonnier.tcg.models.cards;

import fr.cordonnier.tcg.App;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.Character;

public class EquipementCard extends Card{
    private TypeEquipement type;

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
        // 1. Nettoyage : On ferme le menu de la carte s'il est ouvert et on retire la zone
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        plt.cardClicked = false;

        // ACTION a éxécuté à la fin
        Runnable action = () -> {
            p.useCard(this, plt, app, c);
            plt.updateMainP(app, p);
            plt.updateCharac(app, () -> {});
        };

        // 2. La logique de coût et d'activation
        if (Cost.calculerQte(cost) == 0) {
            action.run();
        } else if (DicePool.rechercherDices(cost, p.getPool().getPool(), p) != null || cost.getFirst().getElement() == Element.MATCHING) {

            app.displayDiceSelector(p, this.getCost(), true, action);
        }else {
            System.out.println("Vous n'avez pas assez de dés pour jouer la carte " + this.getName());
        }
    }


    public void activation(Player p, Plateau plt, App app, Card card) {

    }

    public TypeEquipement getType() {
        return type;
    }
    public void setType(TypeEquipement type) {
        this.type = type;
    }
}
