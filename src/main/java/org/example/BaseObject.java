package org.example;

import javafx.scene.image.Image;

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

    public javafx.scene.Node getVisualNode() {
        javafx.scene.text.Text text = new javafx.scene.text.Text("*");
        text.setX(x);
        text.setY(y);
        applyStyle(text);
        return text;
    }

    protected abstract void applyStyle(javafx.scene.text.Text text);
}