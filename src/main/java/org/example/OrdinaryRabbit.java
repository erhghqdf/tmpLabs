package org.example;

public class OrdinaryRabbit extends BaseObject {
    public OrdinaryRabbit(double x, double y) {
        super(x, y);
    }

    @Override
    protected void applyStyle(javafx.scene.text.Text text) {
        text.setFill(javafx.scene.paint.Color.BLACK); // Обычный — черный
        text.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
    }
}