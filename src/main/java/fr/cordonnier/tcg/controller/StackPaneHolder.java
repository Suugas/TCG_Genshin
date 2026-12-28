package fr.cordonnier.tcg.controller;

import javafx.scene.Node;
import javafx.scene.layout.StackPane;

/** Regroupe plusieurs nœuds d'un même écran superposé sans bloquer le fond. */
class StackPaneHolder extends StackPane {
    StackPaneHolder(Node... nodes) {
        super(nodes);
        setPickOnBounds(false);
    }
}
