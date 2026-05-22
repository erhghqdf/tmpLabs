package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class Main extends Application {
    private Habitat habitat;
    private Pane visualizationArea;
    private BorderPane root;
    private Label timerLabel;
    private javafx.animation.AnimationTimer gameTimer;
    private boolean isSimulationRunning = false;

    private Button startButton;
    private Button stopButton;
    private Button currentObjectsButton;
    private CheckBox showInfoCheckBox;
    private RadioButton showTimeRadio;
    private RadioButton hideTimeRadio;
    private ToggleGroup timeToggleGroup;

    private TextField ordinaryPeriodField;
    private TextField albinoPeriodField;
    private TextField ordinaryLifeField;
    private TextField albinoLifeField;

    private ComboBox<String> probabilityComboBox;
    private ListView<String> probabilityListView;

    private ComboBox<String> priorityOrdinaryCombo;
    private ComboBox<String> priorityAlbinoCombo;
    private ToggleButton toggleOrdinaryAIBtn;
    private ToggleButton toggleAlbinoAIBtn;

    private MenuBar menuBar;
    private ToolBar toolBar;

    @Override
    public void start(Stage primaryStage) {
        root = new BorderPane();
        habitat = new Habitat(675, 675);

        visualizationArea = new Pane();
        visualizationArea.setStyle("-fx-background-color: white; -fx-border-color: lightgray;");
        visualizationArea.setPrefSize(675, 675);

        VBox controlPanel = createControlPanel();

        ScrollPane scrollPane = new ScrollPane(controlPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: #f0f0f0;");
        scrollPane.setPrefWidth(500);

        createMenuBar();
        createToolBar();

        VBox topPanel = new VBox(menuBar, toolBar);
        root.setTop(topPanel);
        root.setRight(scrollPane);

        timerLabel = new Label("Время: 0с");
        timerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold");

        StackPane visualizationWithTimer = new StackPane(visualizationArea, timerLabel);
        StackPane.setAlignment(timerLabel, Pos.TOP_LEFT);
        StackPane.setMargin(timerLabel, new Insets(10));
        root.setCenter(visualizationWithTimer);

        gameTimer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                if (isSimulationRunning) {
                    habitat.update(System.currentTimeMillis());
                    long elapsed = habitat.getTotalElapsedSeconds();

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

        Scene scene = new Scene(root, 1195, 750);
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case B -> startSimulation();
                case E -> stopSimulation();
                case T -> toggleTimeVisibility();
            }
        });

        primaryStage.setTitle("ТИМП Лабораторная работа №4 - Вариант 4");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createControlPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: gray;");

        Label titleLabel = new Label("Панель управления");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        HBox buttonBox = new HBox(10);
        startButton = new Button("Старт (B)");
        stopButton = new Button("Стоп (E)");
        stopButton.setDisable(true);
        startButton.setPrefWidth(120);
        stopButton.setPrefWidth(120);

        startButton.setOnAction(e -> startSimulation());
        stopButton.setOnAction(e -> stopSimulation());

        currentObjectsButton = new Button("Текущие объекты");
        currentObjectsButton.setPrefWidth(250);
        currentObjectsButton.setOnAction(e -> {
            boolean wasRunning = isSimulationRunning;
            if (wasRunning) {
                isSimulationRunning = false;
                gameTimer.stop();
                habitat.pauseSimulation();
            }

            CurrentObjectsDialog dlg = new CurrentObjectsDialog(ObjectManager.getInstance().getBirthMap());
            dlg.showAndWait();

            if (wasRunning) {
                isSimulationRunning = true;
                habitat.resumeSimulation();
                gameTimer.start();
                startButton.setDisable(true);
                stopButton.setDisable(false);
            }
        });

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

        VBox timeBox = new VBox(5, timeLabel, showTimeRadio, hideTimeRadio);
        timeBox.setStyle("-fx-border-color: lightgray; -fx-border-radius: 5; -fx-padding: 10;");

        TitledPane threadsPane = createThreadsControlPane();
        TitledPane paramsPane = createParametersPane();

        panel.getChildren().addAll(titleLabel, buttonBox, currentObjectsButton, new Separator(), showInfoCheckBox, timeBox, new Separator(), threadsPane, paramsPane);
        return panel;
    }

    private TitledPane createThreadsControlPane() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setMinWidth(120);
        col2.setMaxWidth(120);
        grid.getColumnConstraints().addAll(col1, col2);

        toggleOrdinaryAIBtn = new ToggleButton("Вкл");
        toggleOrdinaryAIBtn.setSelected(true);
        toggleOrdinaryAIBtn.setPrefWidth(120);
        toggleOrdinaryAIBtn.setOnAction(e -> {
            boolean active = toggleOrdinaryAIBtn.isSelected();
            toggleOrdinaryAIBtn.setText(active ? "Вкл" : "Пауза");
            habitat.setOrdinaryAIActive(active);
        });

        toggleAlbinoAIBtn = new ToggleButton("Вкл");
        toggleAlbinoAIBtn.setSelected(true);
        toggleAlbinoAIBtn.setPrefWidth(120);
        toggleAlbinoAIBtn.setOnAction(e -> {
            boolean active = toggleAlbinoAIBtn.isSelected();
            toggleAlbinoAIBtn.setText(active ? "Вкл" : "Пауза");
            habitat.setAlbinoAIActive(active);
        });

        priorityOrdinaryCombo = new ComboBox<>();
        priorityOrdinaryCombo.getItems().addAll("1 (Min)", "5 (Norm)", "10 (Max)");
        priorityOrdinaryCombo.setValue("5 (Norm)");
        priorityOrdinaryCombo.setPrefWidth(120);
        priorityOrdinaryCombo.setOnAction(e -> {
            int p = parsePriority(priorityOrdinaryCombo.getValue());
            habitat.setPriorityOrdinary(p);
        });

        priorityAlbinoCombo = new ComboBox<>();
        priorityAlbinoCombo.getItems().addAll("1 (Min)", "5 (Norm)", "10 (Max)");
        priorityAlbinoCombo.setValue("5 (Norm)");
        priorityAlbinoCombo.setPrefWidth(120);
        priorityAlbinoCombo.setOnAction(e -> {
            int p = parsePriority(priorityAlbinoCombo.getValue());
            habitat.setPriorityAlbino(p);
        });

        grid.add(new Label("Поток обычных:"), 0, 0);
        grid.add(toggleOrdinaryAIBtn, 1, 0);
        grid.add(new Label("Приоритет обычных:"), 0, 1);
        grid.add(priorityOrdinaryCombo, 1, 1);

        grid.add(new Label("Поток альбиносов:"), 0, 2);
        grid.add(toggleAlbinoAIBtn, 1, 2);
        grid.add(new Label("Приоритет альбиносов:"), 0, 3);
        grid.add(priorityAlbinoCombo, 1, 3);

        TitledPane titledPane = new TitledPane("Управление потоками ОИ", grid);
        titledPane.setCollapsible(false);
        return titledPane;
    }

    private TitledPane createParametersPane() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setMinWidth(120);
        col2.setMaxWidth(120);
        grid.getColumnConstraints().addAll(col1, col2);

        grid.add(new Label("Период рождения обычных:"), 0, 0);
        ordinaryPeriodField = new TextField("2.0");
        ordinaryPeriodField.setPrefWidth(120);
        grid.add(ordinaryPeriodField, 1, 0);

        grid.add(new Label("Период рождения альбиносов:"), 0, 1);
        albinoPeriodField = new TextField("3.0");
        albinoPeriodField.setPrefWidth(120);
        grid.add(albinoPeriodField, 1, 1);

        grid.add(new Label("Время жизни обычных:"), 0, 2);
        ordinaryLifeField = new TextField("5");
        ordinaryLifeField.setPrefWidth(120);
        grid.add(ordinaryLifeField, 1, 2);

        grid.add(new Label("Время жизни альбиносов:"), 0, 3);
        albinoLifeField = new TextField("7");
        albinoLifeField.setPrefWidth(120);
        grid.add(albinoLifeField, 1, 3);

        grid.add(new Label("Вероятность рождения:"), 0, 4);
        probabilityComboBox = new ComboBox<>();
        probabilityComboBox.getItems().addAll("0%", "10%", "20%", "30%", "40%", "50%", "60%", "70%", "80%", "90%", "100%");
        probabilityComboBox.setValue("50%");
        probabilityComboBox.setPrefWidth(120);
        grid.add(probabilityComboBox, 1, 4);

        grid.add(new Label("Макс. % альбиносов:"), 0, 5);
        probabilityListView = new ListView<>();
        probabilityListView.getItems().addAll("0%", "10%", "20%", "30%", "40%", "50%", "60%", "70%", "80%", "90%", "100%");
        probabilityListView.getSelectionModel().select(2);
        probabilityListView.setPrefHeight(100);
        probabilityListView.setPrefWidth(120);
        grid.add(probabilityListView, 1, 5);

        Button applyButton = new Button("Применить");
        applyButton.setPrefWidth(120);
        applyButton.setOnAction(e -> applyParameters());
        grid.add(applyButton, 1, 6);

        TitledPane titledPane = new TitledPane("Параметры симуляции", grid);
        titledPane.setCollapsible(false);
        return titledPane;
    }

    private int parsePriority(String value) {
        if (value.contains("1 ")) return Thread.MIN_PRIORITY;
        if (value.contains("10 ")) return Thread.MAX_PRIORITY;
        return Thread.NORM_PRIORITY;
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
        menuBar.getMenus().add(fileMenu);
    }

    private void createToolBar() {
        toolBar = new ToolBar();
        Button newButton = new Button("Новая");
        newButton.setOnAction(e -> startSimulation());
        Button stopBtn = new Button("Стоп");
        stopBtn.setOnAction(e -> stopSimulation());
        toolBar.getItems().addAll(newButton, stopBtn);
    }

    private void applyParameters() {
        try {
            habitat.setBirthPeriodOrdinary(Double.parseDouble(ordinaryPeriodField.getText().trim()));
            habitat.setBirthPeriodAlbino(Double.parseDouble(albinoPeriodField.getText().trim()));
            habitat.setLifeTimeOrdinary(Long.parseLong(ordinaryLifeField.getText().trim()));
            habitat.setLifeTimeAlbino(Long.parseLong(albinoLifeField.getText().trim()));
            habitat.setBirthProbability(Integer.parseInt(probabilityComboBox.getValue().replace("%", "")) / 100.0);
            habitat.setMaxAlbinoPercent(Integer.parseInt(probabilityListView.getSelectionModel().getSelectedItem().replace("%", "")));

            habitat.setPriorityOrdinary(parsePriority(priorityOrdinaryCombo.getValue()));
            habitat.setPriorityAlbino(parsePriority(priorityAlbinoCombo.getValue()));
            habitat.setOrdinaryAIActive(toggleOrdinaryAIBtn.isSelected());
            habitat.setAlbinoAIActive(toggleAlbinoAIBtn.isSelected());
        } catch (Exception e) {
            showErrorDialog("Ошибка ввода", "Некорректные числовые параметры.");
        }
    }

    private void startSimulation() {
        if (!isSimulationRunning) {
            applyParameters();
            isSimulationRunning = true;
            habitat.startSimulation();
            gameTimer.start();
            startButton.setDisable(true);
            stopButton.setDisable(false);
        }
    }

    private void stopSimulation() {
        if (isSimulationRunning) {
            isSimulationRunning = false;
            gameTimer.stop();
            habitat.pauseSimulation();

            long totalTime = habitat.getTotalElapsedSeconds();
            long ordinaryCount = ObjectManager.getInstance().getOrdinaryCount();
            long albinoCount = ObjectManager.getInstance().getAlbinoCount();

            if (showInfoCheckBox.isSelected()) {
                StatisticsDialog dialog = new StatisticsDialog(totalTime, ordinaryCount, albinoCount);
                dialog.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        finishSimulationProcessing();
                    } else {
                        resumeSimulation();
                    }
                });
            } else {
                finishSimulationProcessing();
            }
        }
    }

    private void finishSimulationProcessing() {
        isSimulationRunning = false;
        gameTimer.stop();
        habitat.stopSimulation();
        startButton.setDisable(false);
        stopButton.setDisable(true);
        ObjectManager.getInstance().clearObjects();
        render();
    }

    private void resumeSimulation() {
        isSimulationRunning = true;
        habitat.resumeSimulation();
        gameTimer.start();
        startButton.setDisable(true);
        stopButton.setDisable(false);
    }

    private void toggleTimeVisibility() {
        showTimeRadio.setSelected(!showTimeRadio.isSelected());
    }

    private void render() {
        visualizationArea.getChildren().removeIf(node -> node instanceof ImageView);
        for (BaseObject obj : ObjectManager.getInstance().getObjects()) {
            visualizationArea.getChildren().add(obj.getVisualNode());
        }
    }

    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
