package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

public class Main extends Application {
    private Habitat habitat;
    private Pane root;
    private javafx.scene.control.Label timerLabel;
    private javafx.animation.AnimationTimer gameTimer;
    private boolean isSimulationRunning = false;

    @Override
    public void start(Stage primaryStage) {
        root = new Pane();
        habitat = new Habitat(800, 600);
        timerLabel = new javafx.scene.control.Label("Время: 0с");
        timerLabel.setLayoutX(10);
        timerLabel.setLayoutY(10);
        timerLabel.setVisible(false);
        root.getChildren().add(timerLabel);
        Scene scene = new Scene(root, 800, 600);
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case B -> startSimulation();
                case E -> stopSimulation();
                case T -> timerLabel.setVisible(!timerLabel.isVisible());
            }
        });

        gameTimer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                if (isSimulationRunning) {
                    long elapsed = (System.currentTimeMillis() - habitat.getStartTime()) / 1000;
                    habitat.update(System.currentTimeMillis());
                    timerLabel.setText("Время: " + elapsed + "с");
                    render();
                }
            }
        };

        primaryStage.setTitle("ТИМП Лабораторная работа №1 - Вариант 4");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void startSimulation() {
        if (!isSimulationRunning) {
            isSimulationRunning = true;
            habitat.startSimulation();
            gameTimer.start();
        }
    }

    private void stopSimulation() {
        if (isSimulationRunning) {
            isSimulationRunning = false;
            gameTimer.stop();
            showStatistics();
            habitat.clear();
            render();
        }
    }

    private void render() {
        root.getChildren().removeIf(node -> node instanceof javafx.scene.text.Text);
        for (BaseObject obj : habitat.getObjects()) {
            root.getChildren().add(obj.getVisualNode());
        }
    }

    private void showStatistics() {
        long ordinaryCount = habitat.getObjects().stream()
                .filter(obj -> obj instanceof OrdinaryRabbit)
                .count();
        long albinoCount = habitat.getObjects().stream()
                .filter(obj -> obj instanceof AlbinoRabbit)
                .count();
        long totalTime = (System.currentTimeMillis() - habitat.getStartTime()) / 1000;
        TextFlow textFlow = new TextFlow();

        Text title = new Text("Результаты симуляции\n\n");
        title.setFont(Font.font("Verdana", FontWeight.BOLD, 18));
        title.setFill(Color.DARKSLATEBLUE);
        Text stats = new Text(String.format(
                "Время выполнения: %d сек\n" +
                        "Обычных кроликов (черные *): %d\n", totalTime, ordinaryCount));
        stats.setFont(Font.font("Arial", 14));
        Text albinoStats = new Text("Альбиносов (красные *): " + albinoCount);
        albinoStats.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        albinoStats.setFill(Color.RED);
        textFlow.getChildren().addAll(title, stats, albinoStats);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Статистика");
        alert.setHeaderText(null);
        alert.getDialogPane().setContent(textFlow);
        alert.showAndWait();
    }
}