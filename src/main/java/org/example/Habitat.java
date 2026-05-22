package org.example;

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

    public Habitat(int width, int height) {
        this.width = width;
        this.height = height;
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
            int totalCount = ObjectManager.getInstance().getTotalCount();
            double currentPercent = totalCount == 0 ? 0 : (double) albinoCount / totalCount * 100;
            if (currentPercent < maxAlbinoPercent) { spawnAlbino(totalElapsedSeconds); }
        }
    }

    private void spawnOrdinary(long elapsedSeconds) {
        double rx = Math.random() * (width - 50);
        double ry = Math.random() * (height - 50);
        ObjectManager.getInstance().addObject(new OrdinaryRabbit(rx, ry), elapsedSeconds, lifeTimeOrdinary);
    }

    private void spawnAlbino(long elapsedSeconds) {
        double rx = Math.random() * (width - 50);
        double ry = Math.random() * (height - 50);
        ObjectManager.getInstance().addObject(new AlbinoRabbit(rx, ry), elapsedSeconds, lifeTimeAlbino);
    }

    public void startSimulation() {
        isRunning = true;
        startTime = System.currentTimeMillis();
        lastUpdateSecond = -1;
        pausedSeconds = 0;
        totalElapsedSeconds = 0;
        ObjectManager.getInstance().clearObjects();
    }

    public void pauseSimulation() {
        isRunning = false;
        pausedSeconds = totalElapsedSeconds;
    }

    public void resumeSimulation() {
        isRunning = true;
        startTime = System.currentTimeMillis();
        lastUpdateSecond = -1;
    }

    public void stopSimulation() { isRunning = false; }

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
