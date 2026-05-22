package org.example;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public abstract class BaseObject implements IBehaviour {
    protected double x, y;
    private int id;
    private long birthTime;
    private long lifeTime;
    private BaseAI aiThread;

    public BaseObject(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public long getBirthTime() { return birthTime; }
    public void setBirthTime(long birthTime) { this.birthTime = birthTime; }

    public long getLifeTime() { return lifeTime; }
    public void setLifeTime(long lifeTime) { this.lifeTime = lifeTime; }

    public BaseAI getAiThread() { return aiThread; }
    public void setAiThread(BaseAI aiThread) { this.aiThread = aiThread; }

    public Node getVisualNode() {
        ImageView imageView = new ImageView(getImage());
        imageView.setX(x);
        imageView.setY(y);
        imageView.setFitHeight(45);
        imageView.setPreserveRatio(true);
        return imageView;
    }

    protected abstract Image getImage();
}
