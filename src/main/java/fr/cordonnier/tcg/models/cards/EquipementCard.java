package fr.cordonnier.tcg.models.cards;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.scene.layout.StackPane;

import java.util.List;

public class EquipementCard extends Card{
    private TypeEquipement type;
    @JsonIgnore
    public CostReduction costReductionRef = null;

    // Constructeur vide pour Jackson (JSON)
    public EquipementCard() throws Exception {
        super();
    }

    public EquipementCard(int id, String name, String description, boolean drawable, List<Cost> cost, TypeEquipement type) throws Exception
    {
        super(
                id,
                name,
                description,
                drawable,
                cost
        );
        this.type = type;
    }

    // 1. Le constructeur de copie spécifique à Summons
    public EquipementCard(EquipementCard s) {
        super(s); // Appelle Card(Card c) pour copier l'ID, le nom et le coût
    }

    // 2. On écrase la méthode copier()
    @Override
    public EquipementCard copier()
    {
        // Renvoie un vrai objet Summons !
        EquipementCard c = new EquipementCard(this);
        c.setType(this.type);
        return c;
    }

    @Override
    public void executerCarte(Player p, Jeu jeu, Card card, Character c)
    {
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        jeu.plt.cardClicked = false;

        // ✅ Même correction
        List<Cost> coutEffectif = Cost.appliquerReduction(this.getCost(), p.getFront().costReductions);

        Runnable action = () -> {
            String carte = "null";
            String character = "null";
            if (card != null) carte = (jeu.getPlayerHoldCard(card) == jeu.p1 ? 0 : 1) + ":" + jeu.getProvenanceCard(card) + ":" + card.getId();
            if (c != null) character = jeu.getPlayerHoldCharac(c) + ":" + c.id;
            jeu.sendToNet("card." + getId() + "." + carte + "." + character);
            afterExec(p, jeu, card, c).run();
        };

        if (Cost.calculerQte(coutEffectif) == 0) {
            action.run();
        } else if (DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) != null
                || coutEffectif.getFirst().getElement() == Element.MATCHING) {
            jeu.displayDiceSelector(p, coutEffectif, true, action, getDescription());
        } else {
            System.out.println("Vous n'avez pas assez de dés pour jouer la carte " + this.getName());
        }
    }

    @Override
    public Runnable afterExec(Player p, Jeu jeu, Card card, Character charac)
    {
        return () -> {
            jeu.plt.displayPlayingCard(this, p, jeu, () -> {
                p.useCard(this, jeu, charac);
                jeu.plt.updateMainP(jeu, p);
                jeu.plt.updateCharac(jeu, () -> {
                });
            });
        };
    }

    public void activation(Player p, Jeu jeu, Card card, Character c)
    {}

    public void onStartEndPhase(Player p, Jeu jeu)
    {}

    public TypeEquipement getType() {
        return type;
    }
    public void setType(TypeEquipement type) {
        this.type = type;
    }
}
