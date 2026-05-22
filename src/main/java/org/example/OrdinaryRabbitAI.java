package org.example;

public class OrdinaryRabbitAI extends BaseAI {
    private double dx = 1.5;
    private double dy = 1.5;

    public OrdinaryRabbitAI(BaseObject rabbit, Habitat habitat) {
        super(rabbit, habitat);
    }

    @Override
    protected Object getLock() {
        return habitat.getOrdinaryLock();
    }

    @Override
    protected boolean isAIActive() {
        return habitat.isOrdinaryAIActive();
    }

    @Override
    protected void move() {
        double nextX = rabbit.getX() + dx;
        double nextY = rabbit.getY() + dy;

        if (nextX < 0 || nextX > habitat.getWidth() - 45) {
            dx = -dx;
            nextX = rabbit.getX() + dx;
        }
        if (nextY < 0 || nextY > habitat.getHeight() - 45) {
            dy = -dy;
            nextY = rabbit.getY() + dy;
        }

        rabbit.setX(nextX);
        rabbit.setY(nextY);
    }
}
