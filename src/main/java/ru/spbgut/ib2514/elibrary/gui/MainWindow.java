package ru.spbgut.ib2514.elibrary.gui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.spbgut.ib2514.elibrary.config.AppConfig;
import ru.spbgut.ib2514.elibrary.exception.AnalyzerException;
import ru.spbgut.ib2514.elibrary.model.AnalysisReport;
import ru.spbgut.ib2514.elibrary.model.AuthorStatistics;
import ru.spbgut.ib2514.elibrary.report.JsonReportWriter;
import ru.spbgut.ib2514.elibrary.service.PublicationActivityAnalyzer;

import java.io.File;
import java.nio.file.Path;
import java.util.function.ToIntFunction;

/**
 * Минимальный графический интерфейс приложения: выбор файла с идентификаторами
 * авторов, запуск анализа в фоновом потоке и таблица полученной статистики.
 */
public class MainWindow extends Application {

    private static final Logger LOG = LogManager.getLogger(MainWindow.class);

    private static final int WINDOW_WIDTH = 980;
    private static final int WINDOW_HEIGHT = 640;
    private static final int LOG_AREA_HEIGHT = 150;

    private final TextField inputField = new TextField();
    private final TextField outputField = new TextField(AppConfig.DEFAULT_OUTPUT_FILE);
    private final TextArea logArea = new TextArea();
    private final TableView<AuthorStatistics> statisticsTable = new TableView<>();
    private final ProgressIndicator progressIndicator = new ProgressIndicator();
    private final Button analyzeButton = new Button("Анализировать");

    /**
     * Запускает графический интерфейс приложения.
     */
    public static void launchApp() {
        Application.launch(MainWindow.class);
    }

    /**
     * Формирует и показывает главное окно приложения.
     *
     * @param stage главное окно
     */
    @Override
    public void start(Stage stage) {
        configureTable();
        BorderPane root = new BorderPane();
        root.setTop(buildInputPanel());
        root.setCenter(buildContentPanel());
        stage.setTitle("Анализатор публикационной активности автора (eLibrary)");
        stage.setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
        stage.show();
        inputField.requestFocus();
        appendLog("Готов к работе. Выберите файл со списком authorId и нажмите «Анализировать».");
    }

    /**
     * Создаёт панель выбора исходного файла, файла результата и кнопки запуска.
     *
     * @return панель ввода
     */
    private VBox buildInputPanel() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.add(new Label("Файл с authorId:"), 0, 0);
        grid.add(inputField, 1, 0);
        grid.add(createBrowseButton("Обзор…", true), 2, 0);
        grid.add(new Label("Файл результата:"), 0, 1);
        grid.add(outputField, 1, 1);
        grid.add(createBrowseButton("Обзор…", false), 2, 1);
        GridPane.setHgrow(inputField, Priority.ALWAYS);
        GridPane.setHgrow(outputField, Priority.ALWAYS);

        progressIndicator.setVisible(false);
        progressIndicator.setPrefSize(22, 22);
        analyzeButton.setOnAction(event -> startAnalysis());
        inputField.setOnAction(event -> startAnalysis());
        HBox actions = new HBox(10, analyzeButton, progressIndicator);
        actions.setPadding(new Insets(4, 0, 0, 0));

