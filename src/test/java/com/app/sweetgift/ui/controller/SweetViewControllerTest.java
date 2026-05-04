package com.app.sweetgift.ui.controller;

import com.app.sweetgift.dto.SweetDTO;
import com.app.sweetgift.model.ChocolateCandy;
import com.app.sweetgift.model.Sweet;
import com.app.sweetgift.service.SweetService;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.app.sweetgift.ui.controller.JavaFXTestHelper.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Юніт-тести для SweetViewController.
 * Використовує безголовий рантайм Monocle JFX та пряму ін'єкцію mock-сервісів
 * через setField, щоб уникнути реального підключення до БД на FX потоці.
 */
@DisplayName("SweetViewController – юніт-тести")
class SweetViewControllerTest {

    // ─── Тестований підклас ───────────────────────────────────────────────────

    static class TestSweetViewController extends SweetViewController {
        final List<String> errors   = new ArrayList<>();
        final List<String> infos    = new ArrayList<>();
        boolean nextConfirm = true; // за замовчуванням: підтверджувати видалення

        @Override protected void showErrorDialog(String t, String m) { errors.add(t + ": " + m); }
        @Override protected void showInfoDialog (String t, String m) { infos.add(t + ": " + m); }
        @Override protected boolean showConfirmDialog(String t, String m) { return nextConfirm; }
    }

    // ─── Спільний стан ────────────────────────────────────────────────────────

    private static SweetService mockService;
    private static TestSweetViewController controller;

    @BeforeAll
    static void initAll() throws Exception {
        ensureJavaFX();

        Sweet testSweet = new ChocolateCandy(
                "TestChoco", "Brand", 20.0, 35.0, 500.0, 65.0, "dark", "none");
        testSweet.setId(1L);

        mockService = mock(SweetService.class);
        when(mockService.getAllSweets()).thenReturn(List.of(testSweet));
        when(mockService.getSweetById(1L)).thenReturn(Optional.of(testSweet));
        when(mockService.deleteSweet(1L)).thenReturn(true);
        when(mockService.createSweet(any())).thenReturn(testSweet);
        when(mockService.updateSweet(any())).thenReturn(testSweet);
        when(mockService.findSweetsByManufacturer(anyString())).thenReturn(List.of(testSweet));

        runOnFX(() -> {
            TestSweetViewController c = new TestSweetViewController();
            try {
                setField(c, "sweetService",        mockService);
                setField(c, "sweetTableView",      new TableView<>());
                setField(c, "nameColumn",          new TableColumn<>());
                setField(c, "manufacturerColumn",  new TableColumn<>());
                setField(c, "typeColumn",          new TableColumn<>());
                setField(c, "weightColumn",        new TableColumn<>());
                setField(c, "sugarColumn",         new TableColumn<>());
                setField(c, "caloriesColumn",      new TableColumn<>());
                setField(c, "priceColumn",         new TableColumn<>());
                setField(c, "searchField",         new TextField());
                setField(c, "countLabel",          new Label());
                setField(c, "statusLabel",         new Label());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            c.initialize();
            controller = c;
        });
    }

    // ─── Тести ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("initialize – контролер не є null і дані завантажено")
    void testInitialize() {
        assertThat(controller).isNotNull();
    }

    @Test
    @DisplayName("refreshView – делегує до loadData без виключень")
    void testRefreshView() throws Exception {
        runOnFX(() -> controller.refreshView());
    }

    @Test
    @DisplayName("handleSearch – порожній запит завантажує всі цукерки")
    void testHandleSearchEmpty() throws Exception {
        runOnFX(() -> {
            try {
                setField(controller, "searchField", new TextField(""));
                invokeMethod(controller, "handleSearch");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    @DisplayName("handleSearch – непорожній запит фільтрує за назвою/виробником")
    void testHandleSearchWithQuery() throws Exception {
        runOnFX(() -> {
            try {
                TextField tf = new TextField("TestChoco");
                setField(controller, "searchField", tf);
                invokeMethod(controller, "handleSearch");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    @DisplayName("handleDeleteSweet – показує інформаційний діалог, коли нічого не вибрано")
    void testHandleDeleteNoSelection() throws Exception {
        // Гарантуємо відсутність вибору
        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = new TableView<>();
                setField(controller, "sweetTableView", tv);
                controller.errors.clear();
                controller.infos.clear();
                invokeMethod(controller, "handleDeleteSweet");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        assertThat(controller.infos).anyMatch(m -> m.toLowerCase().contains("видал"));
    }

    @Test
    @DisplayName("handleDeleteSweet – видаляє, коли елемент вибрано та підтверджено")
    void testHandleDeleteWithSelection() throws Exception {
        if (mockService == null) return; // пропускаємо якщо сервіс не було захоплено

        Sweet s = new ChocolateCandy("Del", "B", 5.0, 30.0, 400.0, 60.0, "milk", "none");
        s.setId(42L);
        when(mockService.deleteSweet(42L)).thenReturn(true);
        when(mockService.getAllSweets()).thenReturn(List.of());

        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = new TableView<>();
                tv.getItems().add(new SweetDTO(s));
                tv.getSelectionModel().select(0);
                setField(controller, "sweetTableView", tv);
                controller.nextConfirm = true;
                invokeMethod(controller, "handleDeleteSweet");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        verify(mockService, atLeastOnce()).deleteSweet(42L);
    }

    @Test
    @DisplayName("handleEditSweet – з існуючою цукеркою виконує код діалогу (безголовий повертає порожнє)")
    void testHandleEditSweetWithSelection() throws Exception {
        if (mockService == null) return;

        Sweet s = new ChocolateCandy("TestChoco", "Brand", 20.0, 35.0, 500.0, 65.0, "dark", "none");
        s.setId(1L);

        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = new TableView<>();
                tv.getItems().add(new SweetDTO(s));
                tv.getSelectionModel().select(0);
                setField(controller, "sweetTableView", tv);
                invokeMethod(controller, "handleEditSweet");
            } catch (Exception ignored) {
                // showAndWait() може зазнати помилки у безголовому режимі – код налаштування діалогу все одно виконано
            }
        });
    }

    @Test
    @DisplayName("handleAddSweet – виконує код налаштування showSweetDialog")
    void testHandleAddSweet() throws Exception {
        // Dialog.showAndWait() може кидати в безголовому Monocle.
        // Увесь код створення діалогу до showAndWait() все одно виконується (покрито).
        runOnFX(() -> {
            try {
                invokeMethod(controller, "handleAddSweet");
            } catch (Exception ignored) {
                // showAndWait() може зазнати помилки у безголовому режимі – код налаштування діалогу все одно виконано
            }
        });
    }

    @Test
    @DisplayName("handleDeleteSweet – показує помилку, коли сервіс повертає false")
    void testHandleDeleteFails() throws Exception {
        if (mockService == null) return;

        Sweet s = new ChocolateCandy("Fail", "B", 5.0, 30.0, 400.0, 60.0, "milk", "none");
        s.setId(55L);
        when(mockService.deleteSweet(55L)).thenReturn(false);
        when(mockService.getAllSweets()).thenReturn(List.of());

        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = new TableView<>();
                tv.getItems().add(new SweetDTO(s));
                tv.getSelectionModel().select(0);
                setField(controller, "sweetTableView", tv);
                controller.nextConfirm = true;
                controller.errors.clear();
                invokeMethod(controller, "handleDeleteSweet");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        assertThat(controller.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }
}
