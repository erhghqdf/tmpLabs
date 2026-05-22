package org.example;

import javafx.scene.image.Image;
import java.io.InputStream;
import java.util.Objects;

public class OrdinaryRabbit extends BaseObject {
    private static final Image ORDINARY_IMAGE;

    static {
        InputStream is = OrdinaryRabbit.class.getResourceAsStream("/ordinary.png");
        ORDINARY_IMAGE = new Image(Objects.requireNonNull(is));
    }

    public OrdinaryRabbit(double x, double y) { super(x, y); }

    @Override
    protected Image getImage() { return ORDINARY_IMAGE; }
}
