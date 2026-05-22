package org.example;

public abstract class BaseAI extends Thread {
    protected final BaseObject rabbit;
    protected final Habitat habitat;
    protected volatile boolean running = true;

    public BaseAI(BaseObject rabbit, Habitat habitat) {
        this.rabbit = rabbit;
        this.habitat = habitat;
        setDaemon(true);
    }

    public void terminate() {
        running = false;
        this.interrupt();
    }

    @Override
    public void run() {
        while (running) {
            try {
                checkPause();
                if (!running) break;
                move();
                Thread.sleep(20);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private void checkPause() throws InterruptedException {
        synchronized (getLock()) {
            while (running && (!habitat.isSimulationRunning() || !isAIActive())) {
                getLock().wait();
            }
        }
    }

    protected abstract Object getLock();
    protected abstract boolean isAIActive();
    protected abstract void move();
}
