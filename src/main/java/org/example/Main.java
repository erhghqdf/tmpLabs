package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.File;
import java.io.PrintWriter;

public class Main extends Application {
    private static final int HABITAT_SIZE = 675;
    private static final int CONTROL_PANEL_WIDTH = 500;
    private static final int WINDOW_WIDTH = 1195;
    private static final int WINDOW_HEIGHT = 750;

    private Config config = new Config();
    private ConsoleCommand consoleCommandThread;
    private TextArea consoleArea;
    private Stage consoleStage;

    private Habitat habitat;
    private Pane visualizationArea;
    private BorderPane root;
    private Label timerLabel;
    private javafx.animation.AnimationTimer gameTimer;
    private boolean isSimulationRunning = false;
    private long currentSimulationSeconds = 0;
    private long lastTimerUpdate = 0;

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

    // ЖИЗНЕННЫЙ ЦИКЛ JAVAFX

    @Override
    public void start(Stage primaryStage) {
        initUI(primaryStage);
        initTimer();
        initConfig();
        primaryStage.show();
    }

    @Override
    public void stop() {
        System.out.println("Программа закрывается, сохраняю конфиг...");
        saveUItoConfig();
        config.save();
    }

    // ИНИЦИАЛИЗАЦИЯ

    private void initUI(Stage primaryStage) {
        root = new BorderPane();
        habitat = new Habitat(HABITAT_SIZE, HABITAT_SIZE);
        visualizationArea = createVisualizationArea();

        VBox controlPanel = createControlPanel();
        ScrollPane scrollPane = createScrollPane(controlPanel);

        createMenuBar();
        createToolBar();

        VBox topPanel = new VBox(menuBar, toolBar);
        root.setTop(topPanel);
        root.setRight(scrollPane);

        timerLabel = new Label("Время: " + currentSimulationSeconds + "с");
        timerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold");

        StackPane visualizationWithTimer = new StackPane(visualizationArea, timerLabel);
        StackPane.setAlignment(timerLabel, Pos.TOP_LEFT);
        StackPane.setMargin(timerLabel, new Insets(10));
        root.setCenter(visualizationWithTimer);

        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case B -> startSimulation();
                case E -> stopSimulation();
                case T -> toggleTimeVisibility();
            }
        });

        primaryStage.setTitle("Лабораторная работа №5");
        primaryStage.setScene(scene);
    }

    private Pane createVisualizationArea() {
        Pane area = new Pane();
        area.setStyle("-fx-background-color: white; -fx-border-color: lightgray;");
        area.setPrefSize(HABITAT_SIZE, HABITAT_SIZE);
        return area;
    }

    private ScrollPane createScrollPane(VBox controlPanel) {
        ScrollPane scrollPane = new ScrollPane(controlPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: #f0f0f0;");
        scrollPane.setPrefWidth(CONTROL_PANEL_WIDTH);
        return scrollPane;
    }

    private void initTimer() {
        gameTimer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                if (isSimulationRunning) {
                    if (lastTimerUpdate == 0) {
                        lastTimerUpdate = now;
                        return;
                    }

                    long elapsedNanos = now - lastTimerUpdate;
                    long elapsedMillis = elapsedNanos / 1_000_000;

                    if (elapsedMillis >= 1000) {
                        currentSimulationSeconds++;
                        lastTimerUpdate = now;
                        habitat.update(currentSimulationSeconds);

                        if (showTimeRadio.isSelected()) {
                            timerLabel.setText("Время: " + currentSimulationSeconds + "с");
                            timerLabel.setVisible(true);
                        } else {
                            timerLabel.setVisible(false);
                        }
                    }
                    render();
                }
            }
        };
    }

    private void initConfig() {
        config.load();
        applyConfigToUI();
        applyConfigToHabitat();
    }

    // СОЗДАНИЕ ПАНЕЛЕЙ УПРАВЛЕНИЯ

    private VBox createControlPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: gray;");

        Label titleLabel = new Label("Панель управления");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        HBox buttonBox = createButtonBox();
        VBox timeBox = createTimeBox();
        TitledPane threadsPane = createThreadsControlPane();
        TitledPane paramsPane = createParametersPane();

        panel.getChildren().addAll(
                titleLabel,
                buttonBox,
                currentObjectsButton,
                new Separator(),
                showInfoCheckBox,
                timeBox,
                new Separator(),
                threadsPane,
                paramsPane
        );
        return panel;
    }

    private HBox createButtonBox() {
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
        currentObjectsButton.setOnAction(e -> showCurrentObjectsDialog());

        buttonBox.getChildren().addAll(startButton, stopButton);

        showInfoCheckBox = new CheckBox("Показывать информацию");
        showInfoCheckBox.setSelected(true);

        return buttonBox;
    }

    private VBox createTimeBox() {
        Label timeLabel = new Label("Отображение времени:");
        timeToggleGroup = new ToggleGroup();
        showTimeRadio = new RadioButton("Показывать время");
        hideTimeRadio = new RadioButton("Скрывать время");
        showTimeRadio.setToggleGroup(timeToggleGroup);
        hideTimeRadio.setToggleGroup(timeToggleGroup);
        showTimeRadio.setSelected(true);

        VBox timeBox = new VBox(5, timeLabel, showTimeRadio, hideTimeRadio);
        timeBox.setStyle("-fx-border-color: lightgray; -fx-border-radius: 5; -fx-padding: 10;");
        return timeBox;
    }

    private TitledPane createThreadsControlPane() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        setupGridColumns(grid);
        setupThreadsControls(grid);

        TitledPane titledPane = new TitledPane("Управление потоками", grid);
        titledPane.setCollapsible(false);
        return titledPane;
    }

    private void setupGridColumns(GridPane grid) {
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setMinWidth(120);
        col2.setMaxWidth(120);
        grid.getColumnConstraints().addAll(col1, col2);
    }

    private void setupThreadsControls(GridPane grid) {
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
    }

    private TitledPane createParametersPane() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        setupGridColumns(grid);
        setupParametersControls(grid);

        TitledPane titledPane = new TitledPane("Параметры симуляции", grid);
        titledPane.setCollapsible(false);
        return titledPane;
    }

    private void setupParametersControls(GridPane grid) {
        ordinaryPeriodField = new TextField("2.0");
        ordinaryPeriodField.setPrefWidth(120);
        albinoPeriodField = new TextField("3.0");
        albinoPeriodField.setPrefWidth(120);
        ordinaryLifeField = new TextField("5");
        ordinaryLifeField.setPrefWidth(120);
        albinoLifeField = new TextField("7");
        albinoLifeField.setPrefWidth(120);

        probabilityComboBox = new ComboBox<>();
        probabilityComboBox.getItems().addAll("0%", "10%", "20%", "30%", "40%", "50%", "60%", "70%", "80%", "90%", "100%");
        probabilityComboBox.setValue("50%");
        probabilityComboBox.setPrefWidth(120);

        probabilityListView = new ListView<>();
        probabilityListView.getItems().addAll("0%", "10%", "20%", "30%", "40%", "50%", "60%", "70%", "80%", "90%", "100%");
        probabilityListView.getSelectionModel().select(2);
        probabilityListView.setPrefHeight(100);
        probabilityListView.setPrefWidth(120);

        Button applyButton = new Button("Применить");
        applyButton.setPrefWidth(120);
        applyButton.setOnAction(e -> applyParameters());

        grid.add(new Label("Период рождения обычных:"), 0, 0);
        grid.add(ordinaryPeriodField, 1, 0);
        grid.add(new Label("Период рождения альбиносов:"), 0, 1);
        grid.add(albinoPeriodField, 1, 1);
        grid.add(new Label("Время жизни обычных:"), 0, 2);
        grid.add(ordinaryLifeField, 1, 2);
        grid.add(new Label("Время жизни альбиносов:"), 0, 3);
        grid.add(albinoLifeField, 1, 3);
        grid.add(new Label("Вероятность рождения:"), 0, 4);
        grid.add(probabilityComboBox, 1, 4);
        grid.add(new Label("Макс. % альбиносов:"), 0, 5);
        grid.add(probabilityListView, 1, 5);
        grid.add(applyButton, 1, 6);
    }

    //  МЕНЮ И ТУЛБАР

    private void createMenuBar() {
        menuBar = new MenuBar();
        Menu fileMenu = new Menu("Файл");

        MenuItem newSimulationItem = new MenuItem("Новая симуляция");
        newSimulationItem.setOnAction(e -> resetSimulation());

        MenuItem saveSimItem = new MenuItem("Сохранить симуляцию");
        saveSimItem.setOnAction(e -> saveSimulationToFile());

        MenuItem loadSimItem = new MenuItem("Загрузить симуляцию");
        loadSimItem.setOnAction(e -> loadSimulationFromFile());

        MenuItem exitItem = new MenuItem("Выход");
        exitItem.setOnAction(e -> {
            saveUItoConfig();
            config.save();
            Platform.exit();
        });

        MenuItem consoleItem = new MenuItem("Консоль");
        consoleItem.setOnAction(e -> showConsole());

        fileMenu.getItems().addAll(newSimulationItem, saveSimItem, loadSimItem, new SeparatorMenuItem(), exitItem, new SeparatorMenuItem(), consoleItem);
        menuBar.getMenus().add(fileMenu);
    }

    private void createToolBar() {
        toolBar = new ToolBar();
        Button newButton = new Button("Новая");
        newButton.setOnAction(e -> resetSimulation());
        Button stopBtn = new Button("Стоп");
        stopBtn.setOnAction(e -> stopSimulation());
        toolBar.getItems().addAll(newButton, stopBtn);
    }

    // КОНСОЛЬ

    private void showConsole() {
        if (consoleStage == null) {
            createConsole();
            consoleCommandThread = new ConsoleCommand(consoleArea);
            consoleCommandThread.start();
        }
        consoleStage.show();
        consoleStage.toFront();
    }

    private void createConsole() {
        consoleStage = new Stage();
        consoleStage.setTitle("Консоль");
        consoleStage.setWidth(600);
        consoleStage.setHeight(400);

        consoleArea = new TextArea();
        consoleArea.setEditable(false);
        consoleArea.setStyle("-fx-font-family: monospace;");
        consoleArea.appendText("Консоль готова. Введите команду в поле ниже:\n");
        consoleArea.appendText("Команда: Сократить число кроликов-альбиносов на N%");

        TextField inputField = new TextField();
        inputField.setPromptText("Введите команду...");

        Button sendButton = new Button("Отправить");
        sendButton.setOnAction(e -> {
            String command = inputField.getText();
            if (!command.isEmpty()) {
                PrintWriter writer = consoleCommandThread.getWriter();
                writer.println(command);
                inputField.clear();
            }
        });

        inputField.setOnAction(e -> sendButton.fire());

        VBox consoleLayout = new VBox(10);
        consoleLayout.setPadding(new Insets(10));
        consoleLayout.getChildren().addAll(consoleArea, inputField, sendButton);
        VBox.setVgrow(consoleArea, Priority.ALWAYS);

        Scene consoleScene = new Scene(consoleLayout);
        consoleStage.setScene(consoleScene);
    }

    //  ДИАЛОГИ

    private void showCurrentObjectsDialog() {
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
    }

    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // УПРАВЛЕНИЕ СИМУЛЯЦИЕЙ

    private void startSimulation() {
        if (!isSimulationRunning) {
            applyParameters();
            isSimulationRunning = true;
            habitat.resumeSimulation();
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

    private void resumeSimulation() {
        isSimulationRunning = true;
        habitat.resumeSimulation();
        gameTimer.start();
        startButton.setDisable(true);
        stopButton.setDisable(false);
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

    private void resetSimulation() {
        if (isSimulationRunning) {
            isSimulationRunning = false;
            gameTimer.stop();
        }

        for (BaseObject obj : ObjectManager.getInstance().getObjects()) {
            if (obj.getAiThread() != null) {
                obj.getAiThread().terminate();
            }
        }

        ObjectManager.getInstance().clearObjects();
        habitat.stopSimulation();
        habitat = new Habitat(HABITAT_SIZE, HABITAT_SIZE);

        currentSimulationSeconds = 0;
        lastTimerUpdate = 0;
        isSimulationRunning = false;

        startButton.setDisable(false);
        stopButton.setDisable(true);
        timerLabel.setText("Время: " + currentSimulationSeconds + "с");

        render();
    }

    private void toggleTimeVisibility() {
        showTimeRadio.setSelected(!showTimeRadio.isSelected());
    }

    // ПАРАМЕТРЫ

    private void applyParameters() {
        try {
            double birthProb = Integer.parseInt(probabilityComboBox.getValue().replace("%", "")) / 100.0;
            int maxAlbino = Integer.parseInt(probabilityListView.getSelectionModel().getSelectedItem().replace("%", ""));

            habitat.setBirthPeriodOrdinary(Double.parseDouble(ordinaryPeriodField.getText().trim()));
            habitat.setBirthPeriodAlbino(Double.parseDouble(albinoPeriodField.getText().trim()));
            habitat.setLifeTimeOrdinary(Long.parseLong(ordinaryLifeField.getText().trim()));
            habitat.setLifeTimeAlbino(Long.parseLong(albinoLifeField.getText().trim()));
            habitat.setBirthProbability(birthProb);
            habitat.setMaxAlbinoPercent(maxAlbino);
            habitat.setPriorityOrdinary(parsePriority(priorityOrdinaryCombo.getValue()));
            habitat.setPriorityAlbino(parsePriority(priorityAlbinoCombo.getValue()));
            habitat.setOrdinaryAIActive(toggleOrdinaryAIBtn.isSelected());
            habitat.setAlbinoAIActive(toggleAlbinoAIBtn.isSelected());

            saveUItoConfig();

        } catch (Exception e) {
            showErrorDialog("Ошибка ввода", "Некорректные числовые параметры.");
        }
    }

    private int parsePriority(String value) {
        if (value.contains("1 ")) return Thread.MIN_PRIORITY;
        if (value.contains("10 ")) return Thread.MAX_PRIORITY;
        return Thread.NORM_PRIORITY;
    }

    private String priorityToString(int priority) {
        if (priority == Thread.MIN_PRIORITY) return "1 (Min)";
        if (priority == Thread.MAX_PRIORITY) return "10 (Max)";
        return "5 (Norm)";
    }

    // КОНФИГУРАЦИЯ

    private void applyConfigToUI() {
        ordinaryPeriodField.setText(String.valueOf(config.getBirthPeriodOrdinary()));
        albinoPeriodField.setText(String.valueOf(config.getBirthPeriodAlbino()));
        ordinaryLifeField.setText(String.valueOf(config.getLifeTimeOrdinary()));
        albinoLifeField.setText(String.valueOf(config.getLifeTimeAlbino()));
        probabilityComboBox.setValue((int) (config.getBirthProbability() * 100) + "%");
        probabilityListView.getSelectionModel().select(config.getMaxAlbinoPercent() / 10);
        toggleOrdinaryAIBtn.setSelected(config.isOrdinaryAIActive());
        toggleAlbinoAIBtn.setSelected(config.isAlbinoAIActive());
        priorityOrdinaryCombo.setValue(priorityToString(config.getPriorityOrdinary()));
        priorityAlbinoCombo.setValue(priorityToString(config.getPriorityAlbino()));
    }

    private void applyConfigToHabitat() {
        habitat.setBirthPeriodOrdinary(config.getBirthPeriodOrdinary());
        habitat.setBirthPeriodAlbino(config.getBirthPeriodAlbino());
        habitat.setLifeTimeOrdinary(config.getLifeTimeOrdinary());
        habitat.setLifeTimeAlbino(config.getLifeTimeAlbino());
        habitat.setBirthProbability(config.getBirthProbability());
        habitat.setMaxAlbinoPercent(config.getMaxAlbinoPercent());
        habitat.setOrdinaryAIActive(config.isOrdinaryAIActive());
        habitat.setAlbinoAIActive(config.isAlbinoAIActive());
        habitat.setPriorityOrdinary(config.getPriorityOrdinary());
        habitat.setPriorityAlbino(config.getPriorityAlbino());
    }

    private void saveUItoConfig() {
        config.setBirthPeriodOrdinary(Double.parseDouble(ordinaryPeriodField.getText()));
        config.setBirthPeriodAlbino(Double.parseDouble(albinoPeriodField.getText()));
        config.setLifeTimeOrdinary(Long.parseLong(ordinaryLifeField.getText()));
        config.setLifeTimeAlbino(Long.parseLong(albinoLifeField.getText()));
        config.setBirthProbability(Integer.parseInt(probabilityComboBox.getValue().replace("%", "")) / 100.0);
        config.setMaxAlbinoPercent(Integer.parseInt(probabilityListView.getSelectionModel().getSelectedItem().replace("%", "")));
        config.setOrdinaryAIActive(toggleOrdinaryAIBtn.isSelected());
        config.setAlbinoAIActive(toggleAlbinoAIBtn.isSelected());
        config.setPriorityOrdinary(parsePriority(priorityOrdinaryCombo.getValue()));
        config.setPriorityAlbino(parsePriority(priorityAlbinoCombo.getValue()));
    }

    //  ФАЙЛОВЫЕ ОПЕРАЦИИ

    private void updateUIFromHabitat() {
        ordinaryPeriodField.setText(String.valueOf(habitat.getBirthPeriodOrdinary()));
        albinoPeriodField.setText(String.valueOf(habitat.getBirthPeriodAlbino()));
        ordinaryLifeField.setText(String.valueOf(habitat.getLifeTimeOrdinary()));
        albinoLifeField.setText(String.valueOf(habitat.getLifeTimeAlbino()));
        probabilityComboBox.setValue((int) (habitat.getBirthProbability() * 100) + "%");
        probabilityListView.getSelectionModel().select(habitat.getMaxAlbinoPercent() / 10);
        toggleOrdinaryAIBtn.setSelected(habitat.isOrdinaryAIActive());
        toggleAlbinoAIBtn.setSelected(habitat.isAlbinoAIActive());
        priorityOrdinaryCombo.setValue(priorityToString(habitat.getPriorityOrdinary()));
        priorityAlbinoCombo.setValue(priorityToString(habitat.getPriorityAlbino()));
    }

    private void saveSimulationToFile() {
        boolean originallyRunning = isSimulationRunning;
        if (originallyRunning) {
            habitat.pauseSimulation();
            gameTimer.stop();
        }

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Сохранить симуляцию");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Binary Files (*.bin)", "*.bin"));
        File file = fileChooser.showSaveDialog(root.getScene().getWindow());

        if (file != null) {
            try {
                habitat.saveSimulation(file);
            } catch (Exception ex) {
                showErrorDialog("Ошибка сохранения", "Не удалось сохранить симуляцию в файл: " + ex.getMessage());
            }
        }

        if (originallyRunning) {
            habitat.resumeSimulation();
            gameTimer.start();
        }
    }

    private void loadSimulationFromFile() {
        boolean wasRunning = isSimulationRunning;
        if (wasRunning) {
            finishSimulationProcessing();
        } else {
            for (BaseObject obj : ObjectManager.getInstance().getObjects()) {
                if (obj.getAiThread() != null) {
                    obj.getAiThread().terminate();
                }
            }
            ObjectManager.getInstance().clearObjects();
            render();
        }

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Загрузить симуляцию");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Binary Files (*.bin)", "*.bin"));
        File file = fileChooser.showOpenDialog(root.getScene().getWindow());

        if (file != null) {
            try {
                habitat.loadSimulation(file);

                for (BaseObject obj : ObjectManager.getInstance().getObjects()) {
                    obj.setBirthTime(0);
                }

                currentSimulationSeconds = 0;
                lastTimerUpdate = 0;
                timerLabel.setText("Время: " + currentSimulationSeconds + "с");

                updateUIFromHabitat();
                render();

                isSimulationRunning = false;
                startButton.setDisable(false);
                stopButton.setDisable(true);

                habitat.pauseSimulation();

            } catch (Exception ex) {
                showErrorDialog("Ошибка загрузки", "Не удалось загрузить симуляцию из файла: " + ex.getMessage());
            }
        }
    }

    // ОТРИСОВКА

    private void render() {
        visualizationArea.getChildren().clear();
        for (BaseObject obj : ObjectManager.getInstance().getObjects()) {
            obj.updateVisualPosition();
            visualizationArea.getChildren().add(obj.getVisualNode());
        }
    }
}