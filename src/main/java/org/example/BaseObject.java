package org.example;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.text.Text;

public abstract class BaseObject implements IBehaviour {
    protected double x, y;
    protected Image image;

    public BaseObject(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Image getImage() {
        return image;
    }

    public Node getVisualNode() {
        Text text = new Text("*");
        text.setX(x);
        text.setY(y);
        applyStyle(text);
        return text;
    }

    protected abstract void applyStyle(Text text);
}