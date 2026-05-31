package org.example;

import javafx.scene.control.TextArea;
import java.io.IOException;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.PrintWriter;
import java.util.Scanner;
import java.util.Vector;

public class ConsoleCommand extends Thread {
    private PipedInputStream pipedInput;
    private PipedOutputStream pipedOutput;
    private TextArea consoleArea;
    private volatile boolean running = true;

    public ConsoleCommand(TextArea consoleArea) {
        this.consoleArea = consoleArea;
        try {
            pipedOutput = new PipedOutputStream();
            pipedInput = new PipedInputStream(pipedOutput);
        } catch (IOException e) {
            e.printStackTrace();
        }
        setDaemon(true);
    }

    public PrintWriter getWriter() {
        return new PrintWriter(pipedOutput, true);
    }

    @Override
    public void run() {
        Scanner scanner = new Scanner(pipedInput);
        while (running) {
            try {
                if (scanner.hasNextLine()) {
                    String command = scanner.nextLine();
                    processCommand(command);
                }
                Thread.sleep(100);
            } catch (InterruptedException e) {
                break;
            }
        }
        scanner.close();
    }

    private void processCommand(String command) {
        String response = "";

        if (command.startsWith("Сократить число кроликов-альбиносов на")) {
            try {
                String[] parts = command.split("на");
                if (parts.length > 1) {
                    String percentStr = parts[1].trim().replace("%", "");
                    int percent = Integer.parseInt(percentStr);
                    response = reduceAlbinoByPercent(percent);
                } else {
                    response = "Ошибка: неверный формат команды";
                }
            } catch (NumberFormatException e) {
                response = "Ошибка: N% должно быть числом";
            }
        } else {
            response = "Неизвестная команда. Используйте: Сократить число кроликов-альбиносов на N%";
        }

        consoleArea.appendText("\n> " + command);
        consoleArea.appendText("\n" + response + "\n");
    }

    private String reduceAlbinoByPercent(int percent) {
        if (percent < 0 || percent > 100) {
            return "Ошибка: процент должен быть от 0 до 100";
        }

        long albinoCount = ObjectManager.getInstance().getAlbinoCount();
        if (albinoCount == 0) {
            return "Нет кроликов-альбиносов для удаления";
        }

        long toRemove = (long) Math.ceil(albinoCount * percent / 100.0);
        long removed = 0;

        Vector<BaseObject> objects = ObjectManager.getInstance().getObjects();

        for (int i = objects.size() - 1; i >= 0; i--) {
            if (removed >= toRemove) break;
            BaseObject obj = objects.get(i);
            if (obj instanceof AlbinoRabbit) {
                if (obj.getAiThread() != null) {
                    obj.getAiThread().terminate();
                }
                objects.remove(i);
                removed++;
            }
        }

        return String.format("Удалено %d из %d кроликов-альбиносов (%.1f%%)",
                removed, albinoCount, (double) removed / albinoCount * 100);
    }

    public void terminate() {
        running = false;
        this.interrupt();
    }
}
