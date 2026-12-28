package fr.cordonnier.tcg.views;

public class GameOverView extends ChoiceDialogView {
    public GameOverView(boolean won) { super(won ? "Victoire !" : "Défaite"); }
}
