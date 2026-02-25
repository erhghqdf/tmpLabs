package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class StatisticsDialog extends Dialog<ButtonType> {
    private TextArea statsArea;
    private boolean continueSimulation = false;

    public StatisticsDialog(long totalTime, long ordinaryCount, long albinoCount) {
        setTitle("Статистика симуляции");
        setHeaderText("Результаты моделирования");

        // создаем область для текста
        statsArea = new TextArea();
        statsArea.setEditable(false);
        statsArea.setPrefRowCount(10);
        statsArea.setPrefColumnCount(30);
        statsArea.setWrapText(true);

        // формируем статистику
        StringBuilder stats = new StringBuilder();
        stats.append("Время симуляции: ").append(totalTime).append(" сек\n");
        stats.append("Обычных кроликов (* черные): ").append(ordinaryCount).append("\n");
        stats.append("Альбиносов (* красные): ").append(albinoCount).append("\n");
        stats.append("Всего объектов: ").append(ordinaryCount + albinoCount).append("\n");

        double albinoPercent = (ordinaryCount + albinoCount) == 0 ? 0 :
                (double) albinoCount / (ordinaryCount + albinoCount) * 100;
        stats.append(String.format("Процент альбиносов: %.1f%%", albinoPercent));

        statsArea.setText(stats.toString());

        // создаем контейнер
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.getChildren().addAll(new Label("Информация о симуляции:"), statsArea);

        getDialogPane().setContent(vbox);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
    }

    public boolean shouldContinue() {
        return getResult() == ButtonType.CANCEL;
    }
}