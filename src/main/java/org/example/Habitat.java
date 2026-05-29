package org.example;

import java.io.*;
import java.util.List;
import java.util.Vector;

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

    private final transient Object ordinaryLock = new Object();
    private final transient Object albinoLock = new Object();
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
        this.isOrdinaryAIActive = active;
        notifyAllAI();
    }

    public void setAlbinoAIActive(boolean active) {
        this.isAlbinoAIActive = active;
        notifyAllAI();
    }

    public int getPriorityOrdinary() { return priorityOrdinary; }
    public void setPriorityOrdinary(int priority) {
        this.priorityOrdinary = priority;
        for (BaseObject obj : ObjectManager.getInstance().getObjects()) {
            if (obj instanceof OrdinaryRabbit && obj.getAiThread() != null) {
                obj.getAiThread().setPriority(priority);
            }
        }
    }

    public int getPriorityAlbino() { return priorityAlbino; }
    public void setPriorityAlbino(int priority) {
        this.priorityAlbino = priority;
        for (BaseObject obj : ObjectManager.getInstance().getObjects()) {
            if (obj instanceof AlbinoRabbit && obj.getAiThread() != null) {
                obj.getAiThread().setPriority(priority);
            }
        }
    }

    public void startSimulation() {
        isRunning = true;
        startTime = System.currentTimeMillis();
        pausedSeconds = 0;
        totalElapsedSeconds = 0;
        lastUpdateSecond = -1;
    }

    public void update(long elapsedSeconds) {
        if (!isRunning) return;
        totalElapsedSeconds = elapsedSeconds;

        if (totalElapsedSeconds == lastUpdateSecond) return;
        lastUpdateSecond = totalElapsedSeconds;

        ObjectManager.getInstance().removeExpiredObjects(totalElapsedSeconds);

        if (totalElapsedSeconds % birthPeriodOrdinary == 0) {
            if (Math.random() < birthProbability) {
                double rx = Math.random() * (width - 45);
                double ry = Math.random() * (height - 45);
                OrdinaryRabbit rabbit = new OrdinaryRabbit(rx, ry);
                ObjectManager.getInstance().addObject(rabbit, totalElapsedSeconds, lifeTimeOrdinary);
                OrdinaryRabbitAI ai = new OrdinaryRabbitAI(rabbit, this);
                ai.setPriority(priorityOrdinary);
                rabbit.setAiThread(ai);
                ai.start();
            }
        }

        if (totalElapsedSeconds % birthPeriodAlbino == 0) {
            long total = ObjectManager.getInstance().getObjects().size();
            long albinos = ObjectManager.getInstance().getAlbinoCount();
            double percent = total == 0 ? 0 : (double) albinos / total * 100;

            if (percent < maxAlbinoPercent) {
                double rx = Math.random() * (width - 45);
                double ry = Math.random() * (height - 45);
                AlbinoRabbit rabbit = new AlbinoRabbit(rx, ry);
                ObjectManager.getInstance().addObject(rabbit, totalElapsedSeconds, lifeTimeAlbino);
                AlbinoRabbitAI ai = new AlbinoRabbitAI(rabbit, this);
                ai.setPriority(priorityAlbino);
                rabbit.setAiThread(ai);
                ai.start();
            }
        }
    }

    public void pauseSimulation() {
        isRunning = false;
        pausedSeconds = totalElapsedSeconds;
    }

    public void resumeSimulation() {
        isRunning = true;
        startTime = System.currentTimeMillis() - (pausedSeconds * 1000);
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

    public void saveSimulation(File file) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeDouble(birthProbability);
            oos.writeInt(maxAlbinoPercent);
            oos.writeLong(totalElapsedSeconds);
            oos.writeDouble(birthPeriodOrdinary);
            oos.writeDouble(birthPeriodAlbino);
            oos.writeLong(lifeTimeOrdinary);
            oos.writeLong(lifeTimeAlbino);
            oos.writeBoolean(isOrdinaryAIActive);
            oos.writeBoolean(isAlbinoAIActive);
            oos.writeInt(priorityOrdinary);
            oos.writeInt(priorityAlbino);

            Vector<BaseObject> currentObjects = ObjectManager.getInstance().getObjects();
            oos.writeObject(currentObjects);
        }
    }

    @SuppressWarnings("unchecked")
    public void loadSimulation(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            birthProbability = ois.readDouble();
            maxAlbinoPercent = ois.readInt();
            totalElapsedSeconds = ois.readLong();
            birthPeriodOrdinary = ois.readDouble();
            birthPeriodAlbino = ois.readDouble();
            lifeTimeOrdinary = ois.readLong();
            lifeTimeAlbino = ois.readLong();
            isOrdinaryAIActive = ois.readBoolean();
            isAlbinoAIActive = ois.readBoolean();
            priorityOrdinary = ois.readInt();
            priorityAlbino = ois.readInt();

            Vector<BaseObject> loadedObjects = (Vector<BaseObject>) ois.readObject();
            ObjectManager.getInstance().setLoadedObjects(loadedObjects);

            for (BaseObject obj : ObjectManager.getInstance().getObjects()) {
                obj.rebuildVisualNode();
                if (obj instanceof OrdinaryRabbit) {
                    OrdinaryRabbitAI ai = new OrdinaryRabbitAI(obj, this);
                    ai.setPriority(priorityOrdinary);
                    obj.setAiThread(ai);
                    ai.start();
                } else if (obj instanceof AlbinoRabbit) {
                    AlbinoRabbitAI ai = new AlbinoRabbitAI(obj, this);
                    ai.setPriority(priorityAlbino);
                    obj.setAiThread(ai);
                    ai.start();
                }
            }
            pausedSeconds = totalElapsedSeconds;
        }
    }
}
