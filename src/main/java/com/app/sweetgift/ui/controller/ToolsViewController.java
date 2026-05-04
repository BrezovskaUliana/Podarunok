package com.app.sweetgift.ui.controller;

import com.app.sweetgift.dto.SweetDTO;
import com.app.sweetgift.model.Sweet;
import com.app.sweetgift.service.DataExportService;
import com.app.sweetgift.service.DataImportService;
import com.app.sweetgift.service.GiftService;
import com.app.sweetgift.service.SweetService;
import com.app.sweetgift.service.impl.GiftServiceImpl;
import com.app.sweetgift.service.impl.SweetServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Контролер вкладки інструментів.
 * Реалізує пошук за вмістом цукру та калорійністю, а також відображає статистику.
 */
public class ToolsViewController extends BaseController {

    // ─── FXML поля — пошук за цукром ─────────────────────────────────────────

    @FXML private TextField             minSugarField;
    @FXML private TextField             maxSugarField;
    @FXML private TableView<SweetDTO>   sugarSearchResultsTable;
    @FXML private TableColumn<SweetDTO, String>  sugarNameCol;
    @FXML private TableColumn<SweetDTO, Double>  sugarValueCol;
    @FXML private TableColumn<SweetDTO, String>  sugarTypeCol;

    // ─── FXML поля — пошук за калоріями ──────────────────────────────────────

    @FXML private TextField             minCalorieField;
    @FXML private TextField             maxCalorieField;
    @FXML private TableView<SweetDTO>   calorieSearchResultsTable;
    @FXML private TableColumn<SweetDTO, String>  calNameCol;
    @FXML private TableColumn<SweetDTO, Double>  calValueCol;
    @FXML private TableColumn<SweetDTO, String>  calTypeCol;

    // ─── FXML поля — статистика ───────────────────────────────────────────────

    @FXML private Label totalSweetsLabel;
    @FXML private Label totalGiftsLabel;
    @FXML private Label avgSugarLabel;
    @FXML private Label avgCaloriesLabel;
    @FXML private Label countChocolateLabel;
    @FXML private Label countHardLabel;
    @FXML private Label countJellyLabel;
    @FXML private Label countNougatLabel;
    @FXML private Label countMarmaladeLabel;
    @FXML private Label statusLabel;

    // ─── Залежності ──────────────────────────────────────────────────────────

    protected SweetService      sweetService;
    protected GiftService       giftService;
    protected DataExportService exportService;
    protected DataImportService importService;

    private final ObservableList<SweetDTO> sugarResults   = FXCollections.observableArrayList();
    private final ObservableList<SweetDTO> calorieResults = FXCollections.observableArrayList();

    // ─── Ініціалізація ───────────────────────────────────────────────────────

    @Override
    public void initialize() {
        logger.info("Ініціалізація ToolsViewController");
        try {
            if (sweetService  == null) sweetService  = new SweetServiceImpl();
            if (giftService   == null) giftService   = new GiftServiceImpl();
            if (exportService == null) exportService = new DataExportService(sweetService, giftService);
            if (importService == null) importService = new DataImportService();
            setupSearchTables();
            loadStatistics();
            logger.info("ToolsViewController успішно ініціалізовано");
        } catch (Exception e) {
            handleError(e, "Помилка ініціалізації вкладки інструментів");
        }
    }

    private void setupSearchTables() {
        logger.debug("Налаштування таблиць пошуку");

        // Таблиця результатів за цукром
        if (sugarSearchResultsTable != null) {
            if (sugarNameCol  != null) sugarNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
            if (sugarValueCol != null) sugarValueCol.setCellValueFactory(new PropertyValueFactory<>("sugarContent"));
            if (sugarTypeCol  != null) sugarTypeCol.setCellValueFactory(new PropertyValueFactory<>("candyType"));
            sugarSearchResultsTable.setItems(sugarResults);
            sugarSearchResultsTable.setPlaceholder(new Label("Введіть діапазон і натисніть «Пошук»"));
        }

        // Таблиця результатів за калоріями
        if (calorieSearchResultsTable != null) {
            if (calNameCol  != null) calNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
            if (calValueCol != null) calValueCol.setCellValueFactory(new PropertyValueFactory<>("calories"));
            if (calTypeCol  != null) calTypeCol.setCellValueFactory(new PropertyValueFactory<>("candyType"));
            calorieSearchResultsTable.setItems(calorieResults);
            calorieSearchResultsTable.setPlaceholder(new Label("Введіть діапазон і натисніть «Пошук»"));
        }
    }

