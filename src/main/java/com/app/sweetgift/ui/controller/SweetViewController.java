package com.app.sweetgift.ui.controller;

import com.app.sweetgift.dto.SweetDTO;
import com.app.sweetgift.model.*;
import com.app.sweetgift.service.SweetService;
import com.app.sweetgift.service.impl.SweetServiceImpl;
import com.app.sweetgift.ui.UserPreferences;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Контролер вкладки цукерок.
 * Керує вкладкою управління солодощами: відображення, пошук, CRUD.
 */
public class SweetViewController extends BaseController {

    // ─── FXML поля ───────────────────────────────────────────────────────────

    @FXML private TableView<SweetDTO>              sweetTableView;
    @FXML private TableColumn<SweetDTO, String>    nameColumn;
    @FXML private TableColumn<SweetDTO, String>    manufacturerColumn;
    @FXML private TableColumn<SweetDTO, String>    typeColumn;
    @FXML private TableColumn<SweetDTO, Double>    weightColumn;
    @FXML private TableColumn<SweetDTO, Double>    sugarColumn;
    @FXML private TableColumn<SweetDTO, Double>    caloriesColumn;
    @FXML private TableColumn<SweetDTO, Double>    priceColumn;
    @FXML private TableColumn<SweetDTO, String>   descriptionColumn;
    @FXML private TextField                        searchField;
    @FXML private ComboBox<String>                 typeFilterComboBox;
    @FXML private ComboBox<String>                 sortComboBox;
    @FXML private Label                            countLabel;
    @FXML private Label                            statusLabel;

    // ─── Залежності ──────────────────────────────────────────────────────────

    private SweetService sweetService;
    private final ObservableList<SweetDTO> sweetData = FXCollections.observableArrayList();

    // ─── Ініціалізація ───────────────────────────────────────────────────────

    @Override
    public void initialize() {
        logger.info("Ініціалізація SweetViewController");
        try {
            if (sweetService == null) sweetService = new SweetServiceImpl();
            setupTableView();
            loadData();
            logger.info("SweetViewController успішно ініціалізовано");
        } catch (Exception e) {
            handleError(e, "Помилка ініціалізації вкладки цукерок");
        }
    }

    private void setupTableView() {
        logger.debug("Налаштування таблиці цукерок");

        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        manufacturerColumn.setCellValueFactory(new PropertyValueFactory<>("manufacturer"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("candyType"));
        weightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        sugarColumn.setCellValueFactory(new PropertyValueFactory<>("sugarContent"));
        caloriesColumn.setCellValueFactory(new PropertyValueFactory<>("calories"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        if (descriptionColumn != null)
            descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        sweetTableView.setItems(sweetData);
        sweetTableView.setPlaceholder(new Label("Цукерок не знайдено"));

        // Подвійний клік → редагування
        sweetTableView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) handleEditSweet();
        });

        if (typeFilterComboBox != null) {
            typeFilterComboBox.setItems(FXCollections.observableArrayList(
                    "Всі типи", "Шоколадна", "Льодяник", "Желейна", "Нуга", "Мармелад"));
            typeFilterComboBox.setValue("Всі типи");
        }

        if (sortComboBox != null) {
            sortComboBox.setItems(FXCollections.observableArrayList(
                    "Без сортування", "За назвою", "За вагою", "За вмістом цукру", "За калорійністю"));
        }

        applyDescriptionPreference();
    }

    private void loadData() {
        logger.debug("Завантаження даних цукерок");
        sweetData.clear();

        List<Sweet> sweets = sweetService.getAllSweets();
        sweets.stream()
              .map(SweetDTO::new)
              .forEach(sweetData::add);

        updateStatus(sweets.size());
    }

    private void updateStatus(int count) {
        if (countLabel != null) {
            countLabel.setText("Всього: " + count);
        }
        if (statusLabel != null) {
            statusLabel.setText("Готово");
        }
    }

    /** Синхронізувати видимість колонки «Опис» з налаштуванням користувача. */
    public void applyDescriptionPreference() {
        if (descriptionColumn != null)
            descriptionColumn.setVisible(UserPreferences.getInstance().isShowDescription());
    }

    // ─── Обробники кнопок ────────────────────────────────────────────────────

