package org.example;

import java.util.Random;

public class AlbinoRabbitAI extends BaseAI {
    private double dx;
    private double dy;
    private final Random random = new Random();
    private int steps = 0;

    public AlbinoRabbitAI(BaseObject rabbit, Habitat habitat) {
        super(rabbit, habitat);
        changeDirection();
    }

    private void changeDirection() {
        double angle = random.nextDouble() * 2 * Math.PI;
        double speed = 2.0;
        dx = Math.cos(angle) * speed;
        dy = Math.sin(angle) * speed;
        steps = random.nextInt(30) + 20;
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
        if (steps <= 0) {
            changeDirection();
        }
        steps--;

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
