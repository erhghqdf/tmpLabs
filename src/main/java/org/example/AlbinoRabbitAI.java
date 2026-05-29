package org.example;

public class AlbinoRabbitAI extends BaseAI {
    private double dx = 3.0;

    public AlbinoRabbitAI(BaseObject rabbit, Habitat habitat) {
        super(rabbit, habitat);
    }

    @Override
    protected Object getLock() {
        return habitat.getAlbinoLock();
    }

    @Override
    protected boolean isAIActive() {
        return habitat.isAlbinoAIActive();
    }

    @Override
    protected void move() {
        double nextX = rabbit.getX() + dx;

        if (nextX < 0) {
            dx = -dx;
            nextX = 0;
        } else if (nextX > habitat.getWidth() - 45) {
            dx = -dx;
            nextX = habitat.getWidth() - 45;
        }

        rabbit.setX(nextX);
    }
}