    private void loadStatistics() {
        logger.debug("Завантаження статистики");
        try {
            long sweetCount = sweetService.getTotalSweets();
            long giftCount  = giftService.getTotalGifts();

            List<Sweet> allSweets = sweetService.getAllSweets();
            double avgSugar    = allSweets.stream().mapToDouble(Sweet::getSugarContent).average().orElse(0.0);
            double avgCalories = allSweets.stream().mapToDouble(Sweet::getCalories).average().orElse(0.0);

            if (totalSweetsLabel  != null) totalSweetsLabel.setText(String.valueOf(sweetCount));
            if (totalGiftsLabel   != null) totalGiftsLabel.setText(String.valueOf(giftCount));
            if (avgSugarLabel     != null) avgSugarLabel.setText(String.format("%.1f%%", avgSugar));
            if (avgCaloriesLabel  != null) avgCaloriesLabel.setText(String.format("%.0f ккал", avgCalories));

            Map<String, Long> byType = allSweets.stream()
                    .collect(Collectors.groupingBy(Sweet::getCandyType, Collectors.counting()));
            if (countChocolateLabel != null) countChocolateLabel.setText(String.valueOf(byType.getOrDefault("CHOCOLATE",       0L)));
            if (countHardLabel      != null) countHardLabel.setText(String.valueOf(byType.getOrDefault("HARD_CANDY",           0L)));
            if (countJellyLabel     != null) countJellyLabel.setText(String.valueOf(byType.getOrDefault("JELLY_CANDY",         0L)));
            if (countNougatLabel    != null) countNougatLabel.setText(String.valueOf(byType.getOrDefault("NOUGAT_CANDY",       0L)));
            if (countMarmaladeLabel != null) countMarmaladeLabel.setText(String.valueOf(byType.getOrDefault("MARMALADE_CANDY", 0L)));

            setStatus("Статистику оновлено");
        } catch (Exception e) {
            logger.warn("Помилка завантаження статистики: {}", e.getMessage());
            setStatus("Помилка завантаження статистики");
        }
    }

    // ─── Обробники кнопок ────────────────────────────────────────────────────

    @FXML
    private void handleSugarSearch() {
        logger.debug("Пошук за вмістом цукру");
        try {
            double min = parseDouble(minSugarField, 0.0);
            double max = parseDouble(maxSugarField, 100.0);

            if (min > max) {
                showErrorDialog("Помилка вводу", "Мінімальне значення не може бути більше максимального.");
                return;
            }

            sugarResults.clear();
            sweetService.findSweetsBySugarRange(min, max).stream()
                        .map(SweetDTO::new)
                        .forEach(sugarResults::add);

            setStatus("Знайдено " + sugarResults.size() + " результатів за вмістом цукру");
        } catch (NumberFormatException e) {
            showErrorDialog("Помилка вводу", "Введіть коректні числові значення для цукру.");
        }
    }

    @FXML
    private void handleCalorieSearch() {
        logger.debug("Пошук за калорійністю");
        try {
            double min = parseDouble(minCalorieField, 0.0);
            double max = parseDouble(maxCalorieField, 10000.0);

            if (min > max) {
                showErrorDialog("Помилка вводу", "Мінімальне значення не може бути більше максимального.");
                return;
            }

            calorieResults.clear();
            sweetService.findSweetsByCalorieRange(min, max).stream()
                        .map(SweetDTO::new)
                        .forEach(calorieResults::add);

            setStatus("Знайдено " + calorieResults.size() + " результатів за калорійністю");
        } catch (NumberFormatException e) {
            showErrorDialog("Помилка вводу", "Введіть коректні числові значення для калорій.");
        }
    }

    @FXML
    private void handleRefreshStatistics() {
        logger.info("Оновлення статистики");
        loadStatistics();
    }

    // ─── Допоміжні методи ────────────────────────────────────────────────────

    private double parseDouble(TextField field, double defaultValue) {
        if (field == null || field.getText().isBlank()) return defaultValue;
        return Double.parseDouble(field.getText().trim());
    }

    private void setStatus(String text) {
        if (statusLabel != null) statusLabel.setText(text);
    }

    // ─── Імпорт / Експорт ────────────────────────────────────────────────────

