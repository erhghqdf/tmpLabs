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
        habitat = new Habitat(800, 600); // Среда обитания [cite: 11]

        timerLabel = new javafx.scene.control.Label("Время: 0с");
        timerLabel.setLayoutX(10);
        timerLabel.setLayoutY(10);
        timerLabel.setVisible(false); // Скрыто до нажатия T [cite: 16]

        root.getChildren().add(timerLabel);
        Scene scene = new Scene(root, 800, 600);

        // Обработка клавиш [cite: 7, 8, 15, 16]
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case B -> startSimulation();
                case E -> stopSimulation();
                case T -> timerLabel.setVisible(!timerLabel.isVisible());
            }
        });

        // Игровой цикл [cite: 12]
        gameTimer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                if (isSimulationRunning) {
                    long elapsed = (System.currentTimeMillis() - habitat.getStartTime()) / 1000;
                    habitat.update(System.currentTimeMillis()); // Вызов обновления [cite: 12]
                    timerLabel.setText("Время: " + elapsed + "с");
                    render();
                }
            }
        };

        primaryStage.setTitle("Rabbit Simulation (Variant 4)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void startSimulation() {
        if (!isSimulationRunning) {
            isSimulationRunning = true;
            habitat.startSimulation(); // Очистка и старт [cite: 7]
            gameTimer.start();
        }
    }

    private void stopSimulation() {
        if (isSimulationRunning) {
            isSimulationRunning = false;
            gameTimer.stop();
            showStatistics(); // Вывод инфо [cite: 17]
            habitat.clear(); // Список уничтожается [cite: 15]
            render();
        }
    }

    private void render() {
        // Очищаем всех кроликов, оставляя только UI элементы
        root.getChildren().removeIf(node -> node instanceof javafx.scene.text.Text);
        for (BaseObject obj : habitat.getObjects()) {
            root.getChildren().add(obj.getVisualNode()); // Визуализация [cite: 13]
        }
    }

    private void showStatistics() {
        // Подсчет объектов по типам [cite: 17, 19, 20]
        long ordinaryCount = habitat.getObjects().stream()
                .filter(obj -> obj instanceof OrdinaryRabbit)
                .count();
        long albinoCount = habitat.getObjects().stream()
                .filter(obj -> obj instanceof AlbinoRabbit)
                .count();
        long totalTime = (System.currentTimeMillis() - habitat.getStartTime()) / 1000;

        // Создаем текстовый блок с разным оформлением [cite: 18]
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

        // Вывод в модальном окне [cite: 8]
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Статистика");
        alert.setHeaderText(null);
        alert.getDialogPane().setContent(textFlow);
        alert.showAndWait();
    }
}