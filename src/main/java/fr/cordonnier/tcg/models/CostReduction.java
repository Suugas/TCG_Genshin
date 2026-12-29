package fr.cordonnier.tcg.models;

import java.util.List;
import java.util.ArrayList;

public class CostReduction {
    private List<Cost> reduction;
    private int usesLeft; // nombre d'utilisations restantes (-1 = infini)
    private int usesPerRound; // 0 = pas de recharge auto, -1 = infini, N = N uses par round


    public CostReduction(List<Cost> reduction, int usesLeft,  int usesPerRound) {
        this.reduction = reduction;
        this.usesLeft = usesLeft;
        this.usesPerRound = usesPerRound;

    }

    // Appelé après chaque utilisation
    public void consommer() {
        if (usesLeft > 0) usesLeft--;
    }

    // Appelé en début de round pour recharger (ex: "Once per Round")
    public void recharger(int uses) {
        this.usesLeft = uses;
    }

    // Recharge automatique selon la règle de la carte
    public void nouveauRound() {
        if (usesPerRound == -1) usesLeft = -1;      // infini
        else if (usesPerRound > 0) usesLeft = usesPerRound; // N par round
        // si usesPerRound == 0 : on ne recharge pas (effet one-shot permanent)
    }

    public boolean estDisponible() {
        return usesLeft != 0; // -1 = infini, >0 = disponible
    }

    public List<Cost> getReduction() { return reduction; }
    public int getUsesLeft() { return usesLeft; }
    public void setUsesLeft(int usesLeft) { this.usesLeft = usesLeft; }
}