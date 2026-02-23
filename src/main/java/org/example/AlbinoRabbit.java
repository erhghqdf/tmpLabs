package org.example;

public class AlbinoRabbit extends BaseObject {
    public AlbinoRabbit(double x, double y) {
        super(x, y);
    }

    @Override
    protected void applyStyle(javafx.scene.text.Text text) {
        text.setFill(javafx.scene.paint.Color.RED); // Альбинос — красный
        text.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
    }
}