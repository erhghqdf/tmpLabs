package org.example;

import java.util.ArrayList;

public class Habitat {
    private int width, height;
    private double n1 = 2.0;
    private double p1 = 0.5;
    private double n2 = 3.0;
    private int k = 20;
    private ArrayList<BaseObject> objects = new ArrayList<>();
    private boolean isRunning = false;
    private long startTime;

    public Habitat(int width, int height) {
        this.width = width;
        this.height = height;
    }

    private long lastUpdateSecond = -1;
    public void update(long currentMillis) {
        long elapsedSeconds = (currentMillis - startTime) / 1000;
        if (elapsedSeconds == lastUpdateSecond) {
            return;
        }

        lastUpdateSecond = elapsedSeconds;
        if (elapsedSeconds > 0 && elapsedSeconds % (int) n1 == 0) {
            if (Math.random() < p1) {
                spawnOrdinary();
            }
        }

        if (elapsedSeconds > 0 && elapsedSeconds % (int) n2 == 0) {
            long albinoCount = objects.stream()
                    .filter(obj -> obj instanceof AlbinoRabbit)
                    .count();
            double currentPercent = objects.isEmpty() ? 0 : (double) albinoCount / objects.size() * 100;
            if (currentPercent < k) {
                spawnAlbino();
            }
        }
    }

    private void spawnOrdinary() {
        double rx = Math.random() * (width - 50);
        double ry = Math.random() * (height - 50);
        objects.add(new OrdinaryRabbit(rx, ry));
    }

    private void spawnAlbino() {
        double rx = Math.random() * (width - 50);
        double ry = Math.random() * (height - 50);
        objects.add(new AlbinoRabbit(rx, ry));
    }

    public void startSimulation() {
        isRunning = true;
        startTime = System.currentTimeMillis();
        lastUpdateSecond = -1;
        objects.clear();
        System.out.println("Симуляция запущена");
    }

    public void stopSimulation() {
        if (isRunning) {
            isRunning = false;
            showStatistics();
        }
    }

    private void showStatistics() {
        System.out.println("Симуляция окончена");
        System.out.println("Всего объектов: " + objects.size());
    }

    public long getStartTime() {
        return startTime;
    }

    public void clear() {
        objects.clear();
    }

    public ArrayList<BaseObject> getObjects() {
        return objects;
    }


}