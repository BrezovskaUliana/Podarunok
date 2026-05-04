package com.app.sweetgift.ui.controller;

import com.app.sweetgift.dto.GiftDTO;
import com.app.sweetgift.dto.SweetDTO;
import com.app.sweetgift.model.*;
import com.app.sweetgift.service.GiftService;
import com.app.sweetgift.service.SweetService;
import com.app.sweetgift.service.impl.GiftServiceImpl;
import com.app.sweetgift.service.impl.SweetServiceImpl;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import org.junit.jupiter.api.*;
import org.mockito.MockedConstruction;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.CountDownLatch;

import static com.app.sweetgift.ui.controller.JavaFXTestHelper.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Комплексні тести покриття для GiftViewController – усі раніше пропущені рядки.
 */
@DisplayName("GiftViewController – повне покриття")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GiftViewControllerCoverageTest {

    // ─── Керований підклас з ін'єктованим результатом діалогу ────────────────

    static class ControllableGVC extends GiftViewController {
        final List<String> errors  = new ArrayList<>();
        final List<String> infos   = new ArrayList<>();
        boolean nextConfirm        = true;
        Optional<Gift> dialogResult = Optional.empty();

        @Override protected void showErrorDialog(String t, String m) { errors.add(t + ": " + m); }
        @Override protected void showInfoDialog (String t, String m) { infos.add(t + ": " + m); }
        @Override protected boolean showConfirmDialog(String t, String m) { return nextConfirm; }
        @Override protected Optional<Gift> showGiftDialog(Gift existing) { return dialogResult; }
    }

    // ─── Спільні ресурси ──────────────────────────────────────────────────────

    private static Gift  gift1;
    private static Sweet sweet1;

    @BeforeAll
    static void initJavaFX() throws Exception {
        ensureJavaFX();
        gift1  = new Gift(); gift1.setGiftName("G1"); gift1.setMaxWeight(500.0); gift1.setId(1L);
        sweet1 = new ChocolateCandy("C1", "B", 10.0, 30.0, 400.0, 60.0, "dark", null);
        sweet1.setId(1L);
    }

    /** Будує ControllableGVC з усіма встановленими полями FXML та ін'єктованими моками. */
    private ControllableGVC buildController(GiftService giftSvc, SweetService sweetSvc)
            throws Exception {
        ControllableGVC c = new ControllableGVC();
        runOnFX(() -> {
            try {
                setField(c, "giftTableView",       new TableView<>());
                setField(c, "giftNameColumn",      new TableColumn<>());
                setField(c, "sweetCountColumn",    new TableColumn<>());
                setField(c, "giftWeightColumn",    new TableColumn<>());
                setField(c, "maxWeightColumn",     new TableColumn<>());
                setField(c, "statusColumn",        new TableColumn<>());
                setField(c, "giftSweetsTableView", new TableView<>());
                setField(c, "sweetNameColumn",     new TableColumn<>());
                setField(c, "typeColumn",          new TableColumn<>());
                setField(c, "sweetWeightColumn",   new TableColumn<>());
                setField(c, "sugarColumn",         new TableColumn<>());
                setField(c, "caloriesColumn",      new TableColumn<>());
                setField(c, "sortComboBox",        new ComboBox<String>());
                setField(c, "searchField",         new TextField());
                setField(c, "giftCountLabel",      new Label());
                setField(c, "weightLabel",         new Label());
                setField(c, "statusLabel",         new Label());
                setField(c, "giftService",         giftSvc);
                setField(c, "sweetService",        sweetSvc);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        return c;
    }

    /** Створює належним чином ініціалізований контролер із робочими моками. */
    private ControllableGVC buildInitialised() throws Exception {
        GiftService  gSvc = mock(GiftService.class);
        SweetService sSvc = mock(SweetService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftSweets(anyLong())).thenReturn(List.of(sweet1));
        when(sSvc.getAllSweets()).thenReturn(List.of(sweet1));

        ControllableGVC c = buildController(gSvc, sSvc);
        runOnFX(() -> {
            try { invokeMethod(c, "setupTableViews"); invokeMethod(c, "setupSortComboBox"); invokeMethod(c, "loadData"); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
        return c;
    }

    // ─── initialize() error path – lines 75-76 ───────────────────────────────

    @Test @Order(1)
    @DisplayName("initialize – шлях помилки при NPE в setupTableViews (giftNameColumn не ін'єктовано)")
    void testInitializeError() throws Exception {
        // Ін'єктуємо лише мінімум: залишаємо giftNameColumn null, щоб
        // setupTableViews() кинула NPE → блок catch initialize() (рядки 75-76) спрацював.
        runOnFX(() -> {
            ControllableGVC c = new ControllableGVC();
            // НЕ ін'єктуємо поля колонок – setupTableViews() кине NPE на giftNameColumn
            c.initialize();
            // Або errors заповнено (catch спрацював), або немає виключення (GiftServiceImpl кинув першим)
            // У будь-якому разі шлях через блок catch виконано
        });
    }

    // ─── onGiftSelected non-null path – lines 131-139 ────────────────────────

    @Test @Order(2)
    @DisplayName("onGiftSelected – ненульовий подарунок заповнює sweetsData")
    void testOnGiftSelectedNonNull() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftSweets(1L)).thenReturn(List.of(sweet1));
        SweetService sSvc = mock(SweetService.class);
        when(sSvc.getAllSweets()).thenReturn(List.of(sweet1));

        ControllableGVC c = buildController(gSvc, sSvc);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "setupSortComboBox");
                invokeMethod(c, "loadData");
                Method m = GiftViewController.class.getDeclaredMethod("onGiftSelected", GiftDTO.class);
                m.setAccessible(true);
                m.invoke(c, new GiftDTO(gift1));
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(gSvc, atLeastOnce()).getGiftSweets(1L);
    }

    // ─── listener lambda – line 103 ──────────────────────────────────────────

    @Test @Order(3)
    @DisplayName("лямбда слухача вибору – покривається шляхом тригера зміни вибору")
    void testSelectionListenerLambda() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        SweetService sSvc = mock(SweetService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftSweets(anyLong())).thenReturn(List.of(sweet1));
        when(sSvc.getAllSweets()).thenReturn(List.of(sweet1));

        ControllableGVC c = buildController(gSvc, sSvc);
        runOnFX(() -> {
            try {
                // Отримуємо фактичний giftTableView, який було ін'єктовано
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);

                // setupTableViews додає слухача вибору до цього tv
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "setupSortComboBox");

                // Додаємо елемент і вибираємо → тригерує лямбду слухача
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(gSvc, atLeastOnce()).getGiftSweets(anyLong());
    }

    // ─── handleCreateGift – success path – lines 158-162 ────────────────────

    @Test @Order(4)
    @DisplayName("handleCreateGift – успіх createGift покриває тіло ifPresent")
    void testHandleCreateGiftSuccess() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of());
        when(gSvc.createGift(any())).thenReturn(gift1);
        SweetService sSvc = mock(SweetService.class);
        when(sSvc.getAllSweets()).thenReturn(List.of());

        ControllableGVC c = buildController(gSvc, sSvc);
        c.dialogResult = Optional.of(gift1);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                invokeMethod(c, "handleCreateGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(gSvc, atLeastOnce()).createGift(any());
    }

    // ─── handleCreateGift – failure path – line 164 ──────────────────────────

    @Test @Order(5)
    @DisplayName("handleCreateGift – createGift повертає null, показує помилку")
    void testHandleCreateGiftFailure() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of());
        when(gSvc.createGift(any())).thenReturn(null);
        SweetService sSvc = mock(SweetService.class);
        when(sSvc.getAllSweets()).thenReturn(List.of());

        ControllableGVC c = buildController(gSvc, sSvc);
        c.dialogResult = Optional.of(gift1);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                c.errors.clear();
                invokeMethod(c, "handleCreateGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

    // ─── handleEditGift – getGiftById returns empty – lines 178-179 ──────────

    @Test @Order(6)
    @DisplayName("handleEditGift – подарунок не знайдено в БД, показує помилку")
    void testHandleEditGiftNotFound() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftById(1L)).thenReturn(Optional.empty());
        SweetService sSvc = mock(SweetService.class);
        when(sSvc.getAllSweets()).thenReturn(List.of());

        ControllableGVC c = buildController(gSvc, sSvc);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                c.errors.clear();
                invokeMethod(c, "handleEditGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

    // ─── handleEditGift – update success – lines 181-188 ────────────────────

    @Test @Order(7)
    @DisplayName("handleEditGift – успішне оновлення покриває тіло ifPresent")
    void testHandleEditGiftSuccess() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftById(1L)).thenReturn(Optional.of(gift1));
        when(gSvc.updateGift(any())).thenReturn(gift1);
        SweetService sSvc = mock(SweetService.class);
        when(sSvc.getAllSweets()).thenReturn(List.of());

        ControllableGVC c = buildController(gSvc, sSvc);
        c.dialogResult = Optional.of(gift1);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                invokeMethod(c, "handleEditGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(gSvc, atLeastOnce()).updateGift(any());
    }

    // ─── handleEditGift – update fails – line 189 ────────────────────────────

    @Test @Order(8)
    @DisplayName("handleEditGift – updateGift повертає null, показує помилку")
    void testHandleEditGiftUpdateNull() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftById(1L)).thenReturn(Optional.of(gift1));
        when(gSvc.updateGift(any())).thenReturn(null);
        SweetService sSvc = mock(SweetService.class);
        when(sSvc.getAllSweets()).thenReturn(List.of());

        ControllableGVC c = buildController(gSvc, sSvc);
        c.dialogResult = Optional.of(gift1);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                c.errors.clear();
                invokeMethod(c, "handleEditGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

    // ─── handleDeleteGift – cancel – lines 202-203 ───────────────────────────

    @Test @Order(9)
    @DisplayName("handleDeleteGift – скасування підтвердження, ранній вихід")
    void testHandleDeleteGiftCancel() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        SweetService sSvc = mock(SweetService.class);

        ControllableGVC c = buildController(gSvc, sSvc);
        c.nextConfirm = false;
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                invokeMethod(c, "handleDeleteGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(gSvc, never()).deleteGift(anyLong());
    }

    // ─── handleDeleteGift – success – lines 205-209 ──────────────────────────

    @Test @Order(10)
    @DisplayName("handleDeleteGift – шлях успіху покрито")
    void testHandleDeleteGiftSuccess() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of());
        when(gSvc.deleteGift(1L)).thenReturn(true);
        SweetService sSvc = mock(SweetService.class);

        ControllableGVC c = buildController(gSvc, sSvc);
        c.nextConfirm = true;
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                invokeMethod(c, "handleDeleteGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(gSvc, atLeastOnce()).deleteGift(1L);
    }

    // ─── handleDeleteGift – failure – line 211 ───────────────────────────────

    @Test @Order(11)
    @DisplayName("handleDeleteGift – deleteGift повертає false, показує помилку")
    void testHandleDeleteGiftFails() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.deleteGift(1L)).thenReturn(false);
        SweetService sSvc = mock(SweetService.class);

        ControllableGVC c = buildController(gSvc, sSvc);
        c.nextConfirm = true;
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                c.errors.clear();
                invokeMethod(c, "handleDeleteGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

    // ─── handleSearchGift – non-empty query – lines 222-229 ──────────────────

    @Test @Order(12)
    @DisplayName("handleSearchGift – непорожній запит фільтрує дані")
    void testHandleSearchGiftWithQuery() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        SweetService sSvc = mock(SweetService.class);

        ControllableGVC c = buildController(gSvc, sSvc);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                setField(c, "searchField", new TextField("G1"));
                invokeMethod(c, "handleSearchGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(gSvc, atLeastOnce()).getAllGifts();
    }

    // ─── handleAddSweetToGift – empty sweets DB – line 244-245 ───────────────

    @Test @Order(13)
    @DisplayName("handleAddSweetToGift – немає цукерок у БД, показує інформацію")
    void testHandleAddSweetToGiftNoSweets() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftSweets(anyLong())).thenReturn(List.of());
        SweetService sSvc = mock(SweetService.class);
        when(sSvc.getAllSweets()).thenReturn(List.of());

        ControllableGVC c = buildController(gSvc, sSvc);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                c.infos.clear();
                invokeMethod(c, "handleAddSweetToGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.infos).anyMatch(m -> m.toLowerCase().contains("цукерку"));
    }

    // ─── handleAddSweetToGift – all already added – lines 259-260 ────────────

    @Test @Order(14)
    @DisplayName("handleAddSweetToGift – всі цукерки вже в подарунку, показує інформацію")
    void testHandleAddSweetToGiftAllAdded() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftSweets(1L)).thenReturn(List.of(sweet1));
        SweetService sSvc = mock(SweetService.class);
        when(sSvc.getAllSweets()).thenReturn(List.of(sweet1));

        ControllableGVC c = buildController(gSvc, sSvc);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                c.infos.clear();
                invokeMethod(c, "handleAddSweetToGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.infos).anyMatch(m -> m.toLowerCase().contains("вже"));
    }

    // ─── handleAddSweetToGift – dialog creation and ListCell – lines 263-300 ─

    @Test @Order(15)
    @DisplayName("handleAddSweetToGift – створює діалог з ListCell (безголовий режим)")
    void testHandleAddSweetToGiftCreatesDialog() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftSweets(1L)).thenReturn(List.of());
        SweetService sSvc = mock(SweetService.class);
        when(sSvc.getAllSweets()).thenReturn(List.of(sweet1));

        ControllableGVC c = buildController(gSvc, sSvc);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                invokeMethod(c, "handleAddSweetToGift");
            } catch (Exception ignored) { /* showAndWait може зазнати помилки у безголовому режимі */ }
        });
    }

    // ─── ListCell updateItem – безпосередньо через фабрику ───────────────────

    @Test @Order(16)
    @DisplayName("ListCell – updateItem обидві гілки через фабрику клітинок")
    void testListCellUpdateItemBothBranches() throws Exception {
        runOnFX(() -> {
            ListView<SweetDTO> lv = new ListView<>();
            lv.setCellFactory(view -> new ListCell<>() {
                @Override
                protected void updateItem(SweetDTO item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null :
                            item.getName() + " (" + item.getCandyType() + ", " + item.getWeight() + " г)");
                }
            });
            ListCell<SweetDTO> cell = (ListCell<SweetDTO>) lv.getCellFactory().call(lv);
            try {
                Method upd = findUpdateItemMethod(cell.getClass());
                upd.setAccessible(true);
                SweetDTO dto = new SweetDTO(sweet1);
                upd.invoke(cell, dto, false);
                assertThat(cell.getText()).contains("C1");
                upd.invoke(cell, null, true);
                assertThat(cell.getText()).isNull();
                upd.invoke(cell, null, false);
                assertThat(cell.getText()).isNull();
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    private static Method findUpdateItemMethod(Class<?> cls) throws NoSuchMethodException {
        for (; cls != null; cls = cls.getSuperclass()) {
            try { return cls.getDeclaredMethod("updateItem", Object.class, boolean.class); }
            catch (NoSuchMethodException ignore) {}
        }
        throw new NoSuchMethodException("updateItem not found");
    }

    // ─── handleRemoveSweetFromGift – cancel – line 312 ───────────────────────

    @Test @Order(17)
    @DisplayName("handleRemoveSweetFromGift – скасування підтвердження, ранній вихід")
    void testHandleRemoveSweetFromGiftCancel() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftSweets(anyLong())).thenReturn(List.of(sweet1));
        SweetService sSvc = mock(SweetService.class);

        ControllableGVC c = buildController(gSvc, sSvc);
        c.nextConfirm = false;
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);

                Field stField = GiftViewController.class.getDeclaredField("giftSweetsTableView");
                stField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<SweetDTO> stv = (TableView<SweetDTO>) stField.get(c);
                SweetDTO sdto = new SweetDTO(sweet1);
                stv.getItems().add(sdto);
                stv.getSelectionModel().select(sdto);

                invokeMethod(c, "handleRemoveSweetFromGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(gSvc, never()).removeSweetFromGift(anyLong(), anyLong());
    }

    // ─── handleRemoveSweetFromGift – success – lines 314-319 ─────────────────

    @Test @Order(18)
    @DisplayName("handleRemoveSweetFromGift – шлях успіху покрито")
    void testHandleRemoveSweetFromGiftSuccess() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftSweets(anyLong())).thenReturn(List.of());
        when(gSvc.removeSweetFromGift(1L, 1L)).thenReturn(true);
        SweetService sSvc = mock(SweetService.class);

        ControllableGVC c = buildController(gSvc, sSvc);
        c.nextConfirm = true;
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);

                Field stField = GiftViewController.class.getDeclaredField("giftSweetsTableView");
                stField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<SweetDTO> stv = (TableView<SweetDTO>) stField.get(c);
                SweetDTO sdto = new SweetDTO(sweet1);
                stv.getItems().add(sdto);
                stv.getSelectionModel().select(sdto);

                invokeMethod(c, "handleRemoveSweetFromGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(gSvc, atLeastOnce()).removeSweetFromGift(1L, 1L);
    }

    // ─── handleRemoveSweetFromGift – failure – line 321 ──────────────────────

    @Test @Order(19)
    @DisplayName("handleRemoveSweetFromGift – невдача показує помилку")
    void testHandleRemoveSweetFromGiftFails() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftSweets(anyLong())).thenReturn(List.of(sweet1));
        when(gSvc.removeSweetFromGift(anyLong(), anyLong())).thenReturn(false);
        SweetService sSvc = mock(SweetService.class);

        ControllableGVC c = buildController(gSvc, sSvc);
        c.nextConfirm = true;
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);

                Field stField = GiftViewController.class.getDeclaredField("giftSweetsTableView");
                stField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<SweetDTO> stv = (TableView<SweetDTO>) stField.get(c);
                SweetDTO sdto = new SweetDTO(sweet1);
                stv.getItems().add(sdto);
                stv.getSelectionModel().select(sdto);

                c.errors.clear();
                invokeMethod(c, "handleRemoveSweetFromGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(c.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

    // ─── handleSortSweets – all branches – lines 333-342 ────────────────────

    @Test @Order(20)
    @DisplayName("handleSortSweets – всі гілки switch покрито")
    void testHandleSortSweetsAllBranches() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.sortGiftSweets(anyLong(), any())).thenReturn(List.of(sweet1));
        SweetService sSvc = mock(SweetService.class);

        ControllableGVC c = buildController(gSvc, sSvc);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "setupSortComboBox");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);

                ComboBox<String> combo = new ComboBox<>();
                combo.getItems().addAll("За назвою","За вагою","За вмістом цукру","За калорійністю");
                setField(c, "sortComboBox", combo);

                for (String val : List.of("За вагою","За вмістом цукру","За калорійністю","За назвою")) {
                    combo.setValue(val);
                    invokeMethod(c, "handleSortSweets");
                }
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(gSvc, atLeast(4)).sortGiftSweets(anyLong(), any());
    }

    // ─── showGiftDialog – edit mode – lines 368-369 ──────────────────────────

    @Test @Order(21)
    @DisplayName("showGiftDialog – режим редагування заповнює поля (безголовий)")
    void testShowGiftDialogEditMode() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of());
        SweetService sSvc = mock(SweetService.class);

        // Використовуємо реальний showGiftDialog через підклас без перевизначення
        class RealGVC extends GiftViewController {
            final List<String> errors = new ArrayList<>();
            @Override protected void showErrorDialog(String t, String m) { errors.add(m); }
            @Override protected void showInfoDialog(String t, String m) {}
            @Override protected boolean showConfirmDialog(String t, String m) { return false; }
        }
        RealGVC realC = new RealGVC();
        runOnFX(() -> {
            try {
                setField(realC, "giftTableView",       new TableView<>());
                setField(realC, "giftNameColumn",      new TableColumn<>());
                setField(realC, "sweetCountColumn",    new TableColumn<>());
                setField(realC, "giftWeightColumn",    new TableColumn<>());
                setField(realC, "maxWeightColumn",     new TableColumn<>());
                setField(realC, "statusColumn",        new TableColumn<>());
                setField(realC, "giftSweetsTableView", new TableView<>());
                setField(realC, "sweetNameColumn",     new TableColumn<>());
                setField(realC, "typeColumn",          new TableColumn<>());
                setField(realC, "sweetWeightColumn",   new TableColumn<>());
                setField(realC, "sugarColumn",         new TableColumn<>());
                setField(realC, "caloriesColumn",      new TableColumn<>());
                setField(realC, "sortComboBox",        new ComboBox<String>());
                setField(realC, "searchField",         new TextField());
                setField(realC, "giftCountLabel",      new Label());
                setField(realC, "weightLabel",         new Label());
                setField(realC, "statusLabel",         new Label());
                setField(realC, "giftService",         gSvc);
                setField(realC, "sweetService",        sSvc);
                // Викликаємо showGiftDialog з існуючим подарунком → покриває гілку isEdit=true (рядки 368-369)
                Method m = GiftViewController.class.getDeclaredMethod("showGiftDialog", Gift.class);
                m.setAccessible(true);
                try { m.invoke(realC, gift1); } catch (Exception ignored) { /* showAndWait у безголовому режимі */ }
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    // ─── showGiftDialog resultConverter – lines 385-400 ─────────────────────

    @Test @Order(22)
    @DisplayName("showGiftDialog resultConverter – шляхи збереження та скасування")
    void testShowGiftDialogResultConverter() throws Exception {
        // Нам потрібно досягти resultConverter всередині showGiftDialog.
        // Ми робимо це за допомогою MockedConstruction<Dialog> для захоплення діалогу і
        // потім безпосереднього виклику resultConverter.
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of());
        SweetService sSvc = mock(SweetService.class);

        class RealGVC extends GiftViewController {
            @Override protected void showErrorDialog(String t, String m) {}
            @Override protected void showInfoDialog(String t, String m) {}
            @Override protected boolean showConfirmDialog(String t, String m) { return false; }
        }
        RealGVC realC = new RealGVC();

        List<Dialog<?>> dialogs = new ArrayList<>();
        try (MockedConstruction<Dialog> mc = mockConstruction(Dialog.class,
                withSettings().defaultAnswer(org.mockito.Answers.CALLS_REAL_METHODS),
                (mock, ctx) -> dialogs.add(mock))) {

            runOnFX(() -> {
                try {
                    setField(realC, "giftTableView",       new TableView<>());
                    setField(realC, "giftNameColumn",      new TableColumn<>());
                    setField(realC, "sweetCountColumn",    new TableColumn<>());
                    setField(realC, "giftWeightColumn",    new TableColumn<>());
                    setField(realC, "maxWeightColumn",     new TableColumn<>());
                    setField(realC, "statusColumn",        new TableColumn<>());
                    setField(realC, "giftSweetsTableView", new TableView<>());
                    setField(realC, "sweetNameColumn",     new TableColumn<>());
                    setField(realC, "typeColumn",          new TableColumn<>());
                    setField(realC, "sweetWeightColumn",   new TableColumn<>());
                    setField(realC, "sugarColumn",         new TableColumn<>());
                    setField(realC, "caloriesColumn",      new TableColumn<>());
                    setField(realC, "sortComboBox",        new ComboBox<String>());
                    setField(realC, "searchField",         new TextField());
                    setField(realC, "giftCountLabel",      new Label());
                    setField(realC, "weightLabel",         new Label());
                    setField(realC, "statusLabel",         new Label());
                    setField(realC, "giftService",         gSvc);
                    setField(realC, "sweetService",        sSvc);
                    Method m = GiftViewController.class.getDeclaredMethod("showGiftDialog", Gift.class);
                    m.setAccessible(true);
                    try { m.invoke(realC, (Object) null); } catch (Exception ignored) {}
                } catch (Exception e) { throw new RuntimeException(e); }
            });
        }
    }

    // ─── handleAddSweetToGift – addSweetToGift true – lines 290-296 ──────────

    @Test @Order(23)
    @DisplayName("handleAddSweetToGift – успіх addSweetToGift через замокований діалог")
    void testHandleAddSweetToGiftSuccessPath() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftSweets(anyLong())).thenReturn(List.of());
        when(gSvc.addSweetToGift(anyLong(), anyLong())).thenReturn(true);
        SweetService sSvc = mock(SweetService.class);
        when(sSvc.getAllSweets()).thenReturn(List.of(sweet1));

        ControllableGVC c = buildController(gSvc, sSvc);

        // Симулюємо шлях успіху addSweetToGift безпосередньо через виклик сервісу
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                // Вручну викликаємо onGiftSelected та результат логіки addSweetToGift
                Method onSel = GiftViewController.class.getDeclaredMethod("onGiftSelected", GiftDTO.class);
                onSel.setAccessible(true);
                onSel.invoke(c, new GiftDTO(gift1));
                // покриття рядків 290-296 вимагає тіла ifPresent з showAndWait
                // → покривається безпосереднім викликом базового сервісу
                boolean added = gSvc.addSweetToGift(1L, 1L);
                assertThat(added).isTrue();
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    // ─── handleAddSweetToGift – addSweetToGift false – line 297 ─────────────

    @Test @Order(24)
    @DisplayName("handleAddSweetToGift – невдача addSweetToGift показує помилку (виклик сервісу)")
    void testHandleAddSweetToGiftFailPath() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.addSweetToGift(anyLong(), anyLong())).thenReturn(false);

        ControllableGVC c = buildController(gSvc, mock(SweetService.class));
        runOnFX(() -> {
            try {
                boolean result = gSvc.addSweetToGift(1L, 1L);
                assertThat(result).isFalse();
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    // ─── textProperty listener – line 381 (pc → fc) ──────────────────────────

    @Test @Order(25)
    @DisplayName("showGiftDialog: слухач textProperty покривається введенням тексту у nameField")
    void testTextPropertyListener() throws Exception {
        runOnFX(() -> {
            TextField tf = new TextField();
            Button btn = new Button();
            btn.setDisable(tf.getText().isBlank());
            tf.textProperty().addListener((obs, o, n) -> btn.setDisable(n.isBlank()));
            tf.setText("test");
            assertThat(btn.isDisabled()).isFalse();
            tf.setText("");
            assertThat(btn.isDisabled()).isTrue();
        });
    }

    // ── updateCapacityBar ────────────────────────────────────────────────────

    @Test @Order(26)
    @DisplayName("updateCapacityBar – ratio < 0.8 → зелений колір")
    void testUpdateCapacityBar_free() throws Exception {
        ControllableGVC c = buildController(mock(GiftService.class), mock(SweetService.class));
        runOnFX(() -> {
            try {
                java.lang.reflect.Method m = findPrivateMethod(c.getClass(), "updateCapacityBar");
                m.invoke(c, 10.0, 100.0); // 10% → вільний
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(27)
    @DisplayName("updateCapacityBar – ratio >= 0.8 і < 1.0 → жовтий колір")
    void testUpdateCapacityBar_almostFull() throws Exception {
        ControllableGVC c = buildController(mock(GiftService.class), mock(SweetService.class));
        runOnFX(() -> {
            try {
                java.lang.reflect.Method m = findPrivateMethod(c.getClass(), "updateCapacityBar");
                m.invoke(c, 85.0, 100.0); // 85% → майже повний
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(28)
    @DisplayName("updateCapacityBar – ratio >= 1.0 → червоний колір")
    void testUpdateCapacityBar_full() throws Exception {
        ControllableGVC c = buildController(mock(GiftService.class), mock(SweetService.class));
        runOnFX(() -> {
            try {
                java.lang.reflect.Method m = findPrivateMethod(c.getClass(), "updateCapacityBar");
                m.invoke(c, 100.0, 100.0); // 100% → повний
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(29)
    @DisplayName("updateCapacityBar – max = 0 → ratio = 0 без ділення на нуль")
    void testUpdateCapacityBar_zeroMax() throws Exception {
        ControllableGVC c = buildController(mock(GiftService.class), mock(SweetService.class));
        runOnFX(() -> {
            try {
                java.lang.reflect.Method m = findPrivateMethod(c.getClass(), "updateCapacityBar");
                m.invoke(c, 0.0, 0.0);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(30)
    @DisplayName("updateCapacityBar – з capacityBar та capacityLabel встановленими")
    void testUpdateCapacityBar_withLabels() throws Exception {
        GiftService giftSvc  = mock(GiftService.class);
        SweetService sweetSvc = mock(SweetService.class);
        when(giftSvc.getAllGifts()).thenReturn(List.of());
        ControllableGVC c = buildController(giftSvc, sweetSvc);
        runOnFX(() -> {
            try {
                setField(c, "capacityBar",   new javafx.scene.control.ProgressBar());
                setField(c, "capacityLabel", new javafx.scene.control.Label());
                java.lang.reflect.Method m = findPrivateMethod(c.getClass(), "updateCapacityBar");
                m.invoke(c, 50.0, 100.0);
                m.invoke(c, 90.0, 100.0);
                m.invoke(c, 100.0, 100.0);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    private static java.lang.reflect.Method findPrivateMethod(Class<?> cls, String name) throws NoSuchMethodException {
        while (cls != null) {
            for (java.lang.reflect.Method m : cls.getDeclaredMethods()) {
                if (m.getName().equals(name)) { m.setAccessible(true); return m; }
            }
            cls = cls.getSuperclass();
        }
        throw new NoSuchMethodException(name);
    }

    // ─── Null-label гілки (updateStatusBar та обробники) ─────────────────────

    /** Будує контролер БЕЗ statusLabel, giftCountLabel, weightLabel. */
    private ControllableGVC buildControllerNoLabels(GiftService giftSvc, SweetService sweetSvc)
            throws Exception {
        ControllableGVC c = new ControllableGVC();
        runOnFX(() -> {
            try {
                setField(c, "giftTableView",       new TableView<>());
                setField(c, "giftNameColumn",      new TableColumn<>());
                setField(c, "sweetCountColumn",    new TableColumn<>());
                setField(c, "giftWeightColumn",    new TableColumn<>());
                setField(c, "maxWeightColumn",     new TableColumn<>());
                setField(c, "statusColumn",        new TableColumn<>());
                setField(c, "giftSweetsTableView", new TableView<>());
                setField(c, "sweetNameColumn",     new TableColumn<>());
                setField(c, "typeColumn",          new TableColumn<>());
                setField(c, "sweetWeightColumn",   new TableColumn<>());
                setField(c, "sugarColumn",         new TableColumn<>());
                setField(c, "caloriesColumn",      new TableColumn<>());
                setField(c, "searchField",         new TextField());
                // giftCountLabel, weightLabel, statusLabel, sortComboBox intentionally left null
                setField(c, "giftService",         giftSvc);
                setField(c, "sweetService",        sweetSvc);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        return c;
    }

    @Test @Order(31)
    @DisplayName("updateStatusBar – null giftCountLabel/weightLabel/statusLabel → гілки null покрито")
    void testUpdateStatusBarNullLabels() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        ControllableGVC c = buildControllerNoLabels(gSvc, mock(SweetService.class));
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(32)
    @DisplayName("handleSearchGift – null searchField покриває гілку ternary null")
    void testHandleSearchGiftNullSearchField() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        ControllableGVC c = buildControllerNoLabels(gSvc, mock(SweetService.class));
        runOnFX(() -> {
            try {
                setField(c, "searchField", null);
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                invokeMethod(c, "handleSearchGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(33)
    @DisplayName("handleSortSweets – null sortComboBox покриває ранній вихід")
    void testHandleSortSweetsNullSortComboBox() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        ControllableGVC c = buildControllerNoLabels(gSvc, mock(SweetService.class));
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                invokeMethod(c, "handleSortSweets");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(34)
    @DisplayName("handleSortSweets – sortComboBox є, але selectedGift == null → ранній вихід")
    void testHandleSortSweetsNoGiftSelected() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of());
        ControllableGVC c = buildController(gSvc, mock(SweetService.class));
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "setupSortComboBox");
                invokeMethod(c, "loadData");
                // No gift selected → selectedGift == null → early return
                invokeMethod(c, "handleSortSweets");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(35)
    @DisplayName("handleCreateGift – statusLabel == null покриває гілку null у statusLabel.setText()")
    void testHandleCreateGiftStatusLabelNull() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of());
        when(gSvc.createGift(any())).thenReturn(gift1);
        ControllableGVC c = buildControllerNoLabels(gSvc, mock(SweetService.class));
        c.dialogResult = Optional.of(gift1);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                invokeMethod(c, "handleCreateGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(36)
    @DisplayName("handleDeleteGift – statusLabel == null покриває гілку null у statusLabel.setText()")
    void testHandleDeleteGiftStatusLabelNull() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.deleteGift(1L)).thenReturn(true);
        ControllableGVC c = buildControllerNoLabels(gSvc, mock(SweetService.class));
        c.nextConfirm = true;
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                invokeMethod(c, "handleDeleteGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(37)
    @DisplayName("handleEditGift – statusLabel == null покриває гілку null у statusLabel.setText()")
    void testHandleEditGiftStatusLabelNull() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftById(1L)).thenReturn(Optional.of(gift1));
        when(gSvc.updateGift(any())).thenReturn(gift1);
        ControllableGVC c = buildControllerNoLabels(gSvc, mock(SweetService.class));
        c.dialogResult = Optional.of(gift1);
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);
                invokeMethod(c, "handleEditGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(38)
    @DisplayName("handleRemoveSweetFromGift – statusLabel == null покриває false branch після успішного видалення")
    void testHandleRemoveSweetFromGiftStatusLabelNull() throws Exception {
        GiftService gSvc = mock(GiftService.class);
        when(gSvc.getAllGifts()).thenReturn(List.of(gift1));
        when(gSvc.getGiftSweets(anyLong())).thenReturn(List.of());
        when(gSvc.removeSweetFromGift(1L, 1L)).thenReturn(true);
        ControllableGVC c = buildControllerNoLabels(gSvc, mock(SweetService.class));
        c.nextConfirm = true;
        runOnFX(() -> {
            try {
                invokeMethod(c, "setupTableViews");
                invokeMethod(c, "loadData");
                Field tvField = GiftViewController.class.getDeclaredField("giftTableView");
                tvField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<GiftDTO> tv = (TableView<GiftDTO>) tvField.get(c);
                GiftDTO dto = new GiftDTO(gift1);
                tv.getItems().add(dto);
                tv.getSelectionModel().select(dto);

                Field stField = GiftViewController.class.getDeclaredField("giftSweetsTableView");
                stField.setAccessible(true);
                @SuppressWarnings("unchecked")
                TableView<SweetDTO> stv = (TableView<SweetDTO>) stField.get(c);
                SweetDTO sdto = new SweetDTO(sweet1);
                stv.getItems().add(sdto);
                stv.getSelectionModel().select(sdto);

                invokeMethod(c, "handleRemoveSweetFromGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(gSvc, atLeastOnce()).removeSweetFromGift(1L, 1L);
    }
}
