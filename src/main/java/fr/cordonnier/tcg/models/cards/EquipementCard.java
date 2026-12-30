package fr.cordonnier.tcg.models.cards;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.views.*;

import fr.cordonnier.tcg.modelsBis.CommandCodec;
import fr.cordonnier.tcg.modelsBis.commands.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.character.Skill;
import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.models.effect.EffectTag;
import fr.cordonnier.tcg.models.effect.EffectType;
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
        // Recréer la bonne sous-classe, sinon son onPlay est perdu (notamment chez l'adversaire).
        try {
            if (Card.getCard(getId()) instanceof EquipementCard carte) return carte;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        EquipementCard c = new EquipementCard(this);
        c.setType(this.type);
        return c;
    }

    @Override
    public void executerCarte(Player p, GameEngine engine, Card card, Character c)
    {
        if (this.affichageInGame != null) {
            this.affichageInGame.getChildren().removeIf(n -> "MENU_ACTION".equals(n.getId()));
        }
        engine.board().cardClicked = false;

        // ✅ Même correction
        List<Cost> coutEffectif = Cost.appliquerReduction(this.getCost(), p.getFront().costReductions);

        Runnable action = () -> {
            engine.sendToNet((CommandCodec.useCard(getId(), card, c, engine)));
            afterExec(p, engine, card, c).run();
        };

        if (Cost.calculerQte(coutEffectif) == 0) {
            action.run();
        } else if (DicePool.rechercherDices(coutEffectif, p.getPool().getPool(), p) != null
                || coutEffectif.getFirst().getElement() == Element.MATCHING) {
            engine.displayDiceSelector(p, coutEffectif, true, action, new CardDescriptionView(this));
        } else {
            System.out.println("Vous n'avez pas assez de dés pour jouer la carte " + this.getName());
        }
    }

    @Override
    public Runnable afterExec(Player p, GameEngine engine, Card card, Character charac)
    {
        return () -> {
            engine.board().displayPlayingCard(this, p, engine, () -> {
                p.useCard(this, engine, charac);
                engine.board().updateMainP(engine, p);
                engine.board().updateCharac(engine, () -> {
                });
            });
        };
    }

    public void onPlay(Player p, GameEngine engine, Card card, Character c)
    {}

    public void onStartEndPhase(Player p, GameEngine engine)
    {}

    /** Personnages sur lesquels la carte peut être jouée. */
    public boolean peutCibler(Character c) {
        return true;
    }

    /** Faux pour une carte à usage unique qui ne reste pas sur le personnage. */
    public boolean seFixe() {
        return true;
    }

    public TypeEquipement getType() {
        return type;
    }
    public void setType(TypeEquipement type) {
        this.type = type;
    }
}
