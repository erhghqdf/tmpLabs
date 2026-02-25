package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class Main extends Application {
    private Habitat habitat;
    private Pane visualizationArea;
    private BorderPane root;
    private Label timerLabel;
    private javafx.animation.AnimationTimer gameTimer;
    private boolean isSimulationRunning = false;

    // элементы управления
    private Button startButton;
    private Button stopButton;
    private CheckBox showInfoCheckBox;
    private RadioButton showTimeRadio;
    private RadioButton hideTimeRadio;
    private ToggleGroup timeToggleGroup;
    private TextField ordinaryPeriodField;
    private TextField albinoPeriodField;
    private ComboBox<String> probabilityComboBox;
    private ListView<String> probabilityListView;

    private MenuBar menuBar;
    private ToolBar toolBar;

    @Override
    public void start(Stage primaryStage) {
        root = new BorderPane();
        habitat = new Habitat(600, 600);

        // создаем визуальную область
        visualizationArea = new Pane();
        visualizationArea.setStyle("-fx-background-color: white; -fx-border-color: lightgray;");
        visualizationArea.setPrefSize(600, 600);

        // создаем панель управления
        VBox controlPanel = createControlPanel();

        // создаем меню
        createMenuBar();

        // создаем панель инструментов
        createToolBar();

        // размещаем компоненты
        VBox topPanel = new VBox();
        topPanel.getChildren().addAll(menuBar, toolBar);
        root.setTop(topPanel);
        root.setCenter(visualizationArea);
        root.setRight(controlPanel);

        // таймер для отображения времени
        timerLabel = new Label("Время: 0с");
        timerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        timerLabel.setVisible(true);

        StackPane visualizationWithTimer = new StackPane();
        visualizationWithTimer.getChildren().addAll(visualizationArea, timerLabel);
        StackPane.setAlignment(timerLabel, Pos.TOP_LEFT);
        StackPane.setMargin(timerLabel, new Insets(10));
        root.setCenter(visualizationWithTimer);

        // создаем игровой таймер
        gameTimer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                if (isSimulationRunning) {
                    long elapsed = (System.currentTimeMillis() - habitat.getStartTime()) / 1000;
                    habitat.update(System.currentTimeMillis());

                    if (showTimeRadio.isSelected()) {
                        timerLabel.setText("Время: " + elapsed + "с");
                        timerLabel.setVisible(true);
                    } else {
                        timerLabel.setVisible(false);
                    }

                    render();
                }
            }
        };

        // обработка клавиш
        Scene scene = new Scene(root, 1000, 600);
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case B -> startSimulation();
                case E -> stopSimulation();
                case T -> toggleTimeVisibility();
            }
        });

        primaryStage.setTitle("ТИМП Лабораторная работа №2 - Вариант 4");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createControlPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: gray;");
        panel.setPrefWidth(300);

        Label titleLabel = new Label("Панель управления");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        HBox buttonBox = new HBox(10);
        startButton = new Button("Старт (B)");
        stopButton = new Button("Стоп (E)");
        stopButton.setDisable(true);

        startButton.setPrefWidth(100);
        stopButton.setPrefWidth(100);

        startButton.setOnAction(e -> startSimulation());
        stopButton.setOnAction(e -> stopSimulation());

        buttonBox.getChildren().addAll(startButton, stopButton);

        showInfoCheckBox = new CheckBox("Показывать информацию");
        showInfoCheckBox.setSelected(true);

        Label timeLabel = new Label("Отображение времени:");
        timeToggleGroup = new ToggleGroup();
        showTimeRadio = new RadioButton("Показывать время");
        hideTimeRadio = new RadioButton("Скрывать время");
        showTimeRadio.setToggleGroup(timeToggleGroup);
        hideTimeRadio.setToggleGroup(timeToggleGroup);
        showTimeRadio.setSelected(true);

        VBox timeBox = new VBox(5);
        timeBox.getChildren().addAll(timeLabel, showTimeRadio, hideTimeRadio);
        timeBox.setStyle("-fx-border-color: lightgray; -fx-border-radius: 5; -fx-padding: 10;");

        TitledPane paramsPane = createParametersPane();

        panel.getChildren().addAll(
                titleLabel,
                buttonBox,
                new Separator(),
                showInfoCheckBox,
                timeBox,
                new Separator(),
                paramsPane
        );

        return panel;
    }

    private TitledPane createParametersPane() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        grid.add(new Label("Период рождения обычных:"), 0, 0);
        ordinaryPeriodField = new TextField("2.0");
        ordinaryPeriodField.setPrefWidth(80);
        grid.add(ordinaryPeriodField, 1, 0);

        grid.add(new Label("Период рождения альбиносов:"), 0, 1);
        albinoPeriodField = new TextField("3.0");
        albinoPeriodField.setPrefWidth(80);
        grid.add(albinoPeriodField, 1, 1);

        grid.add(new Label("Вероятность рождения:"), 0, 2);
        probabilityComboBox = new ComboBox<>();
        probabilityComboBox.getItems().addAll("0%", "10%", "20%", "30%", "40%", "50%", "60%", "70%", "80%", "90%", "100%");
        probabilityComboBox.setValue("50%");
        probabilityComboBox.setPrefWidth(80);
        grid.add(probabilityComboBox, 1, 2);

        grid.add(new Label("Макс. % альбиносов:"), 0, 3);
        probabilityListView = new ListView<>();
        probabilityListView.getItems().addAll("0%", "10%", "20%", "30%", "40%", "50%", "60%", "70%", "80%", "90%", "100%");
        probabilityListView.getSelectionModel().select(2);
        probabilityListView.setPrefHeight(100);
        grid.add(probabilityListView, 1, 3);

        Button applyButton = new Button("Применить");
        applyButton.setOnAction(e -> applyParameters());
        grid.add(applyButton, 1, 4);

        TitledPane titledPane = new TitledPane("Параметры симуляции", grid);
        titledPane.setCollapsible(false);

        return titledPane;
    }

    private void createMenuBar() {
        menuBar = new MenuBar();

        Menu fileMenu = new Menu("Файл");
        MenuItem newSimulationItem = new MenuItem("Новая симуляция");
        newSimulationItem.setOnAction(e -> startSimulation());

        MenuItem stopSimulationItem = new MenuItem("Остановить");
        stopSimulationItem.setOnAction(e -> stopSimulation());

        MenuItem exitItem = new MenuItem("Выход");
        exitItem.setOnAction(e -> System.exit(0));

        fileMenu.getItems().addAll(newSimulationItem, stopSimulationItem, new SeparatorMenuItem(), exitItem);

        Menu viewMenu = new Menu("Вид");
        CheckMenuItem showInfoMenuItem = new CheckMenuItem("Показывать информацию");
        showInfoMenuItem.setSelected(true);
        showInfoMenuItem.selectedProperty().bindBidirectional(showInfoCheckBox.selectedProperty());

        Menu timeMenu = new Menu("Отображение времени");
        RadioMenuItem showTimeMenuItem = new RadioMenuItem("Показывать время");
        RadioMenuItem hideTimeMenuItem = new RadioMenuItem("Скрывать время");
        ToggleGroup timeMenuGroup = new ToggleGroup();
        showTimeMenuItem.setToggleGroup(timeMenuGroup);
        hideTimeMenuItem.setToggleGroup(timeMenuGroup);
        showTimeMenuItem.setSelected(true);

        showTimeMenuItem.selectedProperty().bindBidirectional(showTimeRadio.selectedProperty());
        hideTimeMenuItem.selectedProperty().bindBidirectional(hideTimeRadio.selectedProperty());

        timeMenu.getItems().addAll(showTimeMenuItem, hideTimeMenuItem);
        viewMenu.getItems().addAll(showInfoMenuItem, timeMenu);

        Menu helpMenu = new Menu("Помощь");
        MenuItem aboutItem = new MenuItem("О программе");
        aboutItem.setOnAction(e -> showAboutDialog());
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, viewMenu, helpMenu);
    }

    private void createToolBar() {
        toolBar = new ToolBar();

        Button newButton = new Button("Новая");
        newButton.setOnAction(e -> startSimulation());

        Button stopButton = new Button("Стоп");
        stopButton.setOnAction(e -> stopSimulation());

        Separator separator = new Separator();

        Button exitButton = new Button("Выход");
        exitButton.setOnAction(e -> System.exit(0));

        toolBar.getItems().addAll(newButton, stopButton, separator, exitButton);
    }

    private void applyParameters() {
        try {
            // проверяем период обычных
            double ordinaryPeriod = Double.parseDouble(ordinaryPeriodField.getText().trim());
            if (ordinaryPeriod <= 0) throw new NumberFormatException("Период должен быть положительным");
            habitat.setBirthPeriodOrdinary(ordinaryPeriod);

            // проверяем период альбиносов
            double albinoPeriod = Double.parseDouble(albinoPeriodField.getText().trim());
            if (albinoPeriod <= 0) throw new NumberFormatException("Период должен быть положительным");
            habitat.setBirthPeriodAlbino(albinoPeriod);

            // получаем вероятность из комбобокса
            String probStr = probabilityComboBox.getValue();
            double probability = Integer.parseInt(probStr.replace("%", "")) / 100.0;
            habitat.setBirthProbability(probability);

            // получаем макс. процент альбиносов из списка
            String maxStr = probabilityListView.getSelectionModel().getSelectedItem();
            int maxPercent = Integer.parseInt(maxStr.replace("%", ""));
            habitat.setMaxAlbinoPercent(maxPercent);

        } catch (NumberFormatException e) {
            showErrorDialog("Ошибка ввода",
                    "Введено некорректное значение. Использованы значения по умолчанию.");

            // устанавливаем значения по умолчанию
            ordinaryPeriodField.setText("2.0");
            albinoPeriodField.setText("3.0");
            probabilityComboBox.setValue("50%");
            probabilityListView.getSelectionModel().select(2);

            habitat.setBirthPeriodOrdinary(2.0);
            habitat.setBirthPeriodAlbino(3.0);
            habitat.setBirthProbability(0.5);
            habitat.setMaxAlbinoPercent(20);
        }
    }

    private void startSimulation() {
        if (!isSimulationRunning) {
            isSimulationRunning = true;
            habitat.startSimulation();
            gameTimer.start();

            startButton.setDisable(true);
            stopButton.setDisable(false);
        }
    }

    private void stopSimulation() {
        if (isSimulationRunning) {
            if (showInfoCheckBox.isSelected()) {
                long totalTime = (System.currentTimeMillis() - habitat.getStartTime()) / 1000;
                long ordinaryCount = ObjectManager.getInstance().getOrdinaryCount();
                long albinoCount = ObjectManager.getInstance().getAlbinoCount();

                StatisticsDialog dialog = new StatisticsDialog(totalTime, ordinaryCount, albinoCount);
                dialog.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        // останавливаем симуляцию
                        isSimulationRunning = false;
                        gameTimer.stop();
                        habitat.stopSimulation();
                        startButton.setDisable(false);
                        stopButton.setDisable(true);
                        ObjectManager.getInstance().clearObjects();
                        render();
                    }
                    // при отмене симуляция продолжается
                });
            } else {
                // просто останавливаем без диалога
                isSimulationRunning = false;
                gameTimer.stop();
                habitat.stopSimulation();
                startButton.setDisable(false);
                stopButton.setDisable(true);
                ObjectManager.getInstance().clearObjects();
                render();
            }
        }
    }

    private void toggleTimeVisibility() {
        if (showTimeRadio.isSelected()) {
            hideTimeRadio.setSelected(true);
        } else {
            showTimeRadio.setSelected(true);
        }
    }

    private void render() {
        visualizationArea.getChildren().removeIf(node -> node instanceof Text);

        for (BaseObject obj : ObjectManager.getInstance().getObjects()) {
            visualizationArea.getChildren().add(obj.getVisualNode());
        }
    }

    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("О программе");
        alert.setHeaderText("Лабораторная работа №2");
        alert.setContentText("ТИМП - Вариант 4\nСимуляция популяции кроликов\n\nУправление:\nB - Старт\nE - Стоп\nT - Показать/скрыть время");
        alert.showAndWait();
    }
}