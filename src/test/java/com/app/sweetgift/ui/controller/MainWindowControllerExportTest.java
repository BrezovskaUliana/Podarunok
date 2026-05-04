package com.app.sweetgift.ui.controller;

import com.app.sweetgift.model.ChocolateCandy;
import com.app.sweetgift.model.Gift;
import com.app.sweetgift.model.Sweet;
import com.app.sweetgift.service.impl.GiftServiceImpl;
import com.app.sweetgift.service.impl.SweetServiceImpl;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.*;
import org.mockito.MockedConstruction;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static com.app.sweetgift.ui.controller.JavaFXTestHelper.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Покриття file-dialog хендлерів та методу saveImported для MainWindowController.
 */
@DisplayName("MainWindowController – тести export/import та saveImported")
class MainWindowControllerExportTest {

    static class TestMWC extends MainWindowController {
        final List<String> errors  = new ArrayList<>();
        final List<String> infos   = new ArrayList<>();
        boolean nextConfirm = true;
        File    nextFile    = null;

        @Override protected void showErrorDialog(String t, String m) { errors.add(t + ": " + m); }
        @Override protected void showInfoDialog (String t, String m) { infos.add(t + ": " + m); }
        @Override protected boolean showConfirmDialog(String t, String m) { return nextConfirm; }
        @Override protected File chooseFile(boolean open, String desc, String ext, String initName) { return nextFile; }
    }

    private static TestMWC controller;
    private static Path   tmpDir;
    private static Stage  testStage;

