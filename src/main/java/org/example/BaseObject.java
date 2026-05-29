package org.example;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.Serializable;

public abstract class BaseObject implements IBehaviour, Serializable {
    protected double x, y;
    private int id;
    private long birthTime;
    private long lifeTime;

    private transient BaseAI aiThread;
    protected transient Node visualNode;

    public BaseObject(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public synchronized double getX() { return x; }
    public synchronized void setX(double x) { this.x = x; }

    public synchronized double getY() { return y; }
    public synchronized void setY(double y) { this.y = y; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public long getBirthTime() { return birthTime; }
    public void setBirthTime(long birthTime) { this.birthTime = birthTime; }

    public long getLifeTime() { return lifeTime; }
    public void setLifeTime(long lifeTime) { this.lifeTime = lifeTime; }

    public BaseAI getAiThread() { return aiThread; }
    public void setAiThread(BaseAI aiThread) { this.aiThread = aiThread; }

    public Node getVisualNode() {
        if (visualNode == null) {
            ImageView imageView = new ImageView(getImage());
            imageView.setFitHeight(45);
            imageView.setPreserveRatio(true);
            visualNode = imageView;
            updateVisualPosition();
        }
        return visualNode;
    }

    public void updateVisualPosition() {
        if (visualNode instanceof ImageView) {
            ImageView iv = (ImageView) visualNode;
            synchronized (this) {
                iv.setX(x);
                iv.setY(y);
            }
        }
    }

    protected abstract Image getImage();
}
