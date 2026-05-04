package com.app.sweetgift.ui.controller;

import com.app.sweetgift.model.ChocolateCandy;
import com.app.sweetgift.model.Sweet;
import com.app.sweetgift.service.DataExportService;
import com.app.sweetgift.service.DataImportService;
import com.app.sweetgift.service.GiftService;
import com.app.sweetgift.service.SweetService;
import com.app.sweetgift.service.impl.GiftServiceImpl;
import com.app.sweetgift.service.impl.SweetServiceImpl;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.junit.jupiter.api.*;
import org.mockito.MockedConstruction;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static com.app.sweetgift.ui.controller.JavaFXTestHelper.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Покриття file-dialog хендлерів та saveImportedSweets для ToolsViewController.
 */
@DisplayName("ToolsViewController – тести export/import та saveImportedSweets")
class ToolsViewControllerExportTest {

    static class TestTVC extends ToolsViewController {
        final List<String> errors = new ArrayList<>();
        final List<String> infos  = new ArrayList<>();
        File nextFile = null;

        @Override protected void showErrorDialog(String t, String m) { errors.add(t + ": " + m); }
        @Override protected void showInfoDialog (String t, String m) { infos.add(t + ": " + m); }
        @Override protected boolean showConfirmDialog(String t, String m) { return false; }
        @Override protected File chooseFile(boolean open, String title, FileChooser.ExtensionFilter filter, String initName) { return nextFile; }
    }