    @FXML
    private void handleExportJson() {
        File file = chooseFile(false, "Зберегти як JSON",
                new FileChooser.ExtensionFilter("JSON файли", "*.json"), "export.json");
        if (file == null) return;
        try {
            exportService.exportToJson(file);
            setStatus("Експортовано у " + file.getName());
            showInfoDialog("Експорт завершено", "Дані збережено:\n" + file.getAbsolutePath());
        } catch (Exception e) {
            handleError(e, "Помилка експорту JSON");
        }
    }

    @FXML
    private void handleExportCsv() {
        File file = chooseFile(false, "Зберегти як CSV",
                new FileChooser.ExtensionFilter("CSV файли", "*.csv"), "sweets.csv");
        if (file == null) return;
        try {
            exportService.exportSweetsToCSV(file);
            setStatus("Цукерки експортовано у " + file.getName());
            showInfoDialog("Експорт завершено", "Цукерки збережено:\n" + file.getAbsolutePath());
        } catch (Exception e) {
            handleError(e, "Помилка експорту CSV");
        }
    }

    @FXML
    private void handleExportExcel() {
        File file = chooseFile(false, "Зберегти як Excel",
                new FileChooser.ExtensionFilter("Excel файли", "*.xlsx"), "export.xlsx");
        if (file == null) return;
        try {
            exportService.exportToExcel(file);
            setStatus("Дані експортовано у " + file.getName());
            showInfoDialog("Експорт завершено", "Дані збережено:\n" + file.getAbsolutePath());
        } catch (Exception e) {
            handleError(e, "Помилка експорту Excel");
        }
    }

    @FXML
    private void handleImportJson() {
        File file = chooseFile(true, "Відкрити JSON файл",
                new FileChooser.ExtensionFilter("JSON файли", "*.json"), null);
        if (file == null) return;
        try {
            List<Sweet> imported = importService.importSweetsFromJson(file);
            int saved = saveImportedSweets(imported);
            setStatus("Імпортовано " + saved + " цукерок з JSON");
            showInfoDialog("Імпорт завершено", "Імпортовано та збережено: " + saved + " цукерок.\nПерейдіть на вкладку «Цукерки» для перегляду.");
            loadStatistics();
        } catch (Exception e) {
            handleError(e, "Помилка імпорту JSON");
        }
    }

    @FXML
    private void handleImportCsv() {
        File file = chooseFile(true, "Відкрити CSV файл",
                new FileChooser.ExtensionFilter("CSV файли", "*.csv"), null);
        if (file == null) return;
        try {
            List<Sweet> imported = importService.importSweetsFromCSV(file);
            int saved = saveImportedSweets(imported);
            setStatus("Імпортовано " + saved + " цукерок з CSV");
            showInfoDialog("Імпорт завершено", "Імпортовано та збережено: " + saved + " цукерок.\nПерейдіть на вкладку «Цукерки» для перегляду.");
            loadStatistics();
        } catch (Exception e) {
            handleError(e, "Помилка імпорту CSV");
        }
    }

    @FXML
    private void handleImportExcel() {
        File file = chooseFile(true, "Відкрити Excel файл",
                new FileChooser.ExtensionFilter("Excel файли", "*.xlsx", "*.xls"), null);
        if (file == null) return;
        try {
            List<Sweet> imported = importService.importSweetsFromExcel(file);
            int saved = saveImportedSweets(imported);
            setStatus("Імпортовано " + saved + " цукерок з Excel");
            showInfoDialog("Імпорт завершено", "Імпортовано та збережено: " + saved + " цукерок.\nПерейдіть на вкладку «Цукерки» для перегляду.");
            loadStatistics();
        } catch (Exception e) {
            handleError(e, "Помилка імпорту Excel");
        }
    }

    protected File chooseFile(boolean open, String title, FileChooser.ExtensionFilter filter, String initName) {
        FileChooser fc = new FileChooser();
        fc.setTitle(title);
        fc.getExtensionFilters().add(filter);
        if (initName != null) fc.setInitialFileName(initName);
        return open ? fc.showOpenDialog(getStage()) : fc.showSaveDialog(getStage());
    }

    private int saveImportedSweets(List<Sweet> sweets) {
        int count = 0;
        for (Sweet s : sweets) {
            if (sweetService.createSweet(s) != null) count++;
        }
        return count;
    }

    protected Stage getStage() {
        return (Stage) statusLabel.getScene().getWindow();
    }

    // ─── Оновлення ───────────────────────────────────────────────────────────

    @Override
    public void refreshView() {
        logger.debug("Оновлення вкладки інструментів");
        loadStatistics();
    }
}

