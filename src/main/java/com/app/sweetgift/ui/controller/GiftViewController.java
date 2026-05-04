package com.app.sweetgift.ui.controller;

import com.app.sweetgift.dto.GiftDTO;
import com.app.sweetgift.dto.SweetDTO;
import com.app.sweetgift.model.Gift;
import com.app.sweetgift.model.Sweet;
import com.app.sweetgift.service.GiftService;
import com.app.sweetgift.service.SweetService;
import com.app.sweetgift.service.impl.GiftServiceImpl;
import com.app.sweetgift.service.impl.SweetServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.util.List;
import java.util.Optional;

/**
 * Контролер вкладки подарунків.
 * Керує вкладкою управління подарунками: відображення, вміст, CRUD.
 */
public class GiftViewController extends BaseController {

    // ─── FXML поля — таблиця подарунків ──────────────────────────────────────

    @FXML private TableView<GiftDTO>              giftTableView;
    @FXML private TableColumn<GiftDTO, String>    giftNameColumn;
    @FXML private TableColumn<GiftDTO, Integer>   sweetCountColumn;
    @FXML private TableColumn<GiftDTO, Double>    giftWeightColumn;
    @FXML private TableColumn<GiftDTO, Double>    maxWeightColumn;
    @FXML private TableColumn<GiftDTO, String>    statusColumn;

    // ─── FXML поля — таблиця вмісту подарунка ────────────────────────────────

    @FXML private TableView<SweetDTO>             giftSweetsTableView;
    @FXML private TableColumn<SweetDTO, String>   sweetNameColumn;
    @FXML private TableColumn<SweetDTO, String>   typeColumn;
    @FXML private TableColumn<SweetDTO, Double>   sweetWeightColumn;
    @FXML private TableColumn<SweetDTO, Double>   sugarColumn;
    @FXML private TableColumn<SweetDTO, Double>   caloriesColumn;

    // ─── FXML поля — елементи керування ──────────────────────────────────────

    @FXML private ComboBox<String>  sortComboBox;
    @FXML private TextField         searchField;
    @FXML private ProgressBar       capacityBar;
    @FXML private Label             capacityLabel;
    @FXML private Label             giftCountLabel;
    @FXML private Label             weightLabel;
    @FXML private Label             statusLabel;

    // ─── Залежності ──────────────────────────────────────────────────────────

    private GiftService  giftService;
    private SweetService sweetService;

    private final ObservableList<GiftDTO>  giftData   = FXCollections.observableArrayList();
    private final ObservableList<SweetDTO> sweetsData = FXCollections.observableArrayList();

    // ─── Ініціалізація ───────────────────────────────────────────────────────

    @Override
    public void initialize() {
        logger.info("Ініціалізація GiftViewController");
        try {
            if (giftService  == null) giftService  = new GiftServiceImpl();
            if (sweetService == null) sweetService = new SweetServiceImpl();
            setupTableViews();
            setupSortComboBox();
            loadData();
            logger.info("GiftViewController успішно ініціалізовано");
        } catch (Exception e) {
            handleError(e, "Помилка ініціалізації вкладки подарунків");
        }
    }

    private void setupTableViews() {
        logger.debug("Налаштування таблиць подарунків");

        // Таблиця подарунків
        giftNameColumn.setCellValueFactory(new PropertyValueFactory<>("giftName"));
        sweetCountColumn.setCellValueFactory(new PropertyValueFactory<>("sweetCount"));
        giftWeightColumn.setCellValueFactory(new PropertyValueFactory<>("currentWeight"));
        maxWeightColumn.setCellValueFactory(new PropertyValueFactory<>("maxWeight"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        giftTableView.setItems(giftData);
        giftTableView.setPlaceholder(new Label("Подарунків не знайдено"));

        // Подвійний клік → редагування подарунка
        giftTableView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) handleEditGift();
        });