    private static TestTVC controller;
    private static Path    tmpDir;
    private static Stage   testStage;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void initAll() throws Exception {
        ensureJavaFX();
        tmpDir = Files.createTempDirectory("tvc_export_test");

        try (MockedConstruction<SweetServiceImpl> mcs = mockConstruction(SweetServiceImpl.class, (m, ctx) -> {
                 when(m.getAllSweets()).thenReturn(List.of());
                 when(m.getTotalSweets()).thenReturn(0L);
             });
             MockedConstruction<GiftServiceImpl> mcg = mockConstruction(GiftServiceImpl.class, (m, ctx) ->
                 when(m.getTotalGifts()).thenReturn(0L))) {

            runOnFX(() -> {
                TestTVC c = new TestTVC();
                try {
                    Label statusLabel = new Label();
                    testStage = new Stage();
                    testStage.setScene(new Scene(new VBox(statusLabel), 200, 200));

                    setField(c, "statusLabel", statusLabel);
                    setField(c, "sugarSearchResultsTable",   new TableView<>());
                    setField(c, "sugarNameCol",  new TableColumn<>());
                    setField(c, "sugarValueCol", new TableColumn<>());
                    setField(c, "sugarTypeCol",  new TableColumn<>());
                    setField(c, "calorieSearchResultsTable", new TableView<>());
                    setField(c, "calNameCol",    new TableColumn<>());
                    setField(c, "calValueCol",   new TableColumn<>());
                    setField(c, "calTypeCol",    new TableColumn<>());
                    setField(c, "totalSweetsLabel",  new Label());
                    setField(c, "totalGiftsLabel",   new Label());
                    setField(c, "avgSugarLabel",     new Label());
                    setField(c, "avgCaloriesLabel",  new Label());
                    setField(c, "countChocolateLabel", new Label());
                    setField(c, "countHardLabel",      new Label());
                    setField(c, "countJellyLabel",     new Label());
                    setField(c, "countNougatLabel",    new Label());
                    setField(c, "countMarmaladeLabel", new Label());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                c.initialize();

                // Inject mocks directly — MockedConstruction stubs do not cross thread boundaries
                SweetService mockSweet = mock(SweetService.class);
                when(mockSweet.createSweet(any())).thenReturn(null);
                when(mockSweet.getAllSweets()).thenReturn(List.of());
                when(mockSweet.getTotalSweets()).thenReturn(0L);
                when(mockSweet.findSweetsBySugarRange(anyDouble(), anyDouble())).thenReturn(List.of());
                when(mockSweet.findSweetsByCalorieRange(anyDouble(), anyDouble())).thenReturn(List.of());
                GiftService mockGift = mock(GiftService.class);
                when(mockGift.getTotalGifts()).thenReturn(0L);
                when(mockGift.getAllGifts()).thenReturn(List.of());
                c.sweetService  = mockSweet;
                c.giftService   = mockGift;
                c.exportService = new DataExportService(mockSweet, mockGift);
                c.importService = new DataImportService();

                controller = c;
            });
        }
    }

    // ── saveImportedSweets ────────────────────────────────────────────────────

    @Test
    @DisplayName("saveImportedSweets – порожній список повертає 0")
    void saveImportedSweets_empty() throws Exception {
        AtomicInteger result = new AtomicInteger(-1);
        Method m = findMethod(ToolsViewController.class, "saveImportedSweets", List.class);
        runOnFX(() -> {
            try { result.set((Integer) m.invoke(controller, List.of())); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(result.get()).isEqualTo(0);
    }

    @Test
    @DisplayName("saveImportedSweets – createSweet повертає null → рахунок = 0")
    void saveImportedSweets_oneSuccess() throws Exception {
        ChocolateCandy sweet = candy();
        AtomicInteger result = new AtomicInteger(-1);
        Method m = findMethod(ToolsViewController.class, "saveImportedSweets", List.class);
        runOnFX(() -> {
            try { result.set((Integer) m.invoke(controller, List.of(sweet, sweet))); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(result.get()).isEqualTo(0);
    }

    // ── handleExportJson ──────────────────────────────────────────────────────

    @Test
    @DisplayName("handleExportJson – chooseFile повертає null → ранній вихід")
    void handleExportJson_cancelled() throws Exception {
        controller.nextFile = null;
        runOnFX(() -> { try { invokeMethod(controller, "handleExportJson"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test
    @DisplayName("handleExportJson – повний шлях з тимчасовим файлом")
    void handleExportJson_success() throws Exception {
        File tmp = tmpDir.resolve("export.json").toFile();
        controller.nextFile = tmp;
        controller.infos.clear();
        runOnFX(() -> { try { invokeMethod(controller, "handleExportJson"); } catch (Exception e) { throw new RuntimeException(e); } });
        assertThat(controller.infos).isNotEmpty();
    }

    @Test
    @DisplayName("handleExportCsv – повний шлях з тимчасовим файлом")
    void handleExportCsv_success() throws Exception {
        File tmp = tmpDir.resolve("sweets.csv").toFile();
        controller.nextFile = tmp;
        controller.infos.clear();
        runOnFX(() -> { try { invokeMethod(controller, "handleExportCsv"); } catch (Exception e) { throw new RuntimeException(e); } });
        assertThat(controller.infos).isNotEmpty();
    }

    @Test
    @DisplayName("handleExportExcel – повний шлях з тимчасовим файлом")
    void handleExportExcel_success() throws Exception {
        File tmp = tmpDir.resolve("export.xlsx").toFile();
        controller.nextFile = tmp;
        controller.infos.clear();
        runOnFX(() -> { try { invokeMethod(controller, "handleExportExcel"); } catch (Exception e) { throw new RuntimeException(e); } });
        assertThat(controller.infos).isNotEmpty();
    }

    @Test
    @DisplayName("handleImportJson – chooseFile повертає null → ранній вихід")
    void handleImportJson_cancelled() throws Exception {
        controller.nextFile = null;
        runOnFX(() -> { try { invokeMethod(controller, "handleImportJson"); } catch (Exception e) { throw new RuntimeException(e); } });
    }

    @Test
    @DisplayName("handleImportJson – повний шлях: зчитує JSON і викликає saveImportedSweets")
    void handleImportJson_success() throws Exception {
        File tmp = tmpDir.resolve("import.json").toFile();
        new com.fasterxml.jackson.databind.ObjectMapper()
                .writeValue(tmp, java.util.Map.of("sweets", List.of(), "gifts", List.of()));

        controller.nextFile = tmp;
        controller.infos.clear();
        runOnFX(() -> { try { invokeMethod(controller, "handleImportJson"); } catch (Exception e) { throw new RuntimeException(e); } });
        assertThat(controller.infos).isNotEmpty();
    }

    @Test
    @DisplayName("handleImportCsv – повний шлях: зчитує CSV")
    void handleImportCsv_success() throws Exception {
        File tmp = tmpDir.resolve("import.csv").toFile();
        Files.writeString(tmp.toPath(), "name,manufacturer,candyType,weight,sugarContent,calories\n");

        controller.nextFile = tmp;
        controller.infos.clear();
        runOnFX(() -> { try { invokeMethod(controller, "handleImportCsv"); } catch (Exception e) { throw new RuntimeException(e); } });
        assertThat(controller.infos).isNotEmpty();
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
        runOnFX(() -> { try { invokeMethod(controller, "handleImportExcel"); } catch (Exception e) { throw new RuntimeException(e); } });
        assertThat(controller.infos).isNotEmpty();
    }

    // ── setupSearchTables column null checks ─────────────────────────────────

    @Test
    @DisplayName("setupSearchTables – null column fields → false branches для sugarNameCol/sugarValueCol/sugarTypeCol/calNameCol/calValueCol/calTypeCol")
    void setupSearchTables_nullColumns() throws Exception {
        try (MockedConstruction<SweetServiceImpl> mcs = mockConstruction(SweetServiceImpl.class, (m, ctx) -> {
                 when(m.getAllSweets()).thenReturn(List.of());
                 when(m.getTotalSweets()).thenReturn(0L);
             });
             MockedConstruction<GiftServiceImpl> mcg = mockConstruction(GiftServiceImpl.class, (m, ctx) ->
                 when(m.getTotalGifts()).thenReturn(0L))) {

            runOnFX(() -> {
                TestTVC c = new TestTVC();
                try {
                    Label status = new Label();
                    setField(c, "statusLabel",            status);
                    // Set table views but NOT the column fields → column null checks → false branches
                    setField(c, "sugarSearchResultsTable",   new TableView<>());
                    setField(c, "calorieSearchResultsTable", new TableView<>());
                    // Stat labels
                    setField(c, "totalSweetsLabel",  new Label());
                    setField(c, "totalGiftsLabel",   new Label());
                    setField(c, "avgSugarLabel",     new Label());
                    setField(c, "avgCaloriesLabel",  new Label());
                    setField(c, "countChocolateLabel", new Label());
                    setField(c, "countHardLabel",      new Label());
                    setField(c, "countJellyLabel",     new Label());
                    setField(c, "countNougatLabel",    new Label());
                    setField(c, "countMarmaladeLabel", new Label());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                c.initialize();
            });
        }
    }

    // ── parseDouble blank TextField – branch B (field != null, isBlank → defaultValue) ─

    @Test
    @DisplayName("handleSugarSearch – blank minSugarField → isBlank=true → defaultValue (branch B)")
    void handleSugarSearch_blankFields() throws Exception {
        runOnFX(() -> {
            try {
                setField(controller, "minSugarField", new TextField(""));
                setField(controller, "maxSugarField", new TextField(""));
                invokeMethod(controller, "handleSugarSearch");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test
    @DisplayName("handleCalorieSearch – blank minCalorieField → isBlank=true → defaultValue (branch B)")
    void handleCalorieSearch_blankFields() throws Exception {
        runOnFX(() -> {
            try {
                setField(controller, "minCalorieField", new TextField(""));
                setField(controller, "maxCalorieField", new TextField(""));
                invokeMethod(controller, "handleCalorieSearch");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    // ── saveImportedSweets createSweet returns non-null ───────────────────────

    @Test
    @DisplayName("saveImportedSweets – createSweet повертає non-null → count++ (true branch)")
    void saveImportedSweets_createReturnsNonNull() throws Exception {
        ChocolateCandy sweet = candy();
        when(controller.sweetService.createSweet(any())).thenReturn(sweet);
        AtomicInteger result = new AtomicInteger(-1);
        Method m = findMethod(ToolsViewController.class, "saveImportedSweets", List.class);
        runOnFX(() -> {
            try { result.set((Integer) m.invoke(controller, List.of(sweet))); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(result.get()).isEqualTo(1);
        // Restore mock
        when(controller.sweetService.createSweet(any())).thenReturn(null);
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