    @FXML
    private void handleAddSweet() {
        logger.info("Натиснуто: Додати цукерку");
        showSweetDialog(null).ifPresent(sweet -> {
            Sweet created = sweetService.createSweet(sweet);
            if (created != null) {
                applyFilters();
                if (statusLabel != null) statusLabel.setText("Цукерку «" + created.getName() + "» додано.");
            } else {
                showErrorDialog("Помилка", "Не вдалося зберегти цукерку.");
            }
        });
    }

    @FXML
    private void handleEditSweet() {
        SweetDTO selected = sweetTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfoDialog("Редагування", "Оберіть цукерку для редагування.");
            return;
        }
        Sweet existing = sweetService.getSweetById(selected.getId()).orElse(null);
        if (existing == null) {
            showErrorDialog("Помилка", "Цукерку не знайдено в базі даних.");
            return;
        }
        logger.info("Редагування цукерки: {}", selected.getName());
        showSweetDialog(existing).ifPresent(updated -> {
            updated.setId(existing.getId());
            Sweet saved = sweetService.updateSweet(updated);
            if (saved != null) {
                applyFilters();
                if (statusLabel != null) statusLabel.setText("Цукерку «" + saved.getName() + "» оновлено.");
            } else {
                showErrorDialog("Помилка", "Не вдалося оновити цукерку.");
            }
        });
    }

    @FXML
    private void handleDeleteSweet() {
        SweetDTO selected = sweetTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfoDialog("Видалення", "Оберіть цукерку для видалення.");
            return;
        }
        if (!showConfirmDialog("Підтвердження видалення",
                "Ви дійсно хочете видалити цукерку «" + selected.getName() + "»?")) {
            return;
        }
        logger.info("Видалення цукерки з ID: {}", selected.getId());
        boolean deleted = sweetService.deleteSweet(selected.getId());
        if (deleted) {
            applyFilters();
            if (statusLabel != null) statusLabel.setText("Цукерку «" + selected.getName() + "» видалено.");
        } else {
            showErrorDialog("Помилка", "Не вдалося видалити цукерку «" + selected.getName() + "».");
        }
    }

    @FXML
    private void handleSearch() {
        applyFilters();
    }

    @FXML
    private void handleFilter() {
        applyFilters();
    }

    @FXML
    private void handleSort() {
        applyFilters();
    }

    private void applyFilters() {
        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase();
        String typeFilter = typeFilterComboBox == null || typeFilterComboBox.getValue() == null
                ? "Всі типи" : typeFilterComboBox.getValue();
        String sortChoice = sortComboBox == null ? null : sortComboBox.getValue();

        logger.debug("Фільтр: тип={}, пошук='{}', сорт={}", typeFilter, query, sortChoice);

        List<Sweet> sweets = sweetService.getAllSweets();

        if (!"Всі типи".equals(typeFilter)) {
            String typeCode = switch (typeFilter) {
                case "Шоколадна" -> "CHOCOLATE";
                case "Льодяник"  -> "HARD_CANDY";
                case "Желейна"   -> "JELLY_CANDY";
                case "Нуга"      -> "NOUGAT_CANDY";
                case "Мармелад"  -> "MARMALADE_CANDY";
                default          -> typeFilter;
            };
            sweets = sweets.stream()
                           .filter(s -> typeCode.equals(s.getCandyType()))
                           .toList();
        }

        if (!query.isEmpty()) {
            sweets = sweets.stream()
                           .filter(s -> s.getName().toLowerCase().contains(query)
                                     || s.getManufacturer().toLowerCase().contains(query))
                           .toList();
        }

        if (sortChoice != null) {
            Comparator<Sweet> cmp = switch (sortChoice) {
                case "За назвою"        -> Comparator.comparing(Sweet::getName, String.CASE_INSENSITIVE_ORDER);
                case "За вагою"         -> Comparator.comparingDouble(Sweet::getWeight);
                case "За вмістом цукру" -> Comparator.comparingDouble(Sweet::getSugarContent);
                case "За калорійністю"  -> Comparator.comparingDouble(Sweet::getCalories);
                default                 -> null;
            };
            if (cmp != null) sweets = sweets.stream().sorted(cmp).toList();
        }

        sweetData.setAll(sweets.stream().map(SweetDTO::new).toList());
        updateStatus(sweetData.size());
    }

    // ─── Діалог створення/редагування цукерки ────────────────────────────────

    /**
     * Показати діалог для створення або редагування цукерки.
     *
     * @param existing null — режим створення, не null — режим редагування
     * @return Optional зі створеним/зміненим об'єктом Sweet
     */
    protected Optional<Sweet> showSweetDialog(Sweet existing) {
        boolean isEdit = existing != null;

        Dialog<Sweet> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Редагування цукерки" : "Нова цукерка");
        dialog.setHeaderText(isEdit ? "Змініть поля цукерки:" : "Заповніть поля нової цукерки:");

        ButtonType saveBtn = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        // ─── Загальні поля ───
        TextField nameField         = new TextField();
        TextField manufacturerField = new TextField();
        TextField weightField       = new TextField();
        TextField sugarField        = new TextField();
        TextField caloriesField     = new TextField();
        TextField descriptionField  = new TextField();
        ComboBox<String> typeCombo  = new ComboBox<>(FXCollections.observableArrayList(
                "Шоколадна", "Льодяник", "Желейна", "Нуга", "Мармелад"));

        // ─── Тип-специфічні поля ─── (показуються нижче загальних)
        // Шоколад
        TextField cocoaPctField     = new TextField();
        ComboBox<String> chocoTypeCombo = new ComboBox<>(FXCollections.observableArrayList(
                "Чорний", "Молочний", "Білий"));
        TextField fillingField      = new TextField();
        // Льодяник
        TextField flavorField       = new TextField();
        TextField hardnessField     = new TextField();
        TextField shapeField        = new TextField();
        // Желе
        TextField gelatinPctField   = new TextField();
        TextField jellTypeField     = new TextField();
        CheckBox sugarCoatingCheck  = new CheckBox("Є цукрова посипка");
        TextField fruitTypeField    = new TextField();
        // Нуга
        TextField milkPctField      = new TextField();
        TextField nutPctField       = new TextField();
        TextField nutTypeField      = new TextField();
        TextField coatingField      = new TextField();
        // Мармелад
        TextField fruitBaseField    = new TextField();
        TextField pectinPctField    = new TextField();
        CheckBox isGelifiedCheck    = new CheckBox("Желований");
        TextField marmCoatingField  = new TextField();

        // Підсказки
        nameField.setPromptText("Назва");
        manufacturerField.setPromptText("Виробник");
        weightField.setPromptText("г");
        sugarField.setPromptText("0–100");
        caloriesField.setPromptText("ккал");
        descriptionField.setPromptText("Необов'язково");
        cocoaPctField.setPromptText("0–100");
        chocoTypeCombo.setPromptText("Тип шоколаду");
        fillingField.setPromptText("Начинка (необов'язково)");
        flavorField.setPromptText("Смак");
        hardnessField.setPromptText("1–10");
        shapeField.setPromptText("Форма (необов'язково)");
        gelatinPctField.setPromptText("0–100");
        jellTypeField.setPromptText("Тип желе");
        fruitTypeField.setPromptText("Фрукт (необов'язково)");
        milkPctField.setPromptText("0–100");
        nutPctField.setPromptText("0–100");
        nutTypeField.setPromptText("Вид горіху");
        coatingField.setPromptText("Покриття (необов'язково)");
        fruitBaseField.setPromptText("Фруктова база");
        pectinPctField.setPromptText("0–100");
        marmCoatingField.setPromptText("Покриття (необов'язково)");

        // ─── GridPane з загальними полями ───
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12));

        grid.add(new Label("Тип:"),         0, 0); grid.add(typeCombo,         1, 0);
        grid.add(new Label("Назва:"),       0, 1); grid.add(nameField,         1, 1);
        grid.add(new Label("Виробник:"),    0, 2); grid.add(manufacturerField, 1, 2);
        grid.add(new Label("Вага (г):"),    0, 3); grid.add(weightField,       1, 3);
        grid.add(new Label("Цукор (%):"),   0, 4); grid.add(sugarField,        1, 4);
        grid.add(new Label("Ккал:"),        0, 5); grid.add(caloriesField,     1, 5);
        grid.add(new Label("Опис:"),        0, 6); grid.add(descriptionField,  1, 6);

        // Рядки для тип-специфічних полів (7+)
        Label specificLabel = new Label("— специфічні поля —");
        specificLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #555;");
        grid.add(specificLabel, 0, 7, 2, 1);

        // Поточний блок специфічних полів (змінюється при виборі типу)
        final int SPECIFIC_START = 8;

        // Заповнити поля якщо редагування
        if (isEdit) {
            nameField.setText(existing.getName());
            manufacturerField.setText(existing.getManufacturer());
            weightField.setText(String.valueOf(existing.getWeight()));
            sugarField.setText(String.valueOf(existing.getSugarContent()));
            caloriesField.setText(String.valueOf(existing.getCalories()));
            if (existing.getDescription() != null) descriptionField.setText(existing.getDescription());
            String type = switch (existing.getCandyType()) {
                case "CHOCOLATE"       -> "Шоколадна";
                case "HARD_CANDY"      -> "Льодяник";
                case "JELLY_CANDY"     -> "Желейна";
                case "NOUGAT_CANDY"    -> "Нуга";
                case "MARMALADE_CANDY" -> "Мармелад";
                default                -> existing.getCandyType();
            };
            typeCombo.setValue(type);

            if (existing instanceof ChocolateCandy c) {
                cocoaPctField.setText(String.valueOf(c.getCocoaPercentage()));
                String chocoUkr = switch (c.getChocolateType() != null ? c.getChocolateType() : "DARK") {
                    case "MILK"  -> "Молочний";
                    case "WHITE" -> "Білий";
                    default      -> "Чорний";
                };
                chocoTypeCombo.setValue(chocoUkr);
                if (c.getFillingType() != null) fillingField.setText(c.getFillingType());
            } else if (existing instanceof HardCandy h) {
                flavorField.setText(h.getFlavor());
                hardnessField.setText(String.valueOf(h.getHardnessLevel()));
                if (h.getShape() != null) shapeField.setText(h.getShape());
            } else if (existing instanceof JellyCandy j) {
                gelatinPctField.setText(String.valueOf(j.getGelatinPercentage()));
                jellTypeField.setText(j.getJellType());
                sugarCoatingCheck.setSelected(Boolean.TRUE.equals(j.getHasSugarCoating()));
                if (j.getFruitType() != null) fruitTypeField.setText(j.getFruitType());
            } else if (existing instanceof NougatCandy n) {
                milkPctField.setText(String.valueOf(n.getMilkPercentage()));
                nutPctField.setText(String.valueOf(n.getNutPercentage()));
                nutTypeField.setText(n.getNutType());
                if (n.getCoating() != null) coatingField.setText(n.getCoating());
            } else if (existing instanceof MarmaladeCandy m) {
                fruitBaseField.setText(m.getFruitBase());
                pectinPctField.setText(String.valueOf(m.getPectinPercentage()));
                isGelifiedCheck.setSelected(Boolean.TRUE.equals(m.getIsGelified()));
                if (m.getCoating() != null) marmCoatingField.setText(m.getCoating());
            }
        } else {
            typeCombo.setValue("Шоколадна");
        }

        // Оновити специфічні поля при зміні типу
        typeCombo.setOnAction(e -> refreshSpecificFields(grid, SPECIFIC_START, typeCombo.getValue(),
                cocoaPctField, chocoTypeCombo, fillingField,
                flavorField, hardnessField, shapeField,
                gelatinPctField, jellTypeField, sugarCoatingCheck, fruitTypeField,
                milkPctField, nutPctField, nutTypeField, coatingField,
                fruitBaseField, pectinPctField, isGelifiedCheck, marmCoatingField));

        // Показати поточні специфічні поля
        refreshSpecificFields(grid, SPECIFIC_START, typeCombo.getValue(),
                cocoaPctField, chocoTypeCombo, fillingField,
                flavorField, hardnessField, shapeField,
                gelatinPctField, jellTypeField, sugarCoatingCheck, fruitTypeField,
                milkPctField, nutPctField, nutTypeField, coatingField,
                fruitBaseField, pectinPctField, isGelifiedCheck, marmCoatingField);

        // Валідація — кнопка "Зберегти" активна тільки якщо заповнені обов'язкові поля
        Node saveButton = dialog.getDialogPane().lookupButton(saveBtn);
        saveButton.setDisable(nameField.getText().isBlank());
        nameField.textProperty().addListener((obs, o, n) ->
                saveButton.setDisable(n.isBlank()));

        dialog.getDialogPane().setContent(grid);

        // Конвертер результату
        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) return null;
            try {
                String name         = nameField.getText().trim();
                String manufacturer = manufacturerField.getText().trim();
                double weight       = Double.parseDouble(weightField.getText().trim());
                double sugar        = Double.parseDouble(sugarField.getText().trim());
                double cal          = Double.parseDouble(caloriesField.getText().trim());
                String desc         = descriptionField.getText().trim();
                String type         = typeCombo.getValue();

                if (sugar < 0 || sugar > 100) {
                    showErrorDialog("Помилка вводу", "Вміст цукру має бути від 0 до 100%.");
                    return null;
                }

                String pctError = validateTypePercentages(type, cocoaPctField, gelatinPctField,
                        milkPctField, nutPctField, pectinPctField);
                if (pctError != null) {
                    showErrorDialog("Помилка вводу", pctError);
                    return null;
                }

                return buildSweet(type, name, manufacturer, weight, sugar, cal,
                        desc.isEmpty() ? null : desc,
                        cocoaPctField, chocoTypeCombo, fillingField,
                        flavorField, hardnessField, shapeField,
                        gelatinPctField, jellTypeField, sugarCoatingCheck, fruitTypeField,
                        milkPctField, nutPctField, nutTypeField, coatingField,
                        fruitBaseField, pectinPctField, isGelifiedCheck, marmCoatingField);
            } catch (NumberFormatException ex) {
                showErrorDialog("Помилка вводу", "Перевірте числові поля (вага, цукор, ккал).");
                return null;
            }
        });

        return dialog.showAndWait();
    }

    /** Очистити специфічні рядки і додати відповідні поля для обраного типу. */
    private void refreshSpecificFields(GridPane grid, int startRow, String type,
            TextField cocoaPct, ComboBox<String> chocoType, TextField filling,
            TextField flavor, TextField hardness, TextField shape,
            TextField gelatinPct, TextField jellType, CheckBox sugarCoating, TextField fruitType,
            TextField milkPct, TextField nutPct, TextField nutType, TextField coating,
            TextField fruitBase, TextField pectinPct, CheckBox isGelified, TextField marmCoating) {

        // Видалити попередні специфічні поля
        grid.getChildren().removeIf(n -> GridPane.getRowIndex(n) != null && GridPane.getRowIndex(n) >= startRow);

        if (type == null) return;
        int row = startRow;
        switch (type) {
            case "Шоколадна" -> {
                grid.add(new Label("Какао (%):"),     0, row); grid.add(cocoaPct,  1, row++);
                grid.add(new Label("Тип шоколаду:"),  0, row); grid.add(chocoType, 1, row++);
                grid.add(new Label("Начинка:"),       0, row); grid.add(filling,   1, row++);
            }
            case "Льодяник" -> {
                grid.add(new Label("Смак:"),          0, row); grid.add(flavor,    1, row++);
                grid.add(new Label("Твердість (1-10):"), 0, row); grid.add(hardness, 1, row++);
                grid.add(new Label("Форма:"),         0, row); grid.add(shape,     1, row++);
            }
            case "Желейна" -> {
                grid.add(new Label("Желатин (%):"),   0, row); grid.add(gelatinPct,    1, row++);
                grid.add(new Label("Тип желе:"),      0, row); grid.add(jellType,      1, row++);
                grid.add(new Label("Фрукт:"),         0, row); grid.add(fruitType,     1, row++);
                grid.add(sugarCoating, 0, row++, 2, 1);
            }
            case "Нуга" -> {
                grid.add(new Label("Молоко (%):"),    0, row); grid.add(milkPct,   1, row++);
                grid.add(new Label("Горіхи (%):"),    0, row); grid.add(nutPct,    1, row++);
                grid.add(new Label("Вид горіху:"),    0, row); grid.add(nutType,   1, row++);
                grid.add(new Label("Покриття:"),      0, row); grid.add(coating,   1, row++);
            }
            case "Мармелад" -> {
                grid.add(new Label("Фруктова база:"), 0, row); grid.add(fruitBase,    1, row++);
                grid.add(new Label("Пектин (%):"),    0, row); grid.add(pectinPct,    1, row++);
                grid.add(new Label("Покриття:"),      0, row); grid.add(marmCoating,  1, row++);
                grid.add(isGelified, 0, row++, 2, 1);
            }
        }
        // Resize тільки якщо grid вже прикріплений до сцени (під час зміни типу, не при першому рендері)
        if (grid.getScene() != null) {
            grid.getScene().getWindow().sizeToScene();
        }
    }

    /** Перевірити, що відсотки специфічних полів лежать у межах 0–100. */
    private String validateTypePercentages(String type,
            TextField cocoaPct, TextField gelatinPct,
            TextField milkPct, TextField nutPct, TextField pectinPct) {
        try {
            return switch (type) {
                case "Шоколадна" -> {
                    double v = Double.parseDouble(cocoaPct.getText().trim());
                    yield (v < 0 || v > 100) ? "Відсоток какао має бути від 0 до 100." : null;
                }
                case "Желейна" -> {
                    double v = Double.parseDouble(gelatinPct.getText().trim());
                    yield (v < 0 || v > 100) ? "Відсоток желатину має бути від 0 до 100." : null;
                }
                case "Нуга" -> {
                    double v1 = Double.parseDouble(milkPct.getText().trim());
                    if (v1 < 0 || v1 > 100) yield "Відсоток молока має бути від 0 до 100.";
                    double v2 = Double.parseDouble(nutPct.getText().trim());
                    yield (v2 < 0 || v2 > 100) ? "Відсоток горіхів має бути від 0 до 100." : null;
                }
                case "Мармелад" -> {
                    double v = Double.parseDouble(pectinPct.getText().trim());
                    yield (v < 0 || v > 100) ? "Відсоток пектину має бути від 0 до 100." : null;
                }
                default -> null;
            };
        } catch (NumberFormatException e) {
            return "Перевірте числові поля відсотків.";
        }
    }

    /** Побудувати об'єкт Sweet потрібного підтипу з полів форми. */
    private Sweet buildSweet(String type, String name, String manufacturer,
            double weight, double sugar, double cal, String desc,
            TextField cocoaPct, ComboBox<String> chocoType, TextField filling,
            TextField flavor, TextField hardness, TextField shape,
            TextField gelatinPct, TextField jellType, CheckBox sugarCoating, TextField fruitType,
            TextField milkPct, TextField nutPct, TextField nutType, TextField coating,
            TextField fruitBase, TextField pectinPct, CheckBox isGelified, TextField marmCoating) {

        // Перетворити українську назву типу шоколаду назад у код для збереження в БД
        String chocoTypeCode = switch (chocoType.getValue() != null ? chocoType.getValue() : "Чорний") {
            case "Молочний" -> "MILK";
            case "Білий"    -> "WHITE";
            default         -> "DARK";
        };
        Sweet sweet = switch (type) {
            case "Шоколадна" -> new ChocolateCandy(name, manufacturer, weight, sugar, cal,
                    Double.parseDouble(cocoaPct.getText().trim()),
                    chocoTypeCode,
                    filling.getText().isBlank() ? null : filling.getText().trim());
            case "Льодяник" -> new HardCandy(name, manufacturer, weight, sugar, cal,
                    flavor.getText().trim(),
                    Integer.parseInt(hardness.getText().trim()),
                    shape.getText().isBlank() ? null : shape.getText().trim());
            case "Желейна" -> new JellyCandy(name, manufacturer, weight, sugar, cal,
                    Double.parseDouble(gelatinPct.getText().trim()),
                    jellType.getText().trim(),
                    sugarCoating.isSelected(),
                    fruitType.getText().isBlank() ? null : fruitType.getText().trim());
            case "Нуга" -> new NougatCandy(name, manufacturer, weight, sugar, cal,
                    Double.parseDouble(milkPct.getText().trim()),
                    Double.parseDouble(nutPct.getText().trim()),
                    nutType.getText().trim(),
                    coating.getText().isBlank() ? null : coating.getText().trim());
            case "Мармелад" -> new MarmaladeCandy(name, manufacturer, weight, sugar, cal,
                    fruitBase.getText().trim(),
                    Double.parseDouble(pectinPct.getText().trim()),
                    isGelified.isSelected(),
                    marmCoating.getText().isBlank() ? null : marmCoating.getText().trim());
            default -> throw new IllegalArgumentException("Невідомий тип: " + type);
        };
        sweet.setDescription(desc);
        return sweet;
    }

    // ─── Оновлення ───────────────────────────────────────────────────────────

    @Override
    public void refreshView() {
        logger.debug("Оновлення вкладки цукерок");
        applyFilters();
    }
}
