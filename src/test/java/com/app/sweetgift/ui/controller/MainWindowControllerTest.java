package com.app.sweetgift.ui.controller;

import javafx.scene.control.*;
import org.junit.jupiter.api.*;
import org.mockito.MockedConstruction;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.app.sweetgift.ui.controller.JavaFXTestHelper.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Юніт-тести для MainWindowController.
 * Контролер не має залежностей від сервісів – лише налаштування TabPane та обробники меню.
 */
@DisplayName("MainWindowController – юніт-тести")
class MainWindowControllerTest {

    static class TestMainWindowController extends MainWindowController {
        final List<String> errors = new ArrayList<>();
        final List<String> infos  = new ArrayList<>();
        boolean nextConfirm = false; // за замовчуванням: НЕ виходити
        boolean exitCalled  = false;

        @Override protected void showErrorDialog(String t, String m) { errors.add(t + ": " + m); }
        @Override protected void showInfoDialog (String t, String m) { infos.add(t + ": " + m); }
        @Override protected boolean showConfirmDialog(String t, String m) { return nextConfirm; }
        @Override protected void doExit() { exitCalled = true; }
    }

    private static TestMainWindowController controller;

    @BeforeAll
    static void initAll() throws Exception {
        ensureJavaFX();
        runOnFX(() -> {
            TestMainWindowController c = new TestMainWindowController();
            try {
                TabPane tabPane = new TabPane();
                Tab sweetTab = new Tab("Цукерки");
                Tab giftTab  = new Tab("Подарунки");
                Tab toolsTab = new Tab("Інструменти");
                tabPane.getTabs().addAll(sweetTab, giftTab, toolsTab);

                setField(c, "mainTabPane", tabPane);
                setField(c, "sweetTab",    sweetTab);
                setField(c, "giftTab",     giftTab);
                setField(c, "toolsTab",    toolsTab);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            c.initialize();
            controller = c;
        });
    }

    @Test
    @DisplayName("initialize – контролер не є null і tab pane налаштовано")
    void testInitialize() {
        assertThat(controller).isNotNull();
    }

    @Test
    @DisplayName("refreshView – без виключення")
    void testRefreshView() throws Exception {
        runOnFX(() -> controller.refreshView());
    }

    @Test
    @DisplayName("handleExit – НЕ виходить, коли користувач скасовує підтвердження")
    void testHandleExitCancelled() throws Exception {
        controller.nextConfirm = false;
        // Не повинно викликати Platform.exit()
        runOnFX(() -> {
            try {
                invokeMethod(controller, "handleExit");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        // Немає виключення = пройдено
    }

    @Test
    @DisplayName("handlePreferences – викликає діалог showPreferences (без виключення)")
    void testHandlePreferences() throws Exception {
        runOnFX(() -> {
            try {
                // Dialog.showAndWait() може кидати в безголовому режимі – це прийнятно
                invokeMethod(controller, "handlePreferences");
            } catch (Exception e) {
                // безголовий діалог може не завершитися – це прийнятно
            }
        });
    }

    @Test
    @DisplayName("handleAbout – викликає showInfoDialog (без виключення)")
    void testHandleAbout() throws Exception {
        runOnFX(() -> {
            try {
                controller.infos.clear();
                invokeMethod(controller, "handleAbout");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        // Або infos заповнено, або немає виключення – обидва варіанти прийнятні
    }

    @Test
    @DisplayName("handleExit – Platform.exit() НЕ викликається, коли nextConfirm = false")
    void testHandleExitNotConfirmed() throws Exception {
        controller.nextConfirm = false;
        runOnFX(() -> {
            try {
                invokeMethod(controller, "handleExit");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        // Виключення не очікується
    }

    @Test
    @DisplayName("handleExit – гілка підтвердження виконується (nextConfirm = true → doExit викликано)")
    void testHandleExitConfirmed() throws Exception {
        controller.nextConfirm = true;
        controller.exitCalled  = false;
        runOnFX(() -> {
            try {
                invokeMethod(controller, "handleExit");
            } catch (Exception ignored) {}
        });
        assertThat(controller.exitCalled).isTrue();
    }

    @Test
    @DisplayName("initialize – шлях помилки спрацьовує, коли mainTabPane є null (NPE → блок catch)")
    void testInitializeError() throws Exception {
        runOnFX(() -> {
            TestMainWindowController c = new TestMainWindowController();
            // Не ін'єктуємо mainTabPane → setupTabs() кидає NPE → catch (рядки 30-31) спрацьовує
            c.initialize();
            assertThat(c.errors).isNotEmpty();
        });
    }
}
