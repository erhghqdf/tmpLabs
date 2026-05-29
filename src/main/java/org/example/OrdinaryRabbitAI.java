package org.example;

import java.util.Random;

public class OrdinaryRabbitAI extends BaseAI {
    private double dx;
    private double dy;
    private final Random random = new Random();
    private long lastDirectionChangeTime = 0;
    private final long changeIntervalMillis = 2000;

    public OrdinaryRabbitAI(BaseObject rabbit, Habitat habitat) {
        super(rabbit, habitat);
        changeDirection();
    }

    private void changeDirection() {
        double angle = random.nextDouble() * 2 * Math.PI;
        double speed = 3.0;
        dx = Math.cos(angle) * speed;
        dy = Math.sin(angle) * speed;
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
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastDirectionChangeTime >= changeIntervalMillis) {
            changeDirection();
            lastDirectionChangeTime = currentTime;
        }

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
