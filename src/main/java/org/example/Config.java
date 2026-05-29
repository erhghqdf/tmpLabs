package org.example;

import java.io.*;
import java.util.Properties;

public class Config {
    private static final String CONFIG_FILE = "simulation.cfg";
    private Properties props = new Properties();

    public void load() {
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
        } catch (FileNotFoundException e) {
            System.out.println("Config not found, using defaults");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void save() {
        File f = new File(CONFIG_FILE);
        System.out.println("Конфиг сохранен в: " + f.getAbsolutePath());

        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            props.store(fos, "Simulation Configuration");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public double getBirthPeriodOrdinary() {
        return Double.parseDouble(props.getProperty("birthPeriodOrdinary", "2.0"));
    }

    public double getBirthPeriodAlbino() {
        return Double.parseDouble(props.getProperty("birthPeriodAlbino", "3.0"));
    }

    public long getLifeTimeOrdinary() {
        return Long.parseLong(props.getProperty("lifeTimeOrdinary", "5"));
    }

    public long getLifeTimeAlbino() {
        return Long.parseLong(props.getProperty("lifeTimeAlbino", "7"));
    }

    public double getBirthProbability() {
        return Double.parseDouble(props.getProperty("birthProbability", "0.5"));
    }

    public int getMaxAlbinoPercent() {
        return Integer.parseInt(props.getProperty("maxAlbinoPercent", "20"));
    }

    public boolean isOrdinaryAIActive() {
        return Boolean.parseBoolean(props.getProperty("ordinaryAIActive", "true"));
    }

    public boolean isAlbinoAIActive() {
        return Boolean.parseBoolean(props.getProperty("albinoAIActive", "true"));
    }

    public int getPriorityOrdinary() {
        return Integer.parseInt(props.getProperty("priorityOrdinary", "5"));
    }

    public int getPriorityAlbino() {
        return Integer.parseInt(props.getProperty("priorityAlbino", "5"));
    }

    public void setBirthPeriodOrdinary(double value) { props.setProperty("birthPeriodOrdinary", String.valueOf(value)); }
    public void setBirthPeriodAlbino(double value) { props.setProperty("birthPeriodAlbino", String.valueOf(value)); }
    public void setLifeTimeOrdinary(long value) { props.setProperty("lifeTimeOrdinary", String.valueOf(value)); }
    public void setLifeTimeAlbino(long value) { props.setProperty("lifeTimeAlbino", String.valueOf(value)); }
    public void setBirthProbability(double value) { props.setProperty("birthProbability", String.valueOf(value)); }
    public void setMaxAlbinoPercent(int value) { props.setProperty("maxAlbinoPercent", String.valueOf(value)); }
    public void setOrdinaryAIActive(boolean value) { props.setProperty("ordinaryAIActive", String.valueOf(value)); }
    public void setAlbinoAIActive(boolean value) { props.setProperty("albinoAIActive", String.valueOf(value)); }
    public void setPriorityOrdinary(int value) { props.setProperty("priorityOrdinary", String.valueOf(value)); }
    public void setPriorityAlbino(int value) { props.setProperty("priorityAlbino", String.valueOf(value)); }
}
