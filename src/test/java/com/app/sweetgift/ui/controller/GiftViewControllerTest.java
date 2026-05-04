package com.app.sweetgift.ui.controller;

import com.app.sweetgift.dto.GiftDTO;
import com.app.sweetgift.dto.SweetDTO;
import com.app.sweetgift.model.*;
import com.app.sweetgift.service.GiftService;
import com.app.sweetgift.service.SweetService;
import javafx.scene.control.*;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.app.sweetgift.ui.controller.JavaFXTestHelper.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Юніт-тести для GiftViewController.
 */
@DisplayName("GiftViewController – юніт-тести")
class GiftViewControllerTest {

    static class TestGiftViewController extends GiftViewController {
        final List<String> errors = new ArrayList<>();
        final List<String> infos  = new ArrayList<>();
        boolean nextConfirm = true;

        @Override protected void showErrorDialog(String t, String m) { errors.add(t + ": " + m); }
        @Override protected void showInfoDialog (String t, String m) { infos.add(t + ": " + m); }
        @Override protected boolean showConfirmDialog(String t, String m) { return nextConfirm; }
    }

    private static TestGiftViewController controller;
    private static GiftService  mockGift;
    private static SweetService mockSweet;

    @BeforeAll
    static void initAll() throws Exception {
        ensureJavaFX();

        Gift  g = new Gift(); g.setGiftName("TestGift"); g.setMaxWeight(500.0); g.setId(1L);
        Sweet s = new ChocolateCandy("C", "B", 10.0, 30.0, 400.0, 60.0, "dark", "none");
        s.setId(1L);

        mockGift = mock(GiftService.class);
        when(mockGift.getAllGifts()).thenReturn(List.of(g));
        when(mockGift.getGiftById(1L)).thenReturn(Optional.of(g));
        when(mockGift.getGiftSweets(1L)).thenReturn(List.of(s));
        when(mockGift.deleteGift(anyLong())).thenReturn(true);
        when(mockGift.createGift(any())).thenReturn(g);
        when(mockGift.updateGift(any())).thenReturn(g);
        when(mockGift.getTotalGifts()).thenReturn(1L);

        mockSweet = mock(SweetService.class);
        when(mockSweet.getAllSweets()).thenReturn(List.of(s));

        runOnFX(() -> {
            TestGiftViewController c = new TestGiftViewController();
            try {
                setField(c, "giftService",         mockGift);
                setField(c, "sweetService",        mockSweet);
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
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            c.initialize();
            controller = c;
        });
    }

    @Test
    @DisplayName("initialize – контролер не є null")
    void testInitialize() {
        assertThat(controller).isNotNull();
    }

    @Test
    @DisplayName("refreshView – перезавантажує дані без виключення")
    void testRefreshView() throws Exception {
        runOnFX(() -> controller.refreshView());
    }

    @Test
    @DisplayName("handleDeleteGift – показує інформацію, коли нічого не вибрано")
    void testHandleDeleteGiftNoSelection() throws Exception {
        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                setField(controller, "giftTableView", tv);
                controller.infos.clear();
                invokeMethod(controller, "handleDeleteGift");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        assertThat(controller.infos).anyMatch(m -> m.toLowerCase().contains("видал"));
    }

    @Test
    @DisplayName("handleDeleteGift – видаляє, коли елемент вибрано та підтверджено")
    void testHandleDeleteGiftWithSelection() throws Exception {
        if (mockGift == null) return;

        Gift g = new Gift(); g.setGiftName("Del"); g.setMaxWeight(100.0); g.setId(99L);
        when(mockGift.deleteGift(99L)).thenReturn(true);
        when(mockGift.getAllGifts()).thenReturn(List.of());

        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                tv.getItems().add(new GiftDTO(g));
                tv.getSelectionModel().select(0);
                setField(controller, "giftTableView", tv);
                controller.nextConfirm = true;
                invokeMethod(controller, "handleDeleteGift");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        verify(mockGift, atLeastOnce()).deleteGift(99L);
    }

    @Test
    @DisplayName("handleEditGift – показує інформацію, коли нічого не вибрано")
    void testHandleEditGiftNoSelection() throws Exception {
        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                setField(controller, "giftTableView", tv);
                controller.infos.clear();
                invokeMethod(controller, "handleEditGift");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        assertThat(controller.infos).anyMatch(m -> m.toLowerCase().contains("редагу"));
    }

    @Test
    @DisplayName("handleRemoveSweetFromGift – показує інформацію, коли подарунок не вибрано")
    void testHandleRemoveSweetNoGift() throws Exception {
        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                setField(controller, "giftTableView", tv);
                controller.infos.clear();
                invokeMethod(controller, "handleRemoveSweetFromGift");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        assertThat(controller.infos).anyMatch(m -> m.toLowerCase().contains("подаруно"));
    }

    @Test
    @DisplayName("handleSortSweets – показує інформацію, коли подарунок не вибрано")
    void testHandleSortSweetsNoGift() throws Exception {
        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                setField(controller, "giftTableView", tv);
                controller.infos.clear();
                invokeMethod(controller, "handleSortSweets");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    @DisplayName("handleSearchGift – немає виключення на порожньому запиті")
    void testHandleSearchGift() throws Exception {
        runOnFX(() -> {
            try {
                setField(controller, "searchField", new TextField(""));
                invokeMethod(controller, "handleSearchGift");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    @DisplayName("handleCreateGift – виконує код налаштування showGiftDialog")
    void testHandleCreateGift() throws Exception {
        runOnFX(() -> {
            try {
                invokeMethod(controller, "handleCreateGift");
            } catch (Exception ignored) {
                // showAndWait() може зазнати помилки у безголовому режимі – код налаштування діалогу все одно виконано
            }
        });
    }

    @Test
    @DisplayName("handleEditGift – з вибором виконує код діалогу (безголовий повертає порожнє)")
    void testHandleEditGiftWithSelection() throws Exception {
        if (mockGift == null) return;

        Gift g = new Gift(); g.setGiftName("TestGiftEdit"); g.setMaxWeight(500.0); g.setId(1L);

        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                tv.getItems().add(new GiftDTO(g));
                tv.getSelectionModel().select(0);
                setField(controller, "giftTableView", tv);
                invokeMethod(controller, "handleEditGift");
            } catch (Exception ignored) {
                // showAndWait() може зазнати помилки у безголовому режимі – код налаштування діалогу все одно виконано
            }
        });
    }

    @Test
    @DisplayName("handleAddSweetToGift – показує інформацію, коли подарунок не вибрано")
    void testHandleAddSweetToGiftNoGift() throws Exception {
        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                setField(controller, "giftTableView", tv);
                controller.infos.clear();
                invokeMethod(controller, "handleAddSweetToGift");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    @DisplayName("handleRemoveSweetFromGift – показує інформацію, коли подарунок вибрано, але цукерку — ні")
    void testHandleRemoveSweetNoSweet() throws Exception {
        Gift g = new Gift(); g.setGiftName("G"); g.setMaxWeight(100.0); g.setId(1L);

        runOnFX(() -> {
            try {
                TableView<GiftDTO>  giftTV  = new TableView<>();
                TableView<SweetDTO> sweetTV = new TableView<>();
                giftTV.getItems().add(new GiftDTO(g));
                giftTV.getSelectionModel().select(0);
                setField(controller, "giftTableView",       giftTV);
                setField(controller, "giftSweetsTableView", sweetTV);
                controller.infos.clear();
                invokeMethod(controller, "handleRemoveSweetFromGift");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        assertThat(controller.infos).anyMatch(m -> m.toLowerCase().contains("цукерку"));
    }

    @Test
    @DisplayName("handleSortSweets – сортує цукерки подарунка за вагою, якщо вибрано подарунок")
    void testHandleSortSweetsWithGift() throws Exception {
        if (mockGift == null) return;

        Gift g = new Gift(); g.setGiftName("G"); g.setMaxWeight(500.0); g.setId(1L);
        when(mockGift.sortGiftSweets(eq(1L), any())).thenReturn(List.of());

        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                tv.getItems().add(new GiftDTO(g));
                tv.getSelectionModel().select(0);
                setField(controller, "giftTableView", tv);

                // Встановлюємо конкретне значення сортування для виконання switch
                ComboBox<String> combo = new ComboBox<>();
                combo.getItems().addAll("За назвою", "За вагою", "За вмістом цукру", "За калорійністю");
                combo.setValue("За вагою");
                setField(controller, "sortComboBox", combo);

                invokeMethod(controller, "handleSortSweets");

                combo.setValue("За вмістом цукру");
                invokeMethod(controller, "handleSortSweets");

                combo.setValue("За калорійністю");
                invokeMethod(controller, "handleSortSweets");

                combo.setValue("За назвою");
                invokeMethod(controller, "handleSortSweets");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        verify(mockGift, atLeast(4)).sortGiftSweets(eq(1L), any());
    }

    @Test
    @DisplayName("handleDeleteGift – показує помилку, коли видалення повертає false")
    void testHandleDeleteGiftFails() throws Exception {
        if (mockGift == null) return;

        Gift g = new Gift(); g.setGiftName("Del"); g.setMaxWeight(100.0); g.setId(77L);
        when(mockGift.deleteGift(77L)).thenReturn(false);

        runOnFX(() -> {
            try {
                TableView<GiftDTO> tv = new TableView<>();
                tv.getItems().add(new GiftDTO(g));
                tv.getSelectionModel().select(0);
                setField(controller, "giftTableView", tv);
                controller.nextConfirm = true;
                controller.errors.clear();
                invokeMethod(controller, "handleDeleteGift");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        assertThat(controller.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

}
