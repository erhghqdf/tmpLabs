package org.example;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.InputStream;
import java.util.Objects;

public class OrdinaryRabbit extends BaseObject {
    private static final Image ORDINARY_IMAGE;

    static {
        InputStream is = OrdinaryRabbit.class.getResourceAsStream("/ordinary.png");
        ORDINARY_IMAGE = new Image(Objects.requireNonNull(is));
    }

    public OrdinaryRabbit(double x, double y) {
        super(x, y);
    }

    @Override
    protected Image getImage() {
        return ORDINARY_IMAGE;
    }

    @Override
    public void rebuildVisualNode() {
        ImageView imageView = new ImageView(ORDINARY_IMAGE);
        imageView.setFitHeight(45);
        imageView.setPreserveRatio(true);
        synchronized (this) {
            imageView.setX(this.x);
            imageView.setY(this.y);
        }
        this.visualNode = imageView;
    }
}
