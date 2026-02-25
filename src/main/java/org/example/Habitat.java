package org.example;

public class Habitat {
    private final int width;
    private final int height;
    private double n1 = 2.0;
    private double p1 = 0.5;
    private double n2 = 3.0;
    private int k = 20;
    private boolean isRunning = false;
    private long startTime;
    private long lastUpdateSecond = -1;

    // поля для хранения пользовательских настроек
    private double birthPeriodOrdinary = 2.0;
    private double birthPeriodAlbino = 3.0;
    private double birthProbability = 0.5;
    private int maxAlbinoPercent = 20;

    public Habitat(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void update(long currentMillis) {
        long elapsedSeconds = (currentMillis - startTime) / 1000;
        if (elapsedSeconds == lastUpdateSecond) {
            return;
        }

        lastUpdateSecond = elapsedSeconds;

        // рождение обычных кроликов
        if (elapsedSeconds > 0 && elapsedSeconds % (int) birthPeriodOrdinary == 0) {
            if (Math.random() < birthProbability) {
                spawnOrdinary();
            }
        }

        // рождение альбиносов
        if (elapsedSeconds > 0 && elapsedSeconds % (int) birthPeriodAlbino == 0) {
            long albinoCount = ObjectManager.getInstance().getAlbinoCount();
            int totalCount = ObjectManager.getInstance().getTotalCount();
            double currentPercent = totalCount == 0 ? 0 : (double) albinoCount / totalCount * 100;
            if (currentPercent < maxAlbinoPercent) {
                spawnAlbino();
            }
        }
    }

    private void spawnOrdinary() {
        double rx = Math.random() * (width - 50);
        double ry = Math.random() * (height - 50);
        ObjectManager.getInstance().addObject(new OrdinaryRabbit(rx, ry));
    }

    private void spawnAlbino() {
        double rx = Math.random() * (width - 50);
        double ry = Math.random() * (height - 50);
        ObjectManager.getInstance().addObject(new AlbinoRabbit(rx, ry));
    }

    public void startSimulation() {
        isRunning = true;
        startTime = System.currentTimeMillis();
        lastUpdateSecond = -1;
        ObjectManager.getInstance().clearObjects();
        System.out.println("Симуляция запущена");
    }

    public void stopSimulation() {
        isRunning = false;
    }

    public long getStartTime() { return startTime; }
    public boolean isRunning() { return isRunning; }

    public void setBirthPeriodOrdinary(double period) { this.birthPeriodOrdinary = period; }
    public void setBirthPeriodAlbino(double period) { this.birthPeriodAlbino = period; }
    public void setBirthProbability(double probability) { this.birthProbability = probability; }
    public void setMaxAlbinoPercent(int percent) { this.maxAlbinoPercent = percent; }

    public double getBirthPeriodOrdinary() { return birthPeriodOrdinary; }
    public double getBirthPeriodAlbino() { return birthPeriodAlbino; }
    public double getBirthProbability() { return birthProbability; }
    public int getMaxAlbinoPercent() { return maxAlbinoPercent; }
}