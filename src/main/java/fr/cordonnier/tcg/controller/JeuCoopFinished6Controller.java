package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.GameEvent;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.SupportCard;
import fr.cordonnier.tcg.utils.ActionManager;
import fr.cordonnier.tcg.utils.Announcer;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import java.util.ArrayList;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopFinished6Controller implements EventHandler<javafx.event.ActionEvent> {
    private final java.lang.Runnable finAction;
    private final fr.cordonnier.tcg.models.jeu.JeuCoop owner;

    public JeuCoopFinished6Controller(java.lang.Runnable finAction, fr.cordonnier.tcg.models.jeu.JeuCoop owner) {
        this.finAction = finAction;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent ev) {
                        ActionManager actionSupport = new ActionManager();

                        for (Player p : owner.plt.listPlayers) {
                            for (SupportCard s : new ArrayList<>(p.getSup())) {
                                final SupportCard card = s;
                                final Player joueur = p;
                                actionSupport.ajouterAction(fin -> card.onEvent(new GameEvent.ActionPhaseStart(joueur, owner, fin)));
                            }
                        }
                        actionSupport.jouerProchaineAction(() -> {
                            if (owner.nextPlayer == null) return;
                            Announcer.getAnnouncer(Announcer.TURN, owner, owner.nextPlayer);
                            owner.gameState = 1;
                            owner.nextPlayer.playing = true;
                            owner.nextPlayer.skillState = 1;
                            owner.nextPlayer = null;
                            owner.plt.getPlayingPlayer().getFront().displaySkillCharac(owner.plt.getPlayingPlayer(), owner);
                            owner.plt.updateSablier(owner);
                            owner.plt.updatePlat(owner);
                            owner.plt.updateMain(owner);
                            if (finAction != null) finAction.run();
                        });
    }
}
