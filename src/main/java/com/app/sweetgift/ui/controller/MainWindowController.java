package com.app.sweetgift.ui.controller;

import com.app.sweetgift.model.Gift;
import com.app.sweetgift.model.Sweet;
import com.app.sweetgift.service.DataExportService;
import com.app.sweetgift.service.DataImportService;
import com.app.sweetgift.service.GiftService;
import com.app.sweetgift.service.SweetService;
import com.app.sweetgift.service.impl.GiftServiceImpl;
import com.app.sweetgift.service.impl.SweetServiceImpl;
import com.app.sweetgift.ui.UserPreferences;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Контролер головного вікна.
 */
public class MainWindowController extends BaseController {

    @FXML private TabPane mainTabPane;
    @FXML private Tab     sweetTab;
    @FXML private Tab     giftTab;
    @FXML private Tab     toolsTab;

    // Дочірні контролери — ін'єктуються через fx:id у FXML (sweetView, giftView, toolsView)
    @FXML private SweetViewController  sweetViewController;
    @FXML private GiftViewController   giftViewController;
    @FXML private ToolsViewController  toolsViewController;

    @Override
    public void initialize() {
        logger.info("Ініціалізація MainWindowController");
        try {
            setupTabs();
            // Відкладаємо застосування налаштувань до прикріплення сцени
            Platform.runLater(this::applyAllPreferences);
            logger.info("MainWindowController успішно ініціалізовано");
        } catch (Exception e) {
            handleError(e, "Помилка ініціалізації головного вікна");
        }
    }