        VBox panel = new VBox(10, grid, actions);
        panel.setPadding(new Insets(12));
        return panel;
    }

    /**
     * Создаёт кнопку выбора файла.
     *
     * @param title            надпись на кнопке
     * @param forAuthorIdFile  {@code true} для выбора исходного файла, {@code false} для файла результата
     * @return кнопка выбора файла
     */
    private Button createBrowseButton(String title, boolean forAuthorIdFile) {
        Button button = new Button(title);
        button.setOnAction(event -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle(forAuthorIdFile ? "Файл со списком authorId" : "Файл результата");
            File file = forAuthorIdFile ? chooser.showOpenDialog(null) : chooser.showSaveDialog(null);
            if (file != null) {
                TextField target = forAuthorIdFile ? inputField : outputField;
                target.setText(file.getAbsolutePath());
            }
        });
        return button;
    }

    /**
     * Создаёт центральную часть окна: таблицу статистики и журнал работы.
     *
     * @return панель содержимого
     */
    private VBox buildContentPanel() {
        logArea.setEditable(false);
        logArea.setPrefRowCount(8);
        logArea.setPrefHeight(LOG_AREA_HEIGHT);
        VBox.setVgrow(statisticsTable, Priority.ALWAYS);
        VBox content = new VBox(10, statisticsTable, new Label("Журнал работы:"), logArea);
        content.setPadding(new Insets(0, 12, 12, 12));
        return content;
    }

    /**
     * Настраивает колонки таблицы статистики.
     */
    private void configureTable() {
        statisticsTable.getColumns().add(createTextColumn("ID автора", 100,
                AuthorStatistics::authorId));
        statisticsTable.getColumns().add(createTextColumn("ФИО автора", 260,
                AuthorStatistics::authorName));
        statisticsTable.getColumns().add(createNumberColumn("Публикаций", 100,
                AuthorStatistics::publicationCount));
        statisticsTable.getColumns().add(createNumberColumn("Без цитирований", 120,
                AuthorStatistics::zeroCitedCount));
        statisticsTable.getColumns().add(createNumberColumn("Индекс Хирша", 110,
                AuthorStatistics::hirschIndex));
        statisticsTable.getColumns().add(createNumberColumn("Цитирований", 100,
                AuthorStatistics::totalCitations));
        statisticsTable.setPlaceholder(new Label("Данных пока нет"));
        statisticsTable.setPrefHeight(320);
    }

    /**
     * Создаёт текстовую колонку таблицы.
     *
     * @param title  заголовок колонки
     * @param width  ширина колонки
     * @param getter функция получения значения из статистики автора
     * @return настроенная колонка
     */
    private TableColumn<AuthorStatistics, String> createTextColumn(
            String title, int width, java.util.function.Function<AuthorStatistics, String> getter) {
        TableColumn<AuthorStatistics, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(getter.apply(data.getValue())));
        column.setPrefWidth(width);
        return column;
    }

    /**
     * Создаёт числовую колонку таблицы.
     *
     * @param title  заголовок колонки
     * @param width  ширина колонки
     * @param getter функция получения числового значения
     * @return настроенная колонка
     */
    private TableColumn<AuthorStatistics, Integer> createNumberColumn(
            String title, int width, ToIntFunction<AuthorStatistics> getter) {
        TableColumn<AuthorStatistics, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(getter.applyAsInt(data.getValue())));
        column.setPrefWidth(width);
        return column;
    }

    /**
     * Запускает анализ в фоновом потоке и обновляет элементы управления.
     */
    private void startAnalysis() {
        String inputPath = inputField.getText().trim();
        if (inputPath.isEmpty()) {
            showError("Не выбран файл со списком authorId");
            return;
        }
        setBusy(true);
        Task<AnalysisReport> task = createAnalysisTask(Path.of(inputPath), Path.of(outputField.getText().trim()));
        task.setOnSucceeded(event -> handleSuccess(task.getValue()));
        task.setOnFailed(event -> handleFailure(task.getException()));
        Thread worker = new Thread(task, "analysis-worker");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Создаёт фоновую задачу анализа.
     *
     * @param inputFile  файл со списком идентификаторов авторов
     * @param outputFile файл результата
     * @return задача анализа
     */
    private Task<AnalysisReport> createAnalysisTask(Path inputFile, Path outputFile) {
        return new Task<>() {
            @Override
            protected AnalysisReport call() {
                updateMessage("Чтение файла и запросы к elibrary.ru…");
                AnalysisReport report = new PublicationActivityAnalyzer().analyze(inputFile);
                new JsonReportWriter().write(report, outputFile);
                return report;
            }
        };
    }

    /**
     * Обрабатывает успешное завершение анализа.
     *
     * @param report полученный отчёт
     */
    private void handleSuccess(AnalysisReport report) {
        statisticsTable.getItems().setAll(report.authors());
        statisticsTable.refresh();
        LOG.info("Таблица заполнена: строк {}, колонок {}", statisticsTable.getItems().size(),
                statisticsTable.getColumns().size());
        appendLog("Анализ завершён. Авторов обработано: " + report.authors().size()
                + ", ошибок: " + report.failures().size());
        report.authors().forEach(statistics -> appendLog("  " + statistics.authorId() + " — "
                + statistics.authorName() + ": публикаций " + statistics.publicationCount()
                + ", без цитирований " + statistics.zeroCitedCount()
                + ", индекс Хирша " + statistics.hirschIndex()));
        report.failures().forEach(failure -> appendLog("  Ошибка по автору "
                + failure.authorId() + ": " + failure.reason()));
        setBusy(false);
    }

    /**
     * Обрабатывает ошибку выполнения анализа.
     *
     * @param error возникшее исключение
     */
    private void handleFailure(Throwable error) {
        setBusy(false);
        String message = error instanceof AnalyzerException
                ? error.getMessage()
                : "Непредвиденная ошибка: " + error.getMessage();
        LOG.error("Ошибка графического режима: {}", message, error);
        appendLog("Ошибка: " + message);
        showError(message);
    }

    /**
     * Переключает доступность элементов управления на время анализа.
     *
     * @param busy признак выполняющегося анализа
     */
    private void setBusy(boolean busy) {
        analyzeButton.setDisable(busy);
        progressIndicator.setVisible(busy);
        if (busy) {
            appendLog("Запросы к elibrary.ru выполняются, это может занять несколько секунд…");
        }
    }

    /**
     * Показывает окно с сообщением об ошибке.
     *
     * @param message текст сообщения
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Не удалось выполнить анализ");
        alert.setContentText(message);
        Platform.runLater(alert::showAndWait);
    }

    /**
     * Добавляет строку в журнал работы приложения.
     *
     * @param message текст сообщения
     */
    private void appendLog(String message) {
        Platform.runLater(() -> logArea.appendText(message + System.lineSeparator()));
    }
}