    @BeforeAll
    static void initAll() throws Exception {
        ensureJavaFX();
        tmpDir = Files.createTempDirectory("mwc_test");
        runOnFX(() -> {
            TestMWC c = new TestMWC();
            try {
                TabPane tabPane = new TabPane();
                setField(c, "mainTabPane", tabPane);

                testStage = new Stage();
                testStage.setScene(new Scene(new VBox(tabPane), 200, 200));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            c.initialize();
            controller = c;
        });
    }

    // ── saveImported ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("saveImported – порожній список показує info-діалог і повертається")
    void saveImported_empty() throws Exception {
        Method m = findMethod(MainWindowController.class, "saveImported", List.class);
        controller.infos.clear();
        runOnFX(() -> { try { m.invoke(controller, List.of()); } catch (Exception e) { throw new RuntimeException(e); } });
        assertThat(controller.infos).anyMatch(s -> s.contains("Імпорт"));
    }

    @Test
    @DisplayName("saveImported – підтвердження відхилено → метод завершується без збереження")
    void saveImported_confirmFalse() throws Exception {
        controller.nextConfirm = false;
        Method m = findMethod(MainWindowController.class, "saveImported", List.class);
        controller.infos.clear();
        ChocolateCandy sweet = candy();
        runOnFX(() -> { try { m.invoke(controller, List.of(sweet)); } catch (Exception e) { throw new RuntimeException(e); } });
        assertThat(controller.infos).isEmpty();
    }

    @Test
    @DisplayName("saveImported – підтвердження прийнято → цукерки зберігаються і показується info")
    void saveImported_confirmTrue() throws Exception {
        controller.nextConfirm = true;
        controller.infos.clear();
        ChocolateCandy sweet = candy();
        try (MockedConstruction<SweetServiceImpl> mcs = mockConstruction(SweetServiceImpl.class, (mk, ctx) ->
                when(mk.createSweet(any())).thenReturn(sweet))) {
            Method m = findMethod(MainWindowController.class, "saveImported", List.class);
            runOnFX(() -> { try { m.invoke(controller, List.of(sweet)); } catch (Exception e) { throw new RuntimeException(e); } });
        }
        assertThat(controller.infos).anyMatch(s -> s.contains("Імпортовано"));
    }

    @Test
    @DisplayName("saveImported – підтвердження прийнято і два елементи → показує info-діалог")
    void saveImported_createReturnsNull() throws Exception {
        controller.nextConfirm = true;
        controller.infos.clear();
        ChocolateCandy sweet = candy();
        Method m = findMethod(MainWindowController.class, "saveImported", List.class);
        runOnFX(() -> { try { m.invoke(controller, List.of(sweet, sweet)); } catch (Exception e) { throw new RuntimeException(e); } });
        assertThat(controller.infos).anyMatch(s -> s.contains("Імпортовано"));
    }

    // ── handleExportJSON ──────────────────────────────────────────────────────

    @Test
    @DisplayName("handleExportJSON – chooseFile повертає null → ранній вихід")
    void handleExportJSON_cancelled() throws Exception {
        controller.nextFile = null;
        runOnFX(() -> { try { invokeMethod(controller, "handleExportJSON"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test
    @DisplayName("handleExportJSON – повний шлях з тимчасовим файлом")
    void handleExportJSON_success() throws Exception {
        File tmp = tmpDir.resolve("export.json").toFile();
        controller.nextFile = tmp;
        controller.infos.clear();
        try (MockedConstruction<SweetServiceImpl> mcs = mockConstruction(SweetServiceImpl.class, (m, ctx) ->
                when(m.getAllSweets()).thenReturn(List.of()));
             MockedConstruction<GiftServiceImpl> mcg = mockConstruction(GiftServiceImpl.class, (m, ctx) -> {
                when(m.getAllGifts()).thenReturn(List.of());
                when(m.getTotalGifts()).thenReturn(0L);
             })) {
            runOnFX(() -> { try { invokeMethod(controller, "handleExportJSON"); } catch (Exception e) { throw new RuntimeException(e); } });
        }
        assertThat(controller.infos).isNotEmpty();
    }

    @Test
    @DisplayName("handleExportCSV – повний шлях з тимчасовим файлом")
    void handleExportCSV_success() throws Exception {
        File tmp = tmpDir.resolve("sweets.csv").toFile();
        controller.nextFile = tmp;
        controller.infos.clear();
        try (MockedConstruction<SweetServiceImpl> mcs = mockConstruction(SweetServiceImpl.class, (m, ctx) ->
                when(m.getAllSweets()).thenReturn(List.of()));
             MockedConstruction<GiftServiceImpl> mcg = mockConstruction(GiftServiceImpl.class, (m, ctx) ->
                when(m.getTotalGifts()).thenReturn(0L))) {
            runOnFX(() -> { try { invokeMethod(controller, "handleExportCSV"); } catch (Exception e) { throw new RuntimeException(e); } });
        }
        assertThat(controller.infos).isNotEmpty();
    }

    @Test
    @DisplayName("handleExportExcel – повний шлях з тимчасовим файлом")
    void handleExportExcel_success() throws Exception {
        File tmp = tmpDir.resolve("export.xlsx").toFile();
        controller.nextFile = tmp;
        controller.infos.clear();
        try (MockedConstruction<SweetServiceImpl> mcs = mockConstruction(SweetServiceImpl.class, (m, ctx) ->
                when(m.getAllSweets()).thenReturn(List.of()));
             MockedConstruction<GiftServiceImpl> mcg = mockConstruction(GiftServiceImpl.class, (m, ctx) -> {
                when(m.getAllGifts()).thenReturn(List.of());
                when(m.getTotalGifts()).thenReturn(0L);
             })) {
            runOnFX(() -> { try { invokeMethod(controller, "handleExportExcel"); } catch (Exception e) { throw new RuntimeException(e); } });
        }
        assertThat(controller.infos).isNotEmpty();
    }

    @Test
    @DisplayName("handleImportJSON – chooseFile повертає null → ранній вихід")
    void handleImportJSON_cancelled() throws Exception {
        controller.nextFile = null;
        runOnFX(() -> { try { invokeMethod(controller, "handleImportJSON"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test
    @DisplayName("handleImportCSV – chooseFile повертає null → ранній вихід")
    void handleImportCSV_cancelled() throws Exception {
        controller.nextFile = null;
        runOnFX(() -> { try { invokeMethod(controller, "handleImportCSV"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test
    @DisplayName("handleImportExcel – chooseFile повертає null → ранній вихід")
    void handleImportExcel_cancelled() throws Exception {
        controller.nextFile = null;
        runOnFX(() -> { try { invokeMethod(controller, "handleImportExcel"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test
    @DisplayName("handleImportJSON – повний шлях: зчитує JSON і зберігає через saveImported")
    void handleImportJSON_success() throws Exception {
        File tmp = tmpDir.resolve("import.json").toFile();
        new com.fasterxml.jackson.databind.ObjectMapper()
                .writeValue(tmp, java.util.Map.of("sweets", List.of(), "gifts", List.of()));

        controller.nextFile = tmp;
        controller.infos.clear();
        controller.nextConfirm = false;
        runOnFX(() -> { try { invokeMethod(controller, "handleImportJSON"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test
    @DisplayName("handleImportCSV – повний шлях: зчитує CSV")
    void handleImportCSV_success() throws Exception {
        File tmp = tmpDir.resolve("import.csv").toFile();
        Files.writeString(tmp.toPath(), "name,manufacturer,candyType,weight,sugarContent,calories\n");

        controller.nextFile = tmp;
        controller.infos.clear();
        controller.nextConfirm = false;
        runOnFX(() -> { try { invokeMethod(controller, "handleImportCSV"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test
    @DisplayName("handleImportExcel – повний шлях: зчитує Excel")
    void handleImportExcel_success() throws Exception {
        File tmp = tmpDir.resolve("import.xlsx").toFile();
        try (org.apache.poi.xssf.usermodel.XSSFWorkbook wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            wb.createSheet("Цукерки");
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(tmp)) { wb.write(fos); }
        }
        controller.nextFile = tmp;
        controller.infos.clear();
        controller.nextConfirm = false;
        runOnFX(() -> { try { invokeMethod(controller, "handleImportExcel"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    // ── refreshView with non-null sub-controllers ─────────────────────────────

    @Test
    @DisplayName("refreshView – всі дочірні контролери non-null → refreshView() викликається у кожного")
    void refreshView_allSubControllersNotNull() throws Exception {
        SweetViewController  mockSVC = mock(SweetViewController.class);
        GiftViewController   mockGVC = mock(GiftViewController.class);
        ToolsViewController  mockTVC = mock(ToolsViewController.class);

        runOnFX(() -> {
            try {
                setField(controller, "sweetViewController",  mockSVC);
                setField(controller, "giftViewController",   mockGVC);
                setField(controller, "toolsViewController",  mockTVC);
                controller.refreshView();
            } catch (Exception e) { throw new RuntimeException(e); }
            finally {
                try {
                    setField(controller, "sweetViewController",  null);
                    setField(controller, "giftViewController",   null);
                    setField(controller, "toolsViewController",  null);
                } catch (Exception ignored) {}
            }
        });
        verify(mockSVC).refreshView();
        verify(mockGVC).refreshView();
        verify(mockTVC).refreshView();
    }

    // ── saveImported with non-null sub-controllers ────────────────────────────

    @Test
    @DisplayName("saveImported – sweetViewController та toolsViewController non-null → refreshView викликається")
    void saveImported_subControllersRefreshCalled() throws Exception {
        controller.nextConfirm = true;
        ChocolateCandy sweet = candy();
        SweetViewController  mockSVC = mock(SweetViewController.class);
        ToolsViewController  mockTVC = mock(ToolsViewController.class);
        Method m = findMethod(MainWindowController.class, "saveImported", List.class);

        runOnFX(() -> {
            try {
                setField(controller, "sweetViewController",  mockSVC);
                setField(controller, "toolsViewController",  mockTVC);
                m.invoke(controller, List.of(sweet));
            } catch (Exception e) { throw new RuntimeException(e); }
            finally {
                try {
                    setField(controller, "sweetViewController",  null);
                    setField(controller, "toolsViewController",  null);
                } catch (Exception ignored) {}
            }
        });
        verify(mockSVC, atLeastOnce()).refreshView();
        verify(mockTVC, atLeastOnce()).refreshView();
    }

    // ── applyAllPreferences with non-null sweetViewController ─────────────────

    @Test
    @DisplayName("applyAllPreferences – sweetViewController non-null → applyDescriptionPreference() викликається")
    void applyAllPreferences_sweetVCNotNull() throws Exception {
        SweetViewController mockSVC = mock(SweetViewController.class);

        runOnFX(() -> {
            try {
                setField(controller, "sweetViewController", mockSVC);
                invokeMethod(controller, "applyAllPreferences");
            } catch (Exception e) { throw new RuntimeException(e); }
            finally {
                try { setField(controller, "sweetViewController", null); } catch (Exception ignored) {}
            }
        });
        verify(mockSVC, atLeastOnce()).applyDescriptionPreference();
    }

    // ── Допоміжні ────────────────────────────────────────────────────────────

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        while (cls != null) {
            try {
                Method m = cls.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchMethodException(name);
    }

    private static ChocolateCandy candy() {
        return new ChocolateCandy("Test", "Brand", 10.0, 30.0, 400.0, 60.0, "dark", null);
    }
}
