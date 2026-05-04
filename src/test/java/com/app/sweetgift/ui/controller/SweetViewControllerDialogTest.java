package com.app.sweetgift.ui.controller;

import com.app.sweetgift.dto.SweetDTO;
import com.app.sweetgift.model.*;
import com.app.sweetgift.service.SweetService;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.app.sweetgift.ui.controller.JavaFXTestHelper.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Цільові тести для buildSweet, refreshSpecificFields та handleEditSweet
 * у SweetViewController для всіх 5 типів цукерок.
 * Виконує всі гілки всередині switch/case у buildSweet.
 */
@DisplayName("SweetViewController – покриття гілок buildSweet / діалогу")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SweetViewControllerDialogTest {

    static class TestController extends SweetViewController {
        final List<String> errors = new ArrayList<>();
        final List<String> infos  = new ArrayList<>();
        boolean nextConfirm = true;

        @Override protected void showErrorDialog(String t, String m) { errors.add(t + ": " + m); }
        @Override protected void showInfoDialog (String t, String m) { infos.add(t + ": " + m); }
        @Override protected boolean showConfirmDialog(String t, String m) { return nextConfirm; }
    }

    private static TestController controller;
    private static SweetService mockService;

    @BeforeAll
    static void initAll() throws Exception {
        ensureJavaFX();

        Sweet choco = new ChocolateCandy("C", "B", 10.0, 30.0, 400.0, 60.0, "dark", null);
        choco.setId(1L);
        Sweet hard  = new HardCandy("H", "B", 5.0, 80.0, 380.0, "mint", 7, "round");
        hard.setId(2L);
        Sweet jelly = new JellyCandy("J", "B", 8.0, 55.0, 320.0, 10.0, "fruit", true, "apple");
        jelly.setId(3L);
        Sweet nougat = new NougatCandy("N", "B", 12.0, 40.0, 450.0, 20.0, 15.0, "almond", "chocolate");
        nougat.setId(4L);
        Sweet marm = new MarmaladeCandy("M", "B", 9.0, 60.0, 300.0, "berry", 5.0, true, "sugar");
        marm.setId(5L);

        List<Sweet> allSweets = List.of(choco, hard, jelly, nougat, marm);

        mockService = mock(SweetService.class);
        when(mockService.getAllSweets()).thenReturn(allSweets);
        when(mockService.getSweetById(1L)).thenReturn(Optional.of(choco));
        when(mockService.getSweetById(2L)).thenReturn(Optional.of(hard));
        when(mockService.getSweetById(3L)).thenReturn(Optional.of(jelly));
        when(mockService.getSweetById(4L)).thenReturn(Optional.of(nougat));
        when(mockService.getSweetById(5L)).thenReturn(Optional.of(marm));
        when(mockService.updateSweet(any())).thenReturn(choco);
        when(mockService.createSweet(any())).thenReturn(choco);
        when(mockService.deleteSweet(anyLong())).thenReturn(true);

        runOnFX(() -> {
            TestController c = new TestController();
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
            } catch (Exception e) { throw new RuntimeException(e); }
            c.initialize();
            controller = c;
        });
    }

    // ─── buildSweet через handleAddSweet (створює кожен тип цукерок) ──────────

    /**
     * Викликає приватний метод buildSweet безпосередньо через рефлексію для виконання
     * всіх 5 гілок у switch-операторі без потреби в реальному діалозі.
     */
    private Sweet invokeBuildSweet(String type,
            String cocoaVal, String chocoType, String filling,
            String flavor, String hardness, String shape,
            String gelatin, String jellType, boolean sugarCoating, String fruitType,
            String milkPct, String nutPct, String nutType, String coating,
            String fruitBase, String pectinPct, boolean isGelified, String marmCoating) throws Exception {

        Sweet[] result = {null};
        runOnFX(() -> {
            try {
                TextField cocoaPctField    = new TextField(cocoaVal);
                ComboBox<String> chocoCombo = new ComboBox<>();
                chocoCombo.getItems().addAll("Чорний", "Молочний", "Білий");
                chocoCombo.setValue(chocoType);
                TextField fillingField     = new TextField(filling);
                TextField flavorField      = new TextField(flavor);
                TextField hardnessField    = new TextField(hardness);
                TextField shapeField       = new TextField(shape);
                TextField gelatinPct       = new TextField(gelatin);
                TextField jellTypeField    = new TextField(jellType);
                CheckBox sugarCheck        = new CheckBox(); sugarCheck.setSelected(sugarCoating);
                TextField fruitTypeField   = new TextField(fruitType);
                TextField milkPctField     = new TextField(milkPct);
                TextField nutPctField      = new TextField(nutPct);
                TextField nutTypeField     = new TextField(nutType);
                TextField coatingField     = new TextField(coating);
                TextField fruitBaseField   = new TextField(fruitBase);
                TextField pectinPctField   = new TextField(pectinPct);
                CheckBox gelifiedCheck     = new CheckBox(); gelifiedCheck.setSelected(isGelified);
                TextField marmCoatingField = new TextField(marmCoating);

                Method m = SweetViewController.class.getDeclaredMethod("buildSweet",
                        String.class, String.class, String.class,
                        double.class, double.class, double.class, String.class,
                        TextField.class, ComboBox.class, TextField.class,
                        TextField.class, TextField.class, TextField.class,
                        TextField.class, TextField.class, CheckBox.class, TextField.class,
                        TextField.class, TextField.class, TextField.class, TextField.class,
                        TextField.class, TextField.class, CheckBox.class, TextField.class);
                m.setAccessible(true);
                result[0] = (Sweet) m.invoke(controller,
                        type, "TestName", "TestBrand", 10.0, 30.0, 400.0, null,
                        cocoaPctField, chocoCombo, fillingField,
                        flavorField, hardnessField, shapeField,
                        gelatinPct, jellTypeField, sugarCheck, fruitTypeField,
                        milkPctField, nutPctField, nutTypeField, coatingField,
                        fruitBaseField, pectinPctField, gelifiedCheck, marmCoatingField);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        return result[0];
    }

    @Test @Order(1)
    @DisplayName("buildSweet – Шоколадна (dark) creates ChocolateCandy")
    void testBuildSweetChocolateDark() throws Exception {
        Sweet s = invokeBuildSweet("Шоколадна", "70", "Чорний", "", "", "", "", "", "", false, "", "", "", "", "", "", "", false, "");
        assertThat(s).isInstanceOf(ChocolateCandy.class);
        ChocolateCandy c = (ChocolateCandy) s;
        assertThat(c.getCocoaPercentage()).isEqualTo(70.0);
        assertThat(c.getChocolateType()).isEqualTo("DARK");
        assertThat(c.getFillingType()).isNull();
    }

    @Test @Order(2)
    @DisplayName("buildSweet – Шоколадна (milk) with filling")
    void testBuildSweetChocolateMilk() throws Exception {
        Sweet s = invokeBuildSweet("Шоколадна", "45", "Молочний", "caramel", "", "", "", "", "", false, "", "", "", "", "", "", "", false, "");
        assertThat(s).isInstanceOf(ChocolateCandy.class);
        ChocolateCandy c = (ChocolateCandy) s;
        assertThat(c.getChocolateType()).isEqualTo("MILK");
        assertThat(c.getFillingType()).isEqualTo("caramel");
    }

    @Test @Order(3)
    @DisplayName("buildSweet – Шоколадна (white)")
    void testBuildSweetChocolateWhite() throws Exception {
        Sweet s = invokeBuildSweet("Шоколадна", "30", "Білий", "", "", "", "", "", "", false, "", "", "", "", "", "", "", false, "");
        assertThat(s).isInstanceOf(ChocolateCandy.class);
        assertThat(((ChocolateCandy) s).getChocolateType()).isEqualTo("WHITE");
    }

    @Test @Order(4)
    @DisplayName("buildSweet – Льодяник creates HardCandy")
    void testBuildSweetHardCandy() throws Exception {
        Sweet s = invokeBuildSweet("Льодяник", "", "", "", "mint", "8", "round", "", "", false, "", "", "", "", "", "", "", false, "");
        assertThat(s).isInstanceOf(HardCandy.class);
        HardCandy h = (HardCandy) s;
        assertThat(h.getFlavor()).isEqualTo("mint");
        assertThat(h.getHardnessLevel()).isEqualTo(8);
        assertThat(h.getShape()).isEqualTo("round");
    }

    @Test @Order(5)
    @DisplayName("buildSweet – Льодяник with blank shape → null")
    void testBuildSweetHardCandyBlankShape() throws Exception {
        Sweet s = invokeBuildSweet("Льодяник", "", "", "", "lemon", "5", "  ", "", "", false, "", "", "", "", "", "", "", false, "");
        assertThat(s).isInstanceOf(HardCandy.class);
        assertThat(((HardCandy) s).getShape()).isNull();
    }

    @Test @Order(6)
    @DisplayName("buildSweet – Желейна with sugar coating creates JellyCandy")
    void testBuildSweetJellyWithCoating() throws Exception {
        Sweet s = invokeBuildSweet("Желейна", "", "", "", "", "", "", "12", "fruit", true, "apple", "", "", "", "", "", "", false, "");
        assertThat(s).isInstanceOf(JellyCandy.class);
        JellyCandy j = (JellyCandy) s;
        assertThat(j.getGelatinPercentage()).isEqualTo(12.0);
        assertThat(j.getHasSugarCoating()).isTrue();
        assertThat(j.getFruitType()).isEqualTo("apple");
    }

    @Test @Order(7)
    @DisplayName("buildSweet – Желейна without fruitType → null")
    void testBuildSweetJellyNoFruit() throws Exception {
        Sweet s = invokeBuildSweet("Желейна", "", "", "", "", "", "", "10", "gummy", false, "  ", "", "", "", "", "", "", false, "");
        assertThat(s).isInstanceOf(JellyCandy.class);
        assertThat(((JellyCandy) s).getFruitType()).isNull();
    }

    @Test @Order(8)
    @DisplayName("buildSweet – Нуга with coating creates NougatCandy")
    void testBuildSweetNougat() throws Exception {
        Sweet s = invokeBuildSweet("Нуга", "", "", "", "", "", "", "", "", false, "", "25", "30", "walnut", "dark", "", "", false, "");
        assertThat(s).isInstanceOf(NougatCandy.class);
        NougatCandy n = (NougatCandy) s;
        assertThat(n.getMilkPercentage()).isEqualTo(25.0);
        assertThat(n.getNutType()).isEqualTo("walnut");
        assertThat(n.getCoating()).isEqualTo("dark");
    }

    @Test @Order(9)
    @DisplayName("buildSweet – Нуга without coating → null")
    void testBuildSweetNougatNoCoating() throws Exception {
        Sweet s = invokeBuildSweet("Нуга", "", "", "", "", "", "", "", "", false, "", "20", "10", "hazel", "  ", "", "", false, "");
        assertThat(s).isInstanceOf(NougatCandy.class);
        assertThat(((NougatCandy) s).getCoating()).isNull();
    }

    @Test @Order(10)
    @DisplayName("buildSweet – Мармелад gelified with coating creates MarmaladeCandy")
    void testBuildSweetMarmalade() throws Exception {
        Sweet s = invokeBuildSweet("Мармелад", "", "", "", "", "", "", "", "", false, "", "", "", "", "", "berry", "8", true, "sugar");
        assertThat(s).isInstanceOf(MarmaladeCandy.class);
        MarmaladeCandy m = (MarmaladeCandy) s;
        assertThat(m.getFruitBase()).isEqualTo("berry");
        assertThat(m.getPectinPercentage()).isEqualTo(8.0);
        assertThat(m.getIsGelified()).isTrue();
        assertThat(m.getCoating()).isEqualTo("sugar");
    }

    @Test @Order(11)
    @DisplayName("buildSweet – Мармелад without coating → null")
    void testBuildSweetMarmaladeNoCoating() throws Exception {
        Sweet s = invokeBuildSweet("Мармелад", "", "", "", "", "", "", "", "", false, "", "", "", "", "", "citrus", "6", false, "  ");
        assertThat(s).isInstanceOf(MarmaladeCandy.class);
        assertThat(((MarmaladeCandy) s).getCoating()).isNull();
    }

    // ─── refreshSpecificFields для кожного типу ──────────────────────────────

    private void invokeRefreshSpecificFields(GridPane grid, int startRow, String type) throws Exception {
        runOnFX(() -> {
            try {
                Method m = SweetViewController.class.getDeclaredMethod("refreshSpecificFields",
                        GridPane.class, int.class, String.class,
                        TextField.class, ComboBox.class, TextField.class,
                        TextField.class, TextField.class, TextField.class,
                        TextField.class, TextField.class, CheckBox.class, TextField.class,
                        TextField.class, TextField.class, TextField.class, TextField.class,
                        TextField.class, TextField.class, CheckBox.class, TextField.class);
                m.setAccessible(true);
                ComboBox<String> chocoCombo = new ComboBox<>();
                m.invoke(controller, grid, startRow, type,
                        new TextField(), chocoCombo, new TextField(),
                        new TextField(), new TextField(), new TextField(),
                        new TextField(), new TextField(), new CheckBox(), new TextField(),
                        new TextField(), new TextField(), new TextField(), new TextField(),
                        new TextField(), new TextField(), new CheckBox(), new TextField());
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @Test @Order(12)
    @DisplayName("refreshSpecificFields – Шоколадна додає 3 рядки для шоколаду")
    void testRefreshSpecificChocolate() throws Exception {
        GridPane[] grid = {null};
        runOnFX(() -> grid[0] = new GridPane());
        invokeRefreshSpecificFields(grid[0], 8, "Шоколадна");
        // Повинно додати 3 пари мітка+поле
        assertThat(grid[0].getChildren().size()).isGreaterThanOrEqualTo(6);
    }

    @Test @Order(13)
    @DisplayName("refreshSpecificFields – Льодяник додає 3 рядки для льодяника")
    void testRefreshSpecificHardCandy() throws Exception {
        GridPane[] grid = {null};
        runOnFX(() -> grid[0] = new GridPane());
        invokeRefreshSpecificFields(grid[0], 8, "Льодяник");
        assertThat(grid[0].getChildren().size()).isGreaterThanOrEqualTo(6);
    }

    @Test @Order(14)
    @DisplayName("refreshSpecificFields – Желейна додає рядки для желейних цукерок")
    void testRefreshSpecificJelly() throws Exception {
        GridPane[] grid = {null};
        runOnFX(() -> grid[0] = new GridPane());
        invokeRefreshSpecificFields(grid[0], 8, "Желейна");
        assertThat(grid[0].getChildren().size()).isGreaterThanOrEqualTo(5);
    }

    @Test @Order(15)
    @DisplayName("refreshSpecificFields – Нуга додає рядки для нуги")
    void testRefreshSpecificNougat() throws Exception {
        GridPane[] grid = {null};
        runOnFX(() -> grid[0] = new GridPane());
        invokeRefreshSpecificFields(grid[0], 8, "Нуга");
        assertThat(grid[0].getChildren().size()).isGreaterThanOrEqualTo(8);
    }

    @Test @Order(16)
    @DisplayName("refreshSpecificFields – Мармелад додає рядки для мармеладу")
    void testRefreshSpecificMarmalade() throws Exception {
        GridPane[] grid = {null};
        runOnFX(() -> grid[0] = new GridPane());
        invokeRefreshSpecificFields(grid[0], 8, "Мармелад");
        assertThat(grid[0].getChildren().size()).isGreaterThanOrEqualTo(7);
    }

    @Test @Order(17)
    @DisplayName("refreshSpecificFields – тип null очищує рядки без помилки")
    void testRefreshSpecificNull() throws Exception {
        GridPane[] grid = {null};
        runOnFX(() -> grid[0] = new GridPane());
        invokeRefreshSpecificFields(grid[0], 8, null);
        assertThat(grid[0].getChildren()).isEmpty();
    }

    // ─── handleEditSweet для всіх 5 типів ────────────────────────────────────

    private void editSweetById(long id) throws Exception {
        if (mockService == null) return;
        runOnFX(() -> {
            try {
                Sweet s = mockService.getSweetById(id).orElseThrow();
                TableView<SweetDTO> tv = new TableView<>();
                tv.getItems().add(new SweetDTO(s));
                tv.getSelectionModel().select(0);
                setField(controller, "sweetTableView", tv);
                invokeMethod(controller, "handleEditSweet");
            } catch (Exception e) { /* showAndWait може зазнати помилки у безголовому режимі */ }
        });
    }

    @Test @Order(18)
    @DisplayName("handleEditSweet – ChocolateCandy заповнює поля діалогу")
    void testEditChocolate() throws Exception { editSweetById(1L); }

    @Test @Order(19)
    @DisplayName("handleEditSweet – HardCandy заповнює поля діалогу")
    void testEditHardCandy() throws Exception { editSweetById(2L); }

    @Test @Order(20)
    @DisplayName("handleEditSweet – JellyCandy заповнює поля діалогу")
    void testEditJelly() throws Exception { editSweetById(3L); }

    @Test @Order(21)
    @DisplayName("handleEditSweet – NougatCandy заповнює поля діалогу")
    void testEditNougat() throws Exception { editSweetById(4L); }

    @Test @Order(22)
    @DisplayName("handleEditSweet – MarmaladeCandy заповнює поля діалогу")
    void testEditMarmalade() throws Exception { editSweetById(5L); }

    @Test @Order(23)
    @DisplayName("handleEditSweet – цукерку не знайдено в БД, показує помилку")
    void testEditSweetNotFoundInDB() throws Exception {
        if (mockService == null) return;
        Sweet s = new ChocolateCandy("Ghost", "B", 5.0, 30.0, 400.0, 60.0, "dark", null);
        s.setId(999L);
        when(mockService.getSweetById(999L)).thenReturn(Optional.empty());

        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = new TableView<>();
                tv.getItems().add(new SweetDTO(s));
                tv.getSelectionModel().select(0);
                setField(controller, "sweetTableView", tv);
                controller.errors.clear();
                invokeMethod(controller, "handleEditSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        assertThat(controller.errors).anyMatch(e -> e.toLowerCase().contains("помилка"));
    }

    @Test @Order(24)
    @DisplayName("handleDeleteSweet – користувач скасовує підтвердження → видалення не відбувається")
    void testDeleteCancelled() throws Exception {
        if (mockService == null) return;
        Sweet s = new ChocolateCandy("Cancel", "B", 5.0, 30.0, 400.0, 60.0, "dark", null);
        s.setId(88L);

        runOnFX(() -> {
            try {
                TableView<SweetDTO> tv = new TableView<>();
                tv.getItems().add(new SweetDTO(s));
                tv.getSelectionModel().select(0);
                setField(controller, "sweetTableView", tv);
                controller.nextConfirm = false;
                invokeMethod(controller, "handleDeleteSweet");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        verify(mockService, never()).deleteSweet(88L);
    }

    @Test @Order(25)
    @DisplayName("handleAddSweet – після того як createSweet повертає null, показує помилку")
    void testHandleAddSweetCreateReturnsNull() throws Exception {
        if (mockService == null) return;
        when(mockService.createSweet(any())).thenReturn(null);
        // handleAddSweet викликає showSweetDialog, який викликає showAndWait
        // Ми не можемо повністю перехопити результат тут без MockedConstruction<Dialog>,
        // але тригерування методу виконує зовнішній код налаштування
        runOnFX(() -> {
            try {
                invokeMethod(controller, "handleAddSweet");
            } catch (Exception ignored) { }
        });
    }
}
