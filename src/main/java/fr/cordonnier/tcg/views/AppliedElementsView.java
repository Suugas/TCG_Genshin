package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.character.Character;
import javafx.scene.layout.HBox;
import fr.cordonnier.tcg.utils.*;

public class AppliedElementsView extends HBox {
    public AppliedElementsView(Character c) {

        HBox res = this;
        setSpacing(3);
        if (c.getElementApplied().contains(Element.PYRO)) res.getChildren().add(Element.PYRO.getVisul());
        if (c.getElementApplied().contains(Element.HYDRO)) res.getChildren().add(Element.HYDRO.getVisul());
        if (c.getElementApplied().contains(Element.ANEMO)) res.getChildren().add(Element.ANEMO.getVisul());
        if (c.getElementApplied().contains(Element.ELECTRO)) res.getChildren().add(Element.ELECTRO.getVisul());
        if (c.getElementApplied().contains(Element.DENDRO)) res.getChildren().add(Element.DENDRO.getVisul());
        if (c.getElementApplied().contains(Element.CRYO)) res.getChildren().add(Element.CRYO.getVisul());
        if (c.getElementApplied().contains(Element.GEO)) res.getChildren().add(Element.GEO.getVisul());
    }
}