    private void setupTabs() {
        mainTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        mainTabPane.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldTab, newTab) -> {
                    if (newTab == giftTab  && giftViewController  != null) giftViewController.refreshView();
                    if (newTab == toolsTab && toolsViewController != null) toolsViewController.refreshView();
                });
    }

    // ── Preferences ───────────────────────────────────────────────────────────

    private void applyAllPreferences() {
        UserPreferences prefs = UserPreferences.getInstance();
        applyTheme(prefs.getTheme());
        if (sweetViewController != null) sweetViewController.applyDescriptionPreference();
    }

    private void applyTheme(String theme) {
        Scene scene = scene();
        if (scene == null) return;
        String appCss  = getClass().getResource("/styles/app.css").toExternalForm();
        String darkCss = getClass().getResource("/styles/dark-theme.css").toExternalForm();
        scene.getStylesheets().setAll(appCss);
        if (UserPreferences.DARK_THEME.equals(theme)) {
            scene.getStylesheets().add(darkCss);
        }
    }

    private Scene scene() {
        return mainTabPane != null ? mainTabPane.getScene() : null;
    }

    // ── Menu handlers ─────────────────────────────────────────────────────────

    @FXML
    private void handleExit() {
        logger.info("Завершення роботи програми");
        if (showConfirmDialog("Вихід", "Ви впевнені, що хочете вийти з програми?")) {
            doExit();
        }
    }

    protected void doExit() {
        Platform.exit();
    }

    @FXML
    private void handlePreferences() {
        UserPreferences prefs = UserPreferences.getInstance();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Налаштування");
        dialog.setHeaderText("Параметри програми Sweet Gift");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        // ── База даних ──
        Label dbHeader = new Label("База даних");
        dbHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13;");
        grid.add(dbHeader, 0, 0, 2, 1);

        TextField dbUrlField  = new TextField("jdbc:postgresql://localhost:5432/sweet_gift_db");
        TextField dbUserField = new TextField("postgres");
        PasswordField dbPassField = new PasswordField();
        dbPassField.setText("postgres");
        dbUrlField.setPrefWidth(280);
        dbUserField.setPrefWidth(280);
        dbPassField.setPrefWidth(280);

        grid.add(new Label("URL бази даних:"), 0, 1); grid.add(dbUrlField,  1, 1);
        grid.add(new Label("Користувач:"),     0, 2); grid.add(dbUserField, 1, 2);
        grid.add(new Label("Пароль:"),         0, 3); grid.add(dbPassField, 1, 3);

        // ── Відображення ──
        grid.add(new Separator(), 0, 4, 2, 1);
        Label uiHeader = new Label("Відображення");
        uiHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13;");
        grid.add(uiHeader, 0, 5, 2, 1);

        ComboBox<String> themeCombo = new ComboBox<>();
        themeCombo.getItems().addAll(UserPreferences.LIGHT_THEME, UserPreferences.DARK_THEME);
        themeCombo.setValue(prefs.getTheme());
        themeCombo.setPrefWidth(280);

        CheckBox showDescCheck = new CheckBox("Показувати опис у таблиці цукерок");
        showDescCheck.setSelected(prefs.isShowDescription());

        grid.add(new Label("Тема:"), 0, 6); grid.add(themeCombo, 1, 6);
        grid.add(showDescCheck, 0, 7, 2, 1);

        // ── Подарунки ──
        grid.add(new Separator(), 0, 8, 2, 1);
        Label giftHeader = new Label("Подарунки");
        giftHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13;");
        grid.add(giftHeader, 0, 9, 2, 1);

        TextField maxWeightField = new TextField(prefs.getDefaultMaxWeight());
        maxWeightField.setPrefWidth(280);
        grid.add(new Label("Макс. вага за замовч. (г):"), 0, 10);
        grid.add(maxWeightField, 1, 10);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(result -> {
            if (result != ButtonType.OK) return;

            prefs.setTheme(themeCombo.getValue());
            prefs.setShowDescription(showDescCheck.isSelected());
            prefs.setDefaultMaxWeight(maxWeightField.getText().trim());
            prefs.save();

            applyTheme(prefs.getTheme());
            if (sweetViewController != null) sweetViewController.applyDescriptionPreference();

            logger.info("Налаштування збережено та застосовано: тема={}", prefs.getTheme());
            showInfoDialog("Налаштування",
                    "Налаштування збережено та застосовано.\nЗміни підключення до БД набудуть чинності після перезапуску.");
        });
    }

    @FXML
    private void handleAbout() {
        showInfoDialog("Про програму",
                "Sweet Gift Application v1.0.0\n" +
                "Система управління цукерками та подарунками.\n\n" +
                "© 2026 Sweet Gift Team");
    }

    // ── Export ────────────────────────────────────────────────────────────────

    @FXML
    private void handleExportJSON() {
        File file = chooseFile(false, "JSON файл", "*.json", "export.json");
        if (file == null) return;
        try {
            SweetService ss = new SweetServiceImpl();
            GiftService  gs = new GiftServiceImpl();
            new DataExportService(ss, gs).exportToJson(file);
            List<Sweet> sweets = ss.getAllSweets();
            List<Gift>  gifts  = gs.getAllGifts();
            showInfoDialog("Експорт", "Експортовано " + sweets.size() + " цукерок та " + gifts.size() + " подарунків у JSON.");
        } catch (IOException e) {
            logger.error("Помилка експорту JSON", e);
            showErrorDialog("Помилка експорту", e.getMessage());
        }
    }

    @FXML
    private void handleExportCSV() {
        File file = chooseFile(false, "CSV файл", "*.csv", "sweets.csv");
        if (file == null) return;
        try {
            SweetService ss = new SweetServiceImpl();
            GiftService  gs = new GiftServiceImpl();
            new DataExportService(ss, gs).exportSweetsToCSV(file);
            showInfoDialog("Експорт", "Цукерки успішно експортовано у CSV.");
        } catch (IOException e) {
            logger.error("Помилка експорту CSV", e);
            showErrorDialog("Помилка експорту", e.getMessage());
        }
    }

    @FXML
    private void handleExportExcel() {
        File file = chooseFile(false, "Excel файл", "*.xlsx", "sweet-gift-data.xlsx");
        if (file == null) return;
        try {
            SweetService ss = new SweetServiceImpl();
            GiftService  gs = new GiftServiceImpl();
            new DataExportService(ss, gs).exportToExcel(file);
            showInfoDialog("Експорт", "Дані успішно експортовано у Excel (2 аркуші: Цукерки та Подарунки).");
        } catch (IOException e) {
            logger.error("Помилка експорту Excel", e);
            showErrorDialog("Помилка експорту", e.getMessage());
        }
    }

    // ── Import ────────────────────────────────────────────────────────────────

    @FXML
    private void handleImportJSON() {
        File file = chooseFile(true, "JSON файл", "*.json", null);
        if (file == null) return;
        try {
            saveImported(new DataImportService().importSweetsFromJson(file));
        } catch (IOException e) {
            logger.error("Помилка імпорту JSON", e);
            showErrorDialog("Помилка імпорту", e.getMessage());
        }
    }

    @FXML
    private void handleImportCSV() {
        File file = chooseFile(true, "CSV файл", "*.csv", null);
        if (file == null) return;
        try {
            saveImported(new DataImportService().importSweetsFromCSV(file));
        } catch (IOException e) {
            logger.error("Помилка імпорту CSV", e);
            showErrorDialog("Помилка імпорту", e.getMessage());
        }
    }

    @FXML
    private void handleImportExcel() {
        File file = chooseFile(true, "Excel файл", "*.xlsx", null);
        if (file == null) return;
        try {
            saveImported(new DataImportService().importSweetsFromExcel(file));
        } catch (IOException e) {
            logger.error("Помилка імпорту Excel", e);
            showErrorDialog("Помилка імпорту", e.getMessage());
        }
    }

    private void saveImported(List<Sweet> sweets) {
        if (sweets.isEmpty()) {
            showInfoDialog("Імпорт", "Файл не містить даних для імпорту.");
            return;
        }
        if (!showConfirmDialog("Підтвердження імпорту",
                "Буде додано " + sweets.size() + " цукерок. Продовжити?")) return;

        SweetService ss = new SweetServiceImpl();
        int saved = 0;
        for (Sweet s : sweets) {
            if (ss.createSweet(s) != null) saved++;
        }
        showInfoDialog("Імпорт", "Імпортовано " + saved + " з " + sweets.size() + " цукерок.");
        if (sweetViewController  != null) sweetViewController.refreshView();
        if (toolsViewController  != null) toolsViewController.refreshView();
    }

    protected File chooseFile(boolean open, String desc, String ext, String initName) {
        FileChooser fc = new FileChooser();
        fc.setTitle(open ? "Обрати файл для імпорту" : "Зберегти файл");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter(desc, ext));
        if (initName != null) fc.setInitialFileName(initName);
        return open
                ? fc.showOpenDialog(mainTabPane.getScene().getWindow())
                : fc.showSaveDialog(mainTabPane.getScene().getWindow());
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    @Override
    public void refreshView() {
        logger.debug("Оновлення головного вікна");
        if (sweetViewController  != null) sweetViewController.refreshView();
        if (giftViewController   != null) giftViewController.refreshView();
        if (toolsViewController  != null) toolsViewController.refreshView();
    }
}
