package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.util.HashMap;
import java.util.List;

public class CurrentObjectsDialog extends Dialog<Void> {
    public CurrentObjectsDialog(HashMap<Long, List<BaseObject>> birthMap) {
        setTitle("Текущие объекты в симуляции");
        setHeaderText("Список всех живых объектов (сортировка по времени рождения)");

        TextArea area = new TextArea();
        area.setEditable(false);
        area.setPrefSize(450, 300);

        StringBuilder sb = new StringBuilder();
        if (birthMap.isEmpty()) {
            sb.append("В симуляции нет живых объектов.");
        } else {
            birthMap.keySet().stream().sorted().forEach(time -> {
                sb.append("Время рождения: ").append(time).append(" сек.\n");
                for (BaseObject obj : birthMap.get(time)) {
                    String type = (obj instanceof OrdinaryRabbit) ? "Обычный кролик" : "Альбинос";
                    sb.append("ID: ").append(obj.getId())
                            .append(" Тип: ").append(type)
                            .append(" Время жизни: ").append(obj.getLifeTime()).append("с\n");
                }
            });
        }
        area.setText(sb.toString());

        VBox content = new VBox(10, new Label("Информация из HashMap:"), area);
        content.setPadding(new Insets(10));
        getDialogPane().setContent(content);
        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
    }
}