        // Таблиця вмісту обраного подарунка
        sweetNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("candyType"));
        sweetWeightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        sugarColumn.setCellValueFactory(new PropertyValueFactory<>("sugarContent"));
        caloriesColumn.setCellValueFactory(new PropertyValueFactory<>("calories"));
        giftSweetsTableView.setItems(sweetsData);
        giftSweetsTableView.setPlaceholder(new Label("Цукерок у подарунку немає"));

        // Слухач вибору подарунка — показати вміст
        giftTableView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> onGiftSelected(newVal));
    }

    private void setupSortComboBox() {
        if (sortComboBox == null) return;
        sortComboBox.setItems(FXCollections.observableArrayList(
                "За назвою", "За вагою", "За вмістом цукру", "За калорійністю"
        ));
        sortComboBox.setValue("За назвою");
    }

    private void loadData() {
        logger.debug("Завантаження даних подарунків");
        giftData.clear();
        sweetsData.clear();

        List<Gift> gifts = giftService.getAllGifts();
        gifts.stream()
             .map(GiftDTO::new)
             .forEach(giftData::add);

        updateStatusBar(gifts.size(), 0.0);
    }

    private void onGiftSelected(GiftDTO selected) {
        sweetsData.clear();
        if (selected == null) {
            updateCapacityBar(0, 0);
            return;
        }

        logger.debug("Обрано подарунок: {}", selected.getGiftName());
        List<Sweet> sweets = giftService.getGiftSweets(selected.getId());
        sweets.stream()
              .map(SweetDTO::new)
              .forEach(sweetsData::add);

        double totalWeight = sweets.stream().mapToDouble(Sweet::getWeight).sum();
        updateStatusBar(giftData.size(), totalWeight);
        updateCapacityBar(totalWeight, selected.getMaxWeight());
    }

    private void updateCapacityBar(double current, double max) {
        double ratio = (max > 0) ? Math.min(current / max, 1.0) : 0.0;
        if (capacityBar != null) {
            capacityBar.setProgress(ratio);
            String color = ratio >= 1.0 ? "#ef4444" : ratio >= 0.8 ? "#f59e0b" : "#22c55e";
            capacityBar.setStyle("-fx-accent: " + color + ";");
        }
        if (capacityLabel != null) {
            int pct = (int) Math.round(ratio * 100);
            capacityLabel.setText(String.format("%.0f г / %.0f г  (%d%%)", current, max, pct));
        }
    }

    private void updateStatusBar(int giftCount, double weight) {
        if (giftCountLabel != null) {
            giftCountLabel.setText("Подарунків: " + giftCount);
        }
        if (weightLabel != null) {
            weightLabel.setText("Вага: " + String.format("%.1f", weight) + " г");
        }
        if (statusLabel != null) {
            statusLabel.setText("Готово");
        }
    }

    // ─── Обробники кнопок — подарунки ────────────────────────────────────────

    @FXML
    private void handleCreateGift() {
        logger.info("Натиснуто: Створити подарунок");
        showGiftDialog(null).ifPresent(gift -> {
            Gift created = giftService.createGift(gift);
            if (created != null) {
                loadData();
                if (statusLabel != null) statusLabel.setText("Подарунок «" + created.getGiftName() + "» створено.");
            } else {
                showErrorDialog("Помилка", "Не вдалося створити подарунок.");
            }
        });
    }

    @FXML
    private void handleEditGift() {
        GiftDTO selected = giftTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfoDialog("Редагування", "Оберіть подарунок для редагування.");
            return;
        }
        Gift existing = giftService.getGiftById(selected.getId()).orElse(null);
        if (existing == null) {
            showErrorDialog("Помилка", "Подарунок не знайдено в базі даних.");
            return;
        }
        logger.info("Редагування подарунка: {}", selected.getGiftName());
        showGiftDialog(existing).ifPresent(updated -> {
            updated.setId(existing.getId());
            Gift saved = giftService.updateGift(updated);
            if (saved != null) {
                loadData();
                if (statusLabel != null) statusLabel.setText("Подарунок «" + saved.getGiftName() + "» оновлено.");
            } else {
                showErrorDialog("Помилка", "Не вдалося оновити подарунок.");
            }
        });
    }

    @FXML
    private void handleDeleteGift() {
        GiftDTO selected = giftTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfoDialog("Видалення", "Оберіть подарунок для видалення.");
            return;
        }
        if (!showConfirmDialog("Підтвердження видалення",
                "Ви дійсно хочете видалити подарунок «" + selected.getGiftName() + "»?")) {
            return;
        }
        logger.info("Видалення подарунка з ID: {}", selected.getId());
        boolean deleted = giftService.deleteGift(selected.getId());
        if (deleted) {
            loadData();
            if (statusLabel != null) statusLabel.setText("Подарунок «" + selected.getGiftName() + "» видалено.");
        } else {
            showErrorDialog("Помилка", "Не вдалося видалити подарунок «" + selected.getGiftName() + "».");
        }
    }

    @FXML
    private void handleSearchGift() {
        String query = searchField == null ? "" : searchField.getText().trim();
        if (query.isEmpty()) {
            loadData();
            return;
        }
        logger.debug("Пошук подарунків за запитом: {}", query);
        giftData.clear();
        giftService.getAllGifts().stream()
                .filter(g -> g.getGiftName().toLowerCase().contains(query.toLowerCase()))
                .map(GiftDTO::new)
                .forEach(giftData::add);
        updateStatusBar(giftData.size(), 0.0);
    }

    // ─── Обробники кнопок — вміст подарунка ──────────────────────────────────

    @FXML
    private void handleAddSweetToGift() {
        GiftDTO selectedGift = giftTableView.getSelectionModel().getSelectedItem();
        if (selectedGift == null) {
            showInfoDialog("Додати цукерку", "Спочатку оберіть подарунок.");
            return;
        }
        logger.info("Додати цукерку до подарунка: {}", selectedGift.getGiftName());

        List<Sweet> allSweets = sweetService.getAllSweets();
        if (allSweets.isEmpty()) {
            showInfoDialog("Додати цукерку", "У базі немає жодної цукерки. Спочатку додайте цукерки на вкладці «Цукерки».");
            return;
        }

        // Список вже доданих (щоб не дублювати)
        List<Sweet> alreadyInGift = giftService.getGiftSweets(selectedGift.getId());
        List<Long> alreadyIds = alreadyInGift.stream().map(Sweet::getId).toList();

        ObservableList<SweetDTO> available = FXCollections.observableArrayList(
                allSweets.stream()
                         .filter(s -> !alreadyIds.contains(s.getId()))
                         .map(SweetDTO::new)
                         .toList());

        if (available.isEmpty()) {
            showInfoDialog("Додати цукерку", "Всі наявні цукерки вже у цьому подарунку.");
            return;
        }

        Dialog<SweetDTO> dialog = new Dialog<>();
        dialog.setTitle("Додати цукерку до «" + selectedGift.getGiftName() + "»");
        dialog.setHeaderText("Оберіть цукерку зі списку:");

        ButtonType addBtn = new ButtonType("Додати", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addBtn, ButtonType.CANCEL);

        ListView<SweetDTO> listView = new ListView<>(available);
        listView.setPrefSize(400, 250);
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(SweetDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null :
                        item.getName() + " (" + item.getCandyType() + ", " + item.getWeight() + " г)");
            }
        });

        Node addButton = dialog.getDialogPane().lookupButton(addBtn);
        addButton.setDisable(true);
        listView.getSelectionModel().selectedItemProperty().addListener(
                (obs, o, n) -> addButton.setDisable(n == null));

        dialog.getDialogPane().setContent(listView);
        dialog.setResultConverter(btn -> btn == addBtn ? listView.getSelectionModel().getSelectedItem() : null);

        dialog.showAndWait().ifPresent(chosen -> {
            boolean added = giftService.addSweetToGift(selectedGift.getId(), chosen.getId());
            if (added) {
                onGiftSelected(selectedGift);
                loadData();
                if (statusLabel != null)
                    statusLabel.setText("Цукерку «" + chosen.getName() + "» додано до подарунка.");
            } else {
                showErrorDialog("Помилка", "Не вдалося додати цукерку. Можливо, перевищено максимальну вагу.");
            }
        });
    }

    @FXML
    private void handleRemoveSweetFromGift() {
        GiftDTO  selectedGift  = giftTableView.getSelectionModel().getSelectedItem();
        SweetDTO selectedSweet = giftSweetsTableView.getSelectionModel().getSelectedItem();
        if (selectedGift == null || selectedSweet == null) {
            showInfoDialog("Видалити цукерку", "Оберіть подарунок та цукерку для видалення.");
            return;
        }
        if (!showConfirmDialog("Підтвердження",
                "Видалити «" + selectedSweet.getName() + "» з подарунка «" + selectedGift.getGiftName() + "»?")) {
            return;
        }
        logger.info("Видалення цукерки {} з подарунка {}", selectedSweet.getName(), selectedGift.getGiftName());
        boolean removed = giftService.removeSweetFromGift(selectedGift.getId(), selectedSweet.getId());
        if (removed) {
            onGiftSelected(selectedGift);
            loadData();
            if (statusLabel != null) statusLabel.setText("Цукерку «" + selectedSweet.getName() + "» видалено з подарунка.");
        } else {
            showErrorDialog("Помилка", "Не вдалося видалити цукерку з подарунка.");
        }
    }

    @FXML
    private void handleSortSweets() {
        if (sortComboBox == null) return;
        String chosen = sortComboBox.getValue();
        GiftDTO selectedGift = giftTableView.getSelectionModel().getSelectedItem();
        if (selectedGift == null || chosen == null) return;

        Gift.SortBy sortBy = switch (chosen) {
            case "За вагою"         -> Gift.SortBy.WEIGHT;
            case "За вмістом цукру" -> Gift.SortBy.SUGAR_CONTENT;
            case "За калорійністю"  -> Gift.SortBy.CALORIES;
            default                 -> Gift.SortBy.NAME;
        };

        logger.debug("Сортування цукерок подарунка {} за: {}", selectedGift.getGiftName(), sortBy);
        List<Sweet> sorted = giftService.sortGiftSweets(selectedGift.getId(), sortBy);
        sweetsData.setAll(sorted.stream().map(SweetDTO::new).toList());
    }

    // ─── Діалог створення/редагування подарунка ──────────────────────────────

    /**
     * Показати діалог для створення або редагування подарунка.
     *
     * @param existing null — режим створення, не null — режим редагування
     * @return Optional з об'єктом Gift
     */
    protected Optional<Gift> showGiftDialog(Gift existing) {
        boolean isEdit = existing != null;

        Dialog<Gift> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Редагування подарунка" : "Новий подарунок");
        dialog.setHeaderText(isEdit ? "Змініть поля подарунка:" : "Заповніть поля нового подарунка:");

        ButtonType saveBtn = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        TextField nameField      = new TextField();
        TextField maxWeightField = new TextField();
        nameField.setPromptText("Назва подарунка");
        maxWeightField.setPromptText("Максимальна вага (г)");

        if (isEdit) {
            nameField.setText(existing.getGiftName());
            maxWeightField.setText(String.valueOf(existing.getMaxWeight()));
        } else {
            maxWeightField.setText(com.app.sweetgift.ui.UserPreferences.getInstance().getDefaultMaxWeight());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12));
        grid.add(new Label("Назва:"),         0, 0); grid.add(nameField,      1, 0);
        grid.add(new Label("Макс. вага (г):"),0, 1); grid.add(maxWeightField, 1, 1);

        Node saveButton = dialog.getDialogPane().lookupButton(saveBtn);
        saveButton.setDisable(nameField.getText().isBlank());
        nameField.textProperty().addListener((obs, o, n) -> saveButton.setDisable(n.isBlank()));

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) return null;
            try {
                String name          = nameField.getText().trim();
                String maxWeightText = maxWeightField.getText().trim();
                double maxW = maxWeightText.isEmpty()
                        ? Double.parseDouble(com.app.sweetgift.ui.UserPreferences.getInstance().getDefaultMaxWeight())
                        : Double.parseDouble(maxWeightText);
                Gift gift = new Gift();
                gift.setGiftName(name);
                gift.setMaxWeight(maxW);
                return gift;
            } catch (NumberFormatException ex) {
                showErrorDialog("Помилка вводу", "Перевірте поле «Максимальна вага».");
                return null;
            }
        });

        return dialog.showAndWait();
    }

    // ─── Оновлення ───────────────────────────────────────────────────────────

    @Override
    public void refreshView() {
        logger.debug("Оновлення вкладки подарунків");
        loadData();
    }
}

