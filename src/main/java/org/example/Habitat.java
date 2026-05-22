package org.example;

import java.util.List;

public class Habitat {
    private final int width;
    private final int height;
    private double birthProbability = 0.5;
    private int maxAlbinoPercent = 20;
    private boolean isRunning = false;
    private long startTime;
    private long lastUpdateSecond = -1;
    private long pausedSeconds = 0;
    private long totalElapsedSeconds = 0;
    private double birthPeriodOrdinary = 2.0;
    private double birthPeriodAlbino = 3.0;
    private long lifeTimeOrdinary = 5;
    private long lifeTimeAlbino = 7;

    private final Object ordinaryLock = new Object();
    private final Object albinoLock = new Object();
    private boolean isOrdinaryAIActive = true;
    private boolean isAlbinoAIActive = true;
    private int priorityOrdinary = Thread.NORM_PRIORITY;
    private int priorityAlbino = Thread.NORM_PRIORITY;

    public Habitat(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public Object getOrdinaryLock() { return ordinaryLock; }
    public Object getAlbinoLock() { return albinoLock; }

    public boolean isSimulationRunning() { return isRunning; }
    public boolean isOrdinaryAIActive() { return isOrdinaryAIActive; }
    public boolean isAlbinoAIActive() { return isAlbinoAIActive; }

    public void setOrdinaryAIActive(boolean active) {
        synchronized (ordinaryLock) {
            this.isOrdinaryAIActive = active;
            if (active && isRunning) {
                ordinaryLock.notifyAll();
            }
        }
    }

    public void setAlbinoAIActive(boolean active) {
        synchronized (albinoLock) {
            this.isAlbinoAIActive = active;
            if (active && isRunning) {
                albinoLock.notifyAll();
            }
        }
    }

    public void setPriorityOrdinary(int priority) {
        this.priorityOrdinary = priority;
        for (BaseObject obj : ObjectManager.getInstance().getObjects()) {
            if (obj instanceof OrdinaryRabbit && obj.getAiThread() != null) {
                obj.getAiThread().setPriority(priority);
            }
        }
    }

    public void setPriorityAlbino(int priority) {
        this.priorityAlbino = priority;
        for (BaseObject obj : ObjectManager.getInstance().getObjects()) {
            if (obj instanceof AlbinoRabbit && obj.getAiThread() != null) {
                obj.getAiThread().setPriority(priority);
            }
        }
    }

    public void update(long currentMillis) {
        totalElapsedSeconds = pausedSeconds + ((currentMillis - startTime) / 1000);
        if (totalElapsedSeconds != lastUpdateSecond) {
            ObjectManager.getInstance().removeExpiredObjects(totalElapsedSeconds);
        } else {
            return;
        }
        lastUpdateSecond = totalElapsedSeconds;

        if (totalElapsedSeconds > 0 && totalElapsedSeconds % (int) birthPeriodOrdinary == 0) {
            if (Math.random() < birthProbability) { spawnOrdinary(totalElapsedSeconds); }
        }
        if (totalElapsedSeconds > 0 && totalElapsedSeconds % (int) birthPeriodAlbino == 0) {
            long albinoCount = ObjectManager.getInstance().getAlbinoCount();
            long totalCount = ObjectManager.getInstance().getTotalCount();
            double currentPercent = totalCount == 0 ? 0 : ((double) albinoCount / totalCount) * 100;
            if (currentPercent < maxAlbinoPercent) { spawnAlbino(totalElapsedSeconds); }
        }
    }

    private void spawnOrdinary(long elapsed) {
        double rx = Math.random() * (width - 45);
        double ry = Math.random() * (height - 45);
        OrdinaryRabbit rabbit = new OrdinaryRabbit(rx, ry);
        OrdinaryRabbitAI ai = new OrdinaryRabbitAI(rabbit, this);
        ai.setPriority(priorityOrdinary);
        rabbit.setAiThread(ai);
        ObjectManager.getInstance().addObject(rabbit, elapsed, lifeTimeOrdinary);
        ai.start();
    }

    private void spawnAlbino(long elapsed) {
        double rx = Math.random() * (width - 45);
        double ry = Math.random() * (height - 45);
        AlbinoRabbit rabbit = new AlbinoRabbit(rx, ry);
        AlbinoRabbitAI ai = new AlbinoRabbitAI(rabbit, this);
        ai.setPriority(priorityAlbino);
        rabbit.setAiThread(ai);
        ObjectManager.getInstance().addObject(rabbit, elapsed, lifeTimeAlbino);
        ai.start();
    }

    public void startSimulation() {
        isRunning = true;
        startTime = System.currentTimeMillis();
        pausedSeconds = 0;
        lastUpdateSecond = -1;
        ObjectManager.getInstance().clearObjects();
        notifyAllAI();
    }

    public void pauseSimulation() {
        isRunning = false;
        pausedSeconds = totalElapsedSeconds;
    }

    public void resumeSimulation() {
        isRunning = true;
        startTime = System.currentTimeMillis();
        lastUpdateSecond = -1;
        notifyAllAI();
    }

    public void stopSimulation() {
        isRunning = false;
        ObjectManager.getInstance().clearObjects();
    }

    private void notifyAllAI() {
        synchronized (ordinaryLock) { ordinaryLock.notifyAll(); }
        synchronized (albinoLock) { albinoLock.notifyAll(); }
    }

    public long getTotalElapsedSeconds() { return totalElapsedSeconds; }
    public long getStartTime() { return startTime; }
    public boolean isRunning() { return isRunning; }

    public void setBirthPeriodOrdinary(double period) { this.birthPeriodOrdinary = period; }
    public void setBirthPeriodAlbino(double period) { this.birthPeriodAlbino = period; }
    public void setBirthProbability(double probability) { this.birthProbability = probability; }
    public void setMaxAlbinoPercent(int percent) { this.maxAlbinoPercent = percent; }
    public void setLifeTimeOrdinary(long lifeTime) { this.lifeTimeOrdinary = lifeTime; }
    public void setLifeTimeAlbino(long lifeTime) { this.lifeTimeAlbino = lifeTime; }
    public double getBirthPeriodOrdinary() { return birthPeriodOrdinary; }
    public double getBirthPeriodAlbino() { return birthPeriodAlbino; }
    public double getBirthProbability() { return birthProbability; }
    public int getMaxAlbinoPercent() { return maxAlbinoPercent; }
    public long getLifeTimeOrdinary() { return lifeTimeOrdinary; }
    public long getLifeTimeAlbino() { return lifeTimeAlbino; }
}
