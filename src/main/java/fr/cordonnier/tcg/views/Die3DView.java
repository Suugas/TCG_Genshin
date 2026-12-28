package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.Element;
import fr.cordonnier.tcg.utils.Dice3D;
import javafx.animation.*;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.MeshView;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

/** Dé octaédrique en 3D. */
public class Die3DView extends Group {
    private final MeshView mesh = Dice3D.createOctahedron(40f);
    private final Rotate rx = new Rotate(0, Rotate.X_AXIS);
    private final Rotate ry = new Rotate(0, Rotate.Y_AXIS);
    private Element face;

    public Die3DView(Element face) {
        this.face = face;
        mesh.getTransforms().addAll(rx, ry, new Rotate(0, Rotate.Z_AXIS));
        getChildren().add(mesh);
    }

    public void tint(Color color) { ((PhongMaterial) mesh.getMaterial()).setDiffuseColor(color); }

    private double[] targetAngles() {
        double x = 1080, y = 1080;
        switch (face) {
            case ANEMO -> { x -= 35; y -= 45; }
            case GEO -> { x -= 35; y -= 135; }
            case PYRO -> { x -= 35; y += 135; }
            case CRYO -> { x -= 35; y += 45; }
            case DENDRO -> { x += 35; y -= 45; }
            case ELECTRO -> { x += 35; y -= 135; }
            case HYDRO -> { x += 35; y += 135; }
            case OMNI -> { x += 35; y += 45; }
            default -> { }
        }
        return new double[]{x, y};
    }

    public void showFace() {
        double[] a = targetAngles();
        rx.setAngle(a[0] % 360);
        ry.setAngle(a[1] % 360);
    }

    public void throwTo(double startX, double startY, double x, double y, Runnable done) {
        double[] a = targetAngles();
        setTranslateX(startX);
        setTranslateY(startY);
        TranslateTransition flight = new TranslateTransition(Duration.seconds(1.5), this);
        flight.setToX(x);
        flight.setToY(y);
        Timeline spin = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(rx.angleProperty(), rx.getAngle()), new KeyValue(ry.angleProperty(), ry.getAngle())),
                new KeyFrame(Duration.seconds(1.5), new KeyValue(rx.angleProperty(), a[0]), new KeyValue(ry.angleProperty(), a[1])));
        finish(new ParallelTransition(flight, spin), done);
    }

    public void rethrow(Element newFace, Runnable done) {
        face = newFace;
        double[] a = targetAngles();
        TranslateTransition hop = new TranslateTransition(Duration.seconds(0.8), this);
        hop.setByY(-80);
        hop.setAutoReverse(true);
        hop.setCycleCount(2);
        Timeline spin = new Timeline(new KeyFrame(Duration.seconds(0.8),
                new KeyValue(rx.angleProperty(), a[0]), new KeyValue(ry.angleProperty(), a[1])));
        finish(new ParallelTransition(hop, spin), done);
    }

    private void finish(ParallelTransition animation, Runnable done) {
        animation.setOnFinished(e -> ended(done));
        animation.play();
    }

    private void ended(Runnable done) {
        showFace();
        done.run();
    }
}
