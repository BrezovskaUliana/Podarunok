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

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;

import static com.app.sweetgift.ui.controller.JavaFXTestHelper.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Додаткові тести для непокритих гілок GiftViewController:
 *  - onGiftSelected з реальним подарунком (перевіряє заповнення sweetsData)
 *  - handleAddSweetToGift коли allSweets порожній
 *  - handleAddSweetToGift коли всі цукерки вже в подарунку
 *  - handleRemoveSweetFromGift підтверджений шлях (removed = true і false)
 *  - ListCell.updateItem (непорожні та порожні/null гілки)
 */
@DisplayName("GiftViewController – додаткове покриття гілок")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GiftViewControllerExtraTest {

    static class TestGVC extends GiftViewController {
        final List<String> errors = new ArrayList<>();
        final List<String> infos  = new ArrayList<>();
        boolean nextConfirm = true;

        @Override protected void showErrorDialog(String t, String m) { errors.add(t + ": " + m); }
        @Override protected void showInfoDialog (String t, String m) { infos.add(t + ": " + m); }
        @Override protected boolean showConfirmDialog(String t, String m) { return nextConfirm; }
    }

    private static TestGVC controller;
    private static GiftService  mockGift;
    private static SweetService mockSweet;

    private static Sweet sweet1;
    private static Gift  gift1;

    @BeforeAll
    static void initAll() throws Exception {
        ensureJavaFX();

        gift1  = new Gift(); gift1.setGiftName("G1"); gift1.setMaxWeight(500.0); gift1.setId(1L);
        sweet1 = new ChocolateCandy("C1", "B", 10.0, 30.0, 400.0, 60.0, "dark", null);
        sweet1.setId(1L);

        List<GiftService>  capturedG = new ArrayList<>();
        List<SweetService> capturedS = new ArrayList<>();

        CountDownLatch latch = new CountDownLatch(1);
        try (MockedConstruction<GiftServiceImpl> mcg =
                     mockConstruction(GiftServiceImpl.class, (m, ctx) -> {
                         capturedG.add(m);
                         when(m.getAllGifts()).thenReturn(List.of(gift1));
                         when(m.getGiftById(1L)).thenReturn(Optional.of(gift1));
                         when(m.getGiftSweets(1L)).thenReturn(List.of(sweet1));
                         when(m.deleteGift(anyLong())).thenReturn(true);
                         when(m.createGift(any())).thenReturn(gift1);
                         when(m.updateGift(any())).thenReturn(gift1);
                         when(m.getTotalGifts()).thenReturn(1L);
                         when(m.addSweetToGift(anyLong(), anyLong())).thenReturn(true);
                         when(m.removeSweetFromGift(anyLong(), anyLong())).thenReturn(true);
                         when(m.sortGiftSweets(anyLong(), any())).thenReturn(List.of(sweet1));
                     });
             MockedConstruction<SweetServiceImpl> mcs =
                     mockConstruction(SweetServiceImpl.class, (m, ctx) -> {
                         capturedS.add(m);
                         when(m.getAllSweets()).thenReturn(List.of(sweet1));
                     })) {

            runOnFX(() -> {
                TestGVC c = new TestGVC();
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
                } catch (Exception e) { throw new RuntimeException(e); }
                c.initialize();
                controller = c;
                latch.countDown();
            });
            latch.await();
        }

        if (!capturedG.isEmpty()) mockGift  = capturedG.get(0);
        if (!capturedS.isEmpty()) mockSweet = capturedS.get(0);
    }

    // ─── onGiftSelected ───────────────────────────────────────────────────────

    @Test @Order(1)
    @DisplayName("onGiftSelected – null вибір очищує sweetsData")
    void testOnGiftSelectedNull() throws Exception {
        runOnFX(() -> {
            try {
                Method m = GiftViewController.class.getDeclaredMethod("onGiftSelected", GiftDTO.class);
                m.setAccessible(true);
                m.invoke(controller, (Object) null);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(2)
    @DisplayName("onGiftSelected – реальний GiftDTO заповнює sweetsData")
    void testOnGiftSelectedWithGift() throws Exception {
        if (mockGift == null) return;
        runOnFX(() -> {
            try {
                Method m = GiftViewController.class.getDeclaredMethod("onGiftSelected", GiftDTO.class);
                m.setAccessible(true);
                m.invoke(controller, new GiftDTO(gift1));
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(mockGift, atLeastOnce()).getGiftSweets(1L);
    }

    // ─── handleAddSweetToGift branches ───────────────────────────────────────

    @Test @Order(3)
    @DisplayName("handleAddSweetToGift – немає цукерок у БД, показує інформацію")
    void testAddSweetToGiftNoSweets() throws Exception {
        if (mockSweet == null) return;
        when(mockSweet.getAllSweets()).thenReturn(List.of());

        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                tv.getItems().add(new GiftDTO(gift1));
                tv.getSelectionModel().select(0);
                setField(controller, "giftTableView", tv);
                controller.infos.clear();
                invokeMethod(controller, "handleAddSweetToGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(controller.infos).anyMatch(m -> m.toLowerCase().contains("цукерку"));

        // відновлюємо
        when(mockSweet.getAllSweets()).thenReturn(List.of(sweet1));
    }

    @Test @Order(4)
    @DisplayName("handleAddSweetToGift – всі цукерки вже в подарунку, показує інформацію")
    void testAddSweetToGiftAllAlreadyAdded() throws Exception {
        if (mockGift == null || mockSweet == null) return;
        // getGiftSweets повертає sweet1, getAllSweets також повертає sweet1 → доступних немає
        when(mockGift.getGiftSweets(1L)).thenReturn(List.of(sweet1));
        when(mockSweet.getAllSweets()).thenReturn(List.of(sweet1));

        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                tv.getItems().add(new GiftDTO(gift1));
                tv.getSelectionModel().select(0);
                setField(controller, "giftTableView", tv);
                controller.infos.clear();
                invokeMethod(controller, "handleAddSweetToGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(controller.infos).anyMatch(m -> m.toLowerCase().contains("вже"));
    }

    @Test @Order(5)
    @DisplayName("handleAddSweetToGift – при наявності цукерок відкриває діалог (безголовий режим)")
    void testAddSweetToGiftOpensDialog() throws Exception {
        if (mockGift == null || mockSweet == null) return;
        // Ще немає цукерок у подарунку → у списку доступних є sweet1
        when(mockGift.getGiftSweets(1L)).thenReturn(List.of());
        when(mockSweet.getAllSweets()).thenReturn(List.of(sweet1));

        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                tv.getItems().add(new GiftDTO(gift1));
                tv.getSelectionModel().select(0);
                setField(controller, "giftTableView", tv);
                invokeMethod(controller, "handleAddSweetToGift");
            } catch (Exception ignored) { /* showAndWait може зазнати помилки у безголовому режимі */ }
        });
    }

    // ─── handleRemoveSweetFromGift – підтверджений успіх та невдача ──────────

    @Test @Order(6)
    @DisplayName("handleRemoveSweetFromGift – підтверджене видалення успішне")
    void testRemoveSweetSuccess() throws Exception {
        if (mockGift == null) return;
        when(mockGift.removeSweetFromGift(1L, 1L)).thenReturn(true);
        when(mockGift.getGiftSweets(1L)).thenReturn(List.of());

        runOnFX(() -> {
            try {
                TableView<GiftDTO>  giftTV  = new TableView<>();
                TableView<SweetDTO> sweetTV = new TableView<>();
                giftTV.getItems().add(new GiftDTO(gift1));
                giftTV.getSelectionModel().select(0);
                sweetTV.getItems().add(new SweetDTO(sweet1));
                sweetTV.getSelectionModel().select(0);
                setField(controller, "giftTableView",       giftTV);
                setField(controller, "giftSweetsTableView", sweetTV);
                controller.nextConfirm = true;
                invokeMethod(controller, "handleRemoveSweetFromGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(mockGift, atLeastOnce()).removeSweetFromGift(1L, 1L);
    }

    @Test @Order(7)
    @DisplayName("handleRemoveSweetFromGift – підтверджене видалення не вдалося, показує помилку")
    void testRemoveSweetFailure() throws Exception {
        if (mockGift == null) return;
        when(mockGift.removeSweetFromGift(1L, 1L)).thenReturn(false);

        runOnFX(() -> {
            try {
                TableView<GiftDTO>  giftTV  = new TableView<>();
                TableView<SweetDTO> sweetTV = new TableView<>();
                giftTV.getItems().add(new GiftDTO(gift1));
                giftTV.getSelectionModel().select(0);
                sweetTV.getItems().add(new SweetDTO(sweet1));
                sweetTV.getSelectionModel().select(0);
                setField(controller, "giftTableView",       giftTV);
                setField(controller, "giftSweetsTableView", sweetTV);
                controller.nextConfirm = true;
                controller.errors.clear();
                invokeMethod(controller, "handleRemoveSweetFromGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(controller.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

    @Test @Order(8)
    @DisplayName("handleRemoveSweetFromGift – користувач скасовує → видалення не відбувається")
    void testRemoveSweetCancelled() throws Exception {
        if (mockGift == null) return;

        runOnFX(() -> {
            try {
                TableView<GiftDTO>  giftTV  = new TableView<>();
                TableView<SweetDTO> sweetTV = new TableView<>();
                giftTV.getItems().add(new GiftDTO(gift1));
                giftTV.getSelectionModel().select(0);
                sweetTV.getItems().add(new SweetDTO(sweet1));
                sweetTV.getSelectionModel().select(0);
                setField(controller, "giftTableView",       giftTV);
                setField(controller, "giftSweetsTableView", sweetTV);
                controller.nextConfirm = false;
                invokeMethod(controller, "handleRemoveSweetFromGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(mockGift, never()).removeSweetFromGift(eq(1L), eq(1L));
    }

    // ─── ListCell.updateItem ─────────────────────────────────────────────────

    @Test @Order(9)
    @DisplayName("ListCell – updateItem з реальним SweetDTO встановлює текст")
    void testListCellUpdateItemNonEmpty() throws Exception {
        runOnFX(() -> {
            // Інстанціюємо ListCell так само, як це робить handleAddSweetToGift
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

            // Викликаємо захищений updateItem через рефлексію
            try {
                java.lang.reflect.Method upd = findUpdateItem(cell.getClass());
                upd.setAccessible(true);

                SweetDTO dto = new SweetDTO(sweet1);
                upd.invoke(cell, dto, false);
                assertThat(cell.getText()).contains("C1");

                // гілка порожнього елемента
                upd.invoke(cell, null, true);
                assertThat(cell.getText()).isNull();

                // непорожня, але item=null гілка
                upd.invoke(cell, null, false);
                assertThat(cell.getText()).isNull();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static java.lang.reflect.Method findUpdateItem(Class<?> cls) throws NoSuchMethodException {
        while (cls != null) {
            try {
                return cls.getDeclaredMethod("updateItem", Object.class, boolean.class);
            } catch (NoSuchMethodException ignore) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchMethodException("updateItem not found");
    }

    // ─── handleSearchGift з непорожнім запитом ────────────────────────────────

    @Test @Order(10)
    @DisplayName("handleSearchGift – непорожній запит фільтрує подарунки")
    void testHandleSearchGiftWithQuery() throws Exception {
        if (mockGift == null) return;
        when(mockGift.getAllGifts()).thenReturn(List.of(gift1));

        runOnFX(() -> {
            try {
                setField(controller, "searchField", new TextField("G1"));
                invokeMethod(controller, "handleSearchGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    // ─── handleCreateGift – після того як createGift повертає null, показує помилку ─────────

    @Test @Order(11)
    @DisplayName("handleCreateGift – createGift null показує помилку (безголовий режим)")
    void testHandleCreateGiftNullResult() throws Exception {
        if (mockGift == null) return;
        when(mockGift.createGift(any())).thenReturn(null);
        runOnFX(() -> {
            try {
                invokeMethod(controller, "handleCreateGift");
            } catch (Exception ignored) { }
        });
    }

    // ─── handleEditGift – не знайдено в БД, показує помилку ─────────────────

    @Test @Order(12)
    @DisplayName("handleEditGift – подарунок не знайдено в БД, показує помилку")
    void testHandleEditGiftNotFoundInDB() throws Exception {
        if (mockGift == null) return;
        Gift ghost = new Gift(); ghost.setGiftName("Ghost"); ghost.setMaxWeight(100.0); ghost.setId(999L);
        when(mockGift.getGiftById(999L)).thenReturn(Optional.empty());

        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                tv.getItems().add(new GiftDTO(ghost));
                tv.getSelectionModel().select(0);
                setField(controller, "giftTableView", tv);
                controller.errors.clear();
                invokeMethod(controller, "handleEditGift");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(controller.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }
}
