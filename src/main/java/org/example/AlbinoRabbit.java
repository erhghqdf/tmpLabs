package org.example;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.InputStream;
import java.util.Objects;

public class AlbinoRabbit extends BaseObject {
    private static final Image ALBINO_IMAGE;

    static {
        InputStream is = AlbinoRabbit.class.getResourceAsStream("/albino.png");
        ALBINO_IMAGE = new Image(Objects.requireNonNull(is));
    }

    public AlbinoRabbit(double x, double y) {
        super(x, y);
    }

    @Override
    protected Image getImage() {
        return ALBINO_IMAGE;
    }

    @Override
    public void rebuildVisualNode() {
        ImageView imageView = new ImageView(ALBINO_IMAGE);
        imageView.setFitHeight(45);
        imageView.setPreserveRatio(true);
        synchronized (this) {
            imageView.setX(this.x);
            imageView.setY(this.y);
        }
        this.visualNode = imageView;
    }
}
