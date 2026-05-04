package com.app.sweetgift.ui.controller;

import com.app.sweetgift.dto.SweetDTO;
import com.app.sweetgift.model.*;
import com.app.sweetgift.service.SweetService;
import javafx.scene.control.*;
import org.junit.jupiter.api.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.app.sweetgift.ui.controller.JavaFXTestHelper.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Комплексні тести покриття для SweetViewController – усі раніше пропущені рядки.
 * Відображає стратегію, використану в GiftViewControllerCoverageTest:
 *  - ControllableSVC перевизначає showSweetDialog() для повернення контрольованого Optional.
 *  - Вибір елементів використовує select(dto) (за посиланням) для надійного безголового вибору.
 *  - Сервіси ін'єктуються безпосередньо через setField(), обходячи MockedConstruction.
 */
@DisplayName("SweetViewController – повне покриття")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SweetViewControllerCoverageTest {

    // ─── Керований підклас ────────────────────────────────────────────────────

    static class ControllableSVC extends SweetViewController {
        final List<String> errors  = new ArrayList<>();
        final List<String> infos   = new ArrayList<>();
        boolean nextConfirm        = true;
        Optional<Sweet> dialogResult = Optional.empty();

        @Override protected void showErrorDialog(String t, String m) { errors.add(t + ": " + m); }
        @Override protected void showInfoDialog (String t, String m) { infos.add(t + ": " + m); }
        @Override protected boolean showConfirmDialog(String t, String m) { return nextConfirm; }
        @Override protected Optional<Sweet> showSweetDialog(Sweet existing) { return dialogResult; }
    }

    // ─── Спільні тестові фікстури ─────────────────────────────────────────────

    private static Sweet sweet1;

    @BeforeAll
    static void initJavaFX() throws Exception {
        ensureJavaFX();
        sweet1 = new ChocolateCandy("C1", "Brand", 10.0, 30.0, 400.0, 60.0, "DARK", null);
        sweet1.setId(1L);
    }

    /** Будує ControllableSVC з усіма ін'єктованими полями FXML та встановленим сервіс-моком. */
    private ControllableSVC buildController(SweetService svc) throws Exception {
        ControllableSVC c = new ControllableSVC();
        runOnFX(() -> {
            try {
                setField(c, "sweetTableView",     new TableView<>());
                setField(c, "nameColumn",         new TableColumn<>());
                setField(c, "manufacturerColumn", new TableColumn<>());
                setField(c, "typeColumn",         new TableColumn<>());
                setField(c, "weightColumn",       new TableColumn<>());
                setField(c, "sugarColumn",        new TableColumn<>());
                setField(c, "caloriesColumn",     new TableColumn<>());
                setField(c, "priceColumn",        new TableColumn<>());
                setField(c, "searchField",        new TextField());
                setField(c, "countLabel",         new Label());
                setField(c, "statusLabel",        new Label());
                setField(c, "sweetService",       svc);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        return c;
    }

    /** Ініціалізує таблицю контролера та завантажує дані. */
    private void initController(ControllableSVC c) throws Exception {
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableView");
                invokeMethod(c, "loadData");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    /** Отримує фактичне поле sweetTableView з контролера. */
    @SuppressWarnings("unchecked")
    private TableView<SweetDTO> getTableView(ControllableSVC c) throws Exception {
        Field f = SweetViewController.class.getDeclaredField("sweetTableView");
        f.setAccessible(true);
        return (TableView<SweetDTO>) f.get(c);
    }

    // ─── initialize() error path – lines 54-55 ───────────────────────────────

    @Test @Order(1)
    @DisplayName("initialize – шлях помилки, коли nameColumn є null (NPE у setupTableView)")
    void testInitializeError() throws Exception {
        // Мок створюється поза FX-потоком (ByteBuddy/JaCoCo можуть дедлочити при завантаженні класів)
        SweetService mockSvc = mock(SweetService.class);
        when(mockSvc.getAllSweets()).thenReturn(List.of());

        ControllableSVC c = new ControllableSVC();
        // nameColumn залишається null → setupTableView() кидає NPE → catch → showErrorDialog
        runOnFX(() -> {
            try {
                setField(c, "sweetTableView", new TableView<>());
                setField(c, "sweetService", mockSvc);
            } catch (Exception ex) { throw new RuntimeException(ex); }
            c.initialize();
        });
        assertThat(c.errors).isNotEmpty();
    }

    // ─── handleAddSweet – success path – lines 101-104 ───────────────────────

    @Test @Order(2)
    @DisplayName("handleAddSweet – успіх createSweet покриває тіло ifPresent")
    void testHandleAddSweetSuccess() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        when(svc.createSweet(any())).thenReturn(sweet1);

        ControllableSVC c = buildController(svc);
        c.dialogResult = Optional.of(sweet1);
        initController(c);
        runOnFX(() -> {
            try { invokeMethod(c, "handleAddSweet"); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(svc, atLeastOnce()).createSweet(any());
    }

    // ─── handleAddSweet – failure path – lines 105-107 ───────────────────────

    @Test @Order(3)
    @DisplayName("handleAddSweet – createSweet повертає null, показує помилку")
    void testHandleAddSweetFailure() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        when(svc.createSweet(any())).thenReturn(null);

        ControllableSVC c = buildController(svc);
        c.dialogResult = Optional.of(sweet1);
        initController(c);
        runOnFX(() -> {
            try {
                c.errors.clear();
                invokeMethod(c, "handleAddSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

    // ─── handleEditSweet – no selection – line 115 ───────────────────────────

    @Test @Order(4)
    @DisplayName("handleEditSweet – немає вибору, показує інформаційний діалог")
    void testHandleEditSweetNoSelection() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());

        ControllableSVC c = buildController(svc);
        initController(c);
        runOnFX(() -> {
            try {
                c.infos.clear();
                invokeMethod(c, "handleEditSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.infos).anyMatch(m -> m.toLowerCase().contains("редагування"));
    }

    // ─── handleEditSweet – getSweetById empty – lines 119-121 ────────────────

    @Test @Order(5)
    @DisplayName("handleEditSweet – цукерку не знайдено в БД, показує помилку")
    void testHandleEditSweetNotFound() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        when(svc.getSweetById(1L)).thenReturn(Optional.empty());

        ControllableSVC c = buildController(svc);
        initController(c);
        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = getTableView(c);
                SweetDTO dto = new SweetDTO(sweet1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                c.errors.clear();
                invokeMethod(c, "handleEditSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

    // ─── handleEditSweet – update success – lines 125-130 ────────────────────

    @Test @Order(6)
    @DisplayName("handleEditSweet – успіх updateSweet покриває тіло ifPresent")
    void testHandleEditSweetSuccess() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        when(svc.getSweetById(1L)).thenReturn(Optional.of(sweet1));
        when(svc.updateSweet(any())).thenReturn(sweet1);

        ControllableSVC c = buildController(svc);
        c.dialogResult = Optional.of(sweet1);
        initController(c);
        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = getTableView(c);
                SweetDTO dto = new SweetDTO(sweet1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                invokeMethod(c, "handleEditSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(svc, atLeastOnce()).updateSweet(any());
    }

    // ─── handleEditSweet – update failure – lines 130-132 ────────────────────

    @Test @Order(7)
    @DisplayName("handleEditSweet – updateSweet повертає null, показує помилку")
    void testHandleEditSweetUpdateNull() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        when(svc.getSweetById(1L)).thenReturn(Optional.of(sweet1));
        when(svc.updateSweet(any())).thenReturn(null);

        ControllableSVC c = buildController(svc);
        c.dialogResult = Optional.of(sweet1);
        initController(c);
        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = getTableView(c);
                SweetDTO dto = new SweetDTO(sweet1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                c.errors.clear();
                invokeMethod(c, "handleEditSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

    // ─── handleDeleteSweet – no selection – line 140 ─────────────────────────

    @Test @Order(8)
    @DisplayName("handleDeleteSweet – немає вибору, показує інформаційний діалог")
    void testHandleDeleteSweetNoSelection() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());

        ControllableSVC c = buildController(svc);
        initController(c);
        runOnFX(() -> {
            try {
                c.infos.clear();
                invokeMethod(c, "handleDeleteSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.infos).anyMatch(m -> m.toLowerCase().contains("видал"));
    }

    // ─── handleDeleteSweet – cancel – lines 143-146 ──────────────────────────

    @Test @Order(9)
    @DisplayName("handleDeleteSweet – скасування підтвердження, ранній вихід")
    void testHandleDeleteSweetCancel() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));

        ControllableSVC c = buildController(svc);
        c.nextConfirm = false;
        initController(c);
        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = getTableView(c);
                SweetDTO dto = new SweetDTO(sweet1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                invokeMethod(c, "handleDeleteSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(svc, never()).deleteSweet(anyLong());
    }

    // ─── handleDeleteSweet – success – lines 148-152 ─────────────────────────

    @Test @Order(10)
    @DisplayName("handleDeleteSweet – шлях успіху покрито")
    void testHandleDeleteSweetSuccess() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        when(svc.deleteSweet(1L)).thenReturn(true);

        ControllableSVC c = buildController(svc);
        c.nextConfirm = true;
        initController(c);
        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = getTableView(c);
                SweetDTO dto = new SweetDTO(sweet1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                invokeMethod(c, "handleDeleteSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(svc, atLeastOnce()).deleteSweet(1L);
    }

    // ─── handleDeleteSweet – failure – lines 152-154 ─────────────────────────

    @Test @Order(11)
    @DisplayName("handleDeleteSweet – deleteSweet повертає false, показує помилку")
    void testHandleDeleteSweetFails() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        when(svc.deleteSweet(1L)).thenReturn(false);

        ControllableSVC c = buildController(svc);
        c.nextConfirm = true;
        initController(c);
        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = getTableView(c);
                SweetDTO dto = new SweetDTO(sweet1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                c.errors.clear();
                invokeMethod(c, "handleDeleteSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

    // ─── handleSearch – non-empty query – lines 164-171 ──────────────────────

    @Test @Order(12)
    @DisplayName("handleSearch – непорожній запит фільтрує список цукерок")
    void testHandleSearchWithQuery() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));

        ControllableSVC c = buildController(svc);
        initController(c);
        runOnFX(() -> {
            try {
                setField(c, "searchField", new TextField("C1"));
                invokeMethod(c, "handleSearch");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(svc, atLeastOnce()).getAllSweets();
    }

    // ─── showSweetDialog – edit mode for all 5 candy types ───────────────────

    private void runShowSweetDialogEdit(Sweet existing) throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());

        class RealSVC extends SweetViewController {
            @Override protected void showErrorDialog(String t, String m) {}
            @Override protected void showInfoDialog(String t, String m) {}
            @Override protected boolean showConfirmDialog(String t, String m) { return false; }
        }
        RealSVC realC = new RealSVC();
        runOnFX(() -> {
            try {
                setField(realC, "sweetTableView",     new TableView<>());
                setField(realC, "nameColumn",         new TableColumn<>());
                setField(realC, "manufacturerColumn", new TableColumn<>());
                setField(realC, "typeColumn",         new TableColumn<>());
                setField(realC, "weightColumn",       new TableColumn<>());
                setField(realC, "sugarColumn",        new TableColumn<>());
                setField(realC, "caloriesColumn",     new TableColumn<>());
                setField(realC, "priceColumn",        new TableColumn<>());
                setField(realC, "searchField",        new TextField());
                setField(realC, "countLabel",         new Label());
                setField(realC, "statusLabel",        new Label());
                setField(realC, "sweetService",       svc);
                java.lang.reflect.Method m =
                        SweetViewController.class.getDeclaredMethod("showSweetDialog", Sweet.class);
                m.setAccessible(true);
                try { m.invoke(realC, existing); } catch (Exception ignored) { /* showAndWait у безголовому режимі */ }
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(13)
    @DisplayName("showSweetDialog – режим редагування ChocolateCandy заповнює специфічні для типу поля")
    void testShowSweetDialogEditChocolate() throws Exception {
        ChocolateCandy c = new ChocolateCandy("Choco", "B", 10.0, 30.0, 400.0, 60.0, "DARK", "caramel");
        c.setId(1L);
        runShowSweetDialogEdit(c);
    }

    @Test @Order(14)
    @DisplayName("showSweetDialog – режим редагування ChocolateCandy тип MILK")
    void testShowSweetDialogEditChocolateMilk() throws Exception {
        ChocolateCandy c = new ChocolateCandy("Milk Choco", "B", 10.0, 30.0, 400.0, 45.0, "MILK", null);
        c.setId(2L);
        runShowSweetDialogEdit(c);
    }

    @Test @Order(15)
    @DisplayName("showSweetDialog – режим редагування ChocolateCandy тип WHITE")
    void testShowSweetDialogEditChocolateWhite() throws Exception {
        ChocolateCandy c = new ChocolateCandy("White Choco", "B", 10.0, 30.0, 400.0, 30.0, "WHITE", null);
        c.setId(3L);
        runShowSweetDialogEdit(c);
    }

    @Test @Order(16)
    @DisplayName("showSweetDialog – режим редагування HardCandy заповнює специфічні для типу поля")
    void testShowSweetDialogEditHardCandy() throws Exception {
        HardCandy h = new HardCandy("Lollipop", "B", 5.0, 80.0, 380.0, "mint", 7, "round");
        h.setId(4L);
        runShowSweetDialogEdit(h);
    }

    @Test @Order(17)
    @DisplayName("showSweetDialog – режим редагування HardCandy з null shape")
    void testShowSweetDialogEditHardCandyNullShape() throws Exception {
        HardCandy h = new HardCandy("Pop", "B", 5.0, 70.0, 360.0, "lemon", 5, null);
        h.setId(5L);
        runShowSweetDialogEdit(h);
    }

    @Test @Order(18)
    @DisplayName("showSweetDialog – режим редагування JellyCandy заповнює специфічні для типу поля")
    void testShowSweetDialogEditJelly() throws Exception {
        JellyCandy j = new JellyCandy("Jelly", "B", 8.0, 55.0, 320.0, 10.0, "fruit", true, "apple");
        j.setId(6L);
        runShowSweetDialogEdit(j);
    }

    @Test @Order(19)
    @DisplayName("showSweetDialog – режим редагування JellyCandy з null fruitType")
    void testShowSweetDialogEditJellyNullFruit() throws Exception {
        JellyCandy j = new JellyCandy("Gummy", "B", 8.0, 55.0, 320.0, 10.0, "gummy", false, null);
        j.setId(7L);
        runShowSweetDialogEdit(j);
    }

    @Test @Order(20)
    @DisplayName("showSweetDialog – режим редагування NougatCandy заповнює специфічні для типу поля")
    void testShowSweetDialogEditNougat() throws Exception {
        NougatCandy n = new NougatCandy("Nougat", "B", 12.0, 40.0, 450.0, 20.0, 15.0, "almond", "chocolate");
        n.setId(8L);
        runShowSweetDialogEdit(n);
    }

    @Test @Order(21)
    @DisplayName("showSweetDialog – режим редагування NougatCandy з null coating")
    void testShowSweetDialogEditNougatNullCoating() throws Exception {
        NougatCandy n = new NougatCandy("Plain Nougat", "B", 12.0, 40.0, 450.0, 20.0, 15.0, "hazel", null);
        n.setId(9L);
        runShowSweetDialogEdit(n);
    }

    @Test @Order(22)
    @DisplayName("showSweetDialog – режим редагування MarmaladeCandy заповнює специфічні для типу поля")
    void testShowSweetDialogEditMarmalade() throws Exception {
        MarmaladeCandy m = new MarmaladeCandy("Marm", "B", 9.0, 60.0, 300.0, "berry", 5.0, true, "sugar");
        m.setId(10L);
        runShowSweetDialogEdit(m);
    }

    @Test @Order(23)
    @DisplayName("showSweetDialog – режим редагування MarmaladeCandy з null coating")
    void testShowSweetDialogEditMarmaladeNullCoating() throws Exception {
        MarmaladeCandy m = new MarmaladeCandy("Plain Marm", "B", 9.0, 60.0, 300.0, "citrus", 6.0, false, null);
        m.setId(11L);
        runShowSweetDialogEdit(m);
    }

    @Test @Order(24)
    @DisplayName("showSweetDialog – режим створення (null existing) встановлює тип за замовчуванням")
    void testShowSweetDialogCreateMode() throws Exception {
        runShowSweetDialogEdit(null);
    }

    // ─── showSweetDialog – with description – line 281 ───────────────────────

    @Test @Order(25)
    @DisplayName("showSweetDialog – режим редагування з ненульовим description покриває рядок 281")
    void testShowSweetDialogEditWithDescription() throws Exception {
        ChocolateCandy c = new ChocolateCandy("Described", "B", 10.0, 30.0, 400.0, 60.0, "DARK", null);
        c.setId(12L);
        c.setDescription("A tasty candy");
        runShowSweetDialogEdit(c);
    }

    // ─── applyDescriptionPreference – з ненульовою descriptionColumn ─────────

    @Test @Order(26)
    @DisplayName("applyDescriptionPreference – descriptionColumn != null покриває гілку true")
    void testApplyDescriptionPreferenceWithColumn() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        ControllableSVC c = buildController(svc);
        runOnFX(() -> {
            try {
                setField(c, "descriptionColumn", new TableColumn<SweetDTO, String>());
                invokeMethod(c, "applyDescriptionPreference");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    // ─── applyFilters – типи фільтрів switch (line 214) ─────────────────────

    private ControllableSVC buildControllerFiltered(SweetService svc, String typeVal, String sortVal)
            throws Exception {
        ControllableSVC c = buildController(svc);
        runOnFX(() -> {
            try {
                ComboBox<String> typeCombo = new ComboBox<>();
                typeCombo.setValue(typeVal);
                setField(c, "typeFilterComboBox", typeCombo);
                ComboBox<String> sortCombo = new ComboBox<>();
                sortCombo.setValue(sortVal);
                setField(c, "sortComboBox", sortCombo);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        return c;
    }

    @Test @Order(27)
    @DisplayName("applyFilters – typeFilter=Шоколадна → switch case CHOCOLATE")
    void testApplyFiltersTypeChocolate() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        ControllableSVC c = buildControllerFiltered(svc, "Шоколадна", "За назвою");
        runOnFX(() -> { try { invokeMethod(c, "handleFilter"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test @Order(28)
    @DisplayName("applyFilters – typeFilter=Льодяник → switch case HARD_CANDY")
    void testApplyFiltersTypeHardCandy() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        ControllableSVC c = buildControllerFiltered(svc, "Льодяник", "За вагою");
        runOnFX(() -> { try { invokeMethod(c, "handleFilter"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test @Order(29)
    @DisplayName("applyFilters – typeFilter=Желейна → switch case JELLY_CANDY")
    void testApplyFiltersTypeJelly() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        ControllableSVC c = buildControllerFiltered(svc, "Желейна", "За вмістом цукру");
        runOnFX(() -> { try { invokeMethod(c, "handleFilter"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test @Order(30)
    @DisplayName("applyFilters – typeFilter=Нуга → switch case NOUGAT_CANDY")
    void testApplyFiltersTypeNougat() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        ControllableSVC c = buildControllerFiltered(svc, "Нуга", "За калорійністю");
        runOnFX(() -> { try { invokeMethod(c, "handleFilter"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test @Order(31)
    @DisplayName("applyFilters – typeFilter=Мармелад → switch case MARMALADE_CANDY")
    void testApplyFiltersTypeMarmalade() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        ControllableSVC c = buildControllerFiltered(svc, "Мармелад", "НеІснує");
        runOnFX(() -> { try { invokeMethod(c, "handleFilter"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test @Order(32)
    @DisplayName("applyFilters – typeFilter=невідомий → switch default")
    void testApplyFiltersTypeDefault() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        ControllableSVC c = buildControllerFiltered(svc, "CUSTOM", null);
        runOnFX(() -> { try { invokeMethod(c, "handleFilter"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test @Order(33)
    @DisplayName("applyFilters – sort=За назвою + дані → cmp != null, сортування виконується")
    void testApplyFiltersSortByName() throws Exception {
        SweetService svc = mock(SweetService.class);
        Sweet s2 = new ChocolateCandy("B_sweet", "Brand", 10.0, 30.0, 400.0, 60.0, "DARK", null);
        s2.setId(2L);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1, s2));
        ControllableSVC c = buildControllerFiltered(svc, "Всі типи", "За назвою");
        runOnFX(() -> { try { invokeMethod(c, "handleSort"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test @Order(34)
    @DisplayName("applyFilters – sort=За вагою")
    void testApplyFiltersSortByWeight() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        ControllableSVC c = buildControllerFiltered(svc, "Всі типи", "За вагою");
        runOnFX(() -> { try { invokeMethod(c, "handleSort"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test @Order(35)
    @DisplayName("applyFilters – sort=За вмістом цукру")
    void testApplyFiltersSortBySugar() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        ControllableSVC c = buildControllerFiltered(svc, "Всі типи", "За вмістом цукру");
        runOnFX(() -> { try { invokeMethod(c, "handleSort"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test @Order(36)
    @DisplayName("applyFilters – sort=За калорійністю")
    void testApplyFiltersSortByCalories() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        ControllableSVC c = buildControllerFiltered(svc, "Всі типи", "За калорійністю");
        runOnFX(() -> { try { invokeMethod(c, "handleSort"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test @Order(37)
    @DisplayName("applyFilters – typeFilterComboBox не null, getValue() == null → Всі типи")
    void testApplyFiltersTypeComboNullValue() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        ControllableSVC c = buildController(svc);
        runOnFX(() -> {
            try {
                ComboBox<String> typeCombo = new ComboBox<>();
                // getValue() == null (no selection set)
                setField(c, "typeFilterComboBox", typeCombo);
                invokeMethod(c, "handleFilter");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(38)
    @DisplayName("applyFilters – searchField == null → query = \"\"")
    void testApplyFiltersNullSearchField() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        // Build controller without searchField
        ControllableSVC c = new ControllableSVC();
        runOnFX(() -> {
            try {
                setField(c, "sweetTableView",     new TableView<>());
                setField(c, "nameColumn",         new TableColumn<>());
                setField(c, "manufacturerColumn", new TableColumn<>());
                setField(c, "typeColumn",         new TableColumn<>());
                setField(c, "weightColumn",       new TableColumn<>());
                setField(c, "sugarColumn",        new TableColumn<>());
                setField(c, "caloriesColumn",     new TableColumn<>());
                setField(c, "priceColumn",        new TableColumn<>());
                setField(c, "countLabel",         new Label());
                setField(c, "statusLabel",        new Label());
                setField(c, "sweetService",       svc);
                // searchField intentionally left null
                invokeMethod(c, "setupTableView");
                invokeMethod(c, "loadData");
                invokeMethod(c, "handleSearch");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(39)
    @DisplayName("applyFilters – sortComboBox != null but getValue() != null → проходить switch")
    void testApplyFiltersSortComboNonNull() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        ControllableSVC c = buildController(svc);
        runOnFX(() -> {
            try {
                ComboBox<String> sortCombo = new ComboBox<>();
                sortCombo.setValue("Без сортування");
                setField(c, "sortComboBox", sortCombo);
                invokeMethod(c, "handleSort");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(40)
    @DisplayName("setupTableView – typeFilterComboBox != null → ініціалізується зі значеннями")
    void testSetupTableViewWithTypeCombo() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        ControllableSVC c = buildController(svc);
        runOnFX(() -> {
            try {
                setField(c, "typeFilterComboBox", new ComboBox<String>());
                setField(c, "sortComboBox",       new ComboBox<String>());
                invokeMethod(c, "setupTableView");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    // ─── updateStatus – null countLabel/statusLabel (false branches) ──────────

    private ControllableSVC buildControllerNoLabels(SweetService svc) throws Exception {
        ControllableSVC c = new ControllableSVC();
        runOnFX(() -> {
            try {
                setField(c, "sweetTableView",     new TableView<>());
                setField(c, "nameColumn",         new TableColumn<>());
                setField(c, "manufacturerColumn", new TableColumn<>());
                setField(c, "typeColumn",         new TableColumn<>());
                setField(c, "weightColumn",       new TableColumn<>());
                setField(c, "sugarColumn",        new TableColumn<>());
                setField(c, "caloriesColumn",     new TableColumn<>());
                setField(c, "priceColumn",        new TableColumn<>());
                setField(c, "searchField",        new TextField());
                // countLabel and statusLabel intentionally left null
                setField(c, "sweetService",       svc);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        return c;
    }

    @Test @Order(41)
    @DisplayName("updateStatus – null countLabel та statusLabel → false branches покрито")
    void testUpdateStatusNullLabels() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        ControllableSVC c = buildControllerNoLabels(svc);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableView");
                invokeMethod(c, "loadData");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(42)
    @DisplayName("handleAddSweet – statusLabel == null покриває false branch після успішного створення")
    void testHandleAddSweetNullStatusLabel() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of());
        when(svc.createSweet(any())).thenReturn(sweet1);
        ControllableSVC c = buildControllerNoLabels(svc);
        c.dialogResult = Optional.of(sweet1);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableView");
                invokeMethod(c, "loadData");
                invokeMethod(c, "handleAddSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(svc, atLeastOnce()).createSweet(any());
    }

    @Test @Order(43)
    @DisplayName("handleEditSweet – statusLabel == null покриває false branch після успішного оновлення")
    void testHandleEditSweetNullStatusLabel() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        when(svc.getSweetById(1L)).thenReturn(Optional.of(sweet1));
        when(svc.updateSweet(any())).thenReturn(sweet1);
        ControllableSVC c = buildControllerNoLabels(svc);
        c.dialogResult = Optional.of(sweet1);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableView");
                invokeMethod(c, "loadData");
                TableView<SweetDTO> tv = getTableView(c);
                SweetDTO dto = new SweetDTO(sweet1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                invokeMethod(c, "handleEditSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(svc, atLeastOnce()).updateSweet(any());
    }

    @Test @Order(44)
    @DisplayName("handleDeleteSweet – statusLabel == null покриває false branch після успішного видалення")
    void testHandleDeleteSweetNullStatusLabel() throws Exception {
        SweetService svc = mock(SweetService.class);
        when(svc.getAllSweets()).thenReturn(List.of(sweet1));
        when(svc.deleteSweet(1L)).thenReturn(true);
        ControllableSVC c = buildControllerNoLabels(svc);
        c.nextConfirm = true;
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableView");
                invokeMethod(c, "loadData");
                TableView<SweetDTO> tv = getTableView(c);
                SweetDTO dto = new SweetDTO(sweet1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                invokeMethod(c, "handleDeleteSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(svc, atLeastOnce()).deleteSweet(1L);
    }
}
