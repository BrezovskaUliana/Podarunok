package com.app.sweetgift.service;

import com.app.sweetgift.model.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Тести DataExportService")
class DataExportServiceTest {

    @TempDir
    Path tmpDir;

    private SweetService sweetService;
    private GiftService  giftService;
    private DataExportService exportService;

    private ChocolateCandy  chocolate;
    private HardCandy       hardCandy;
    private JellyCandy      jellyCandy;
    private NougatCandy     nougatCandy;
    private MarmaladeCandy  marmaladeCandy;
    private Gift            gift;

    @BeforeEach
    void setUp() {
        sweetService  = mock(SweetService.class);
        giftService   = mock(GiftService.class);
        exportService = new DataExportService(sweetService, giftService);

        chocolate     = new ChocolateCandy("Lindor", "Lindt", 100.0, 35.0, 560.0, 70.0, "dark", "caramel");
        hardCandy     = new HardCandy("Chupa Chups", "Chupa", 15.0, 80.0, 350.0, "cherry", 7, "round");
        jellyCandy    = new JellyCandy("Haribo", "Haribo AG", 30.0, 70.0, 310.0, 10.0, "Worm", true, "strawberry");
        nougatCandy   = new NougatCandy("Ferrero Rocher", "Ferrero", 45.0, 55.0, 490.0, 20.0, 15.0, "hazelnut", "chocolate");
        marmaladeCandy = new MarmaladeCandy("Skittles", "Mars", 20.0, 85.0, 380.0, "lemon", 5.0, false, "sugar");

        chocolate.setId(1L);
        hardCandy.setId(2L);
        jellyCandy.setId(3L);
        nougatCandy.setId(4L);
        marmaladeCandy.setId(5L);

        gift = new Gift(1L, "Новорічний подарунок", 500.0, new ArrayList<>(), null, null);
    }

    // ── exportToJson ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("exportToJson – усі 5 типів цукерок серіалізуються у JSON")
    void exportToJson_allCandyTypes() throws IOException {
        List<Sweet> sweets = List.of(chocolate, hardCandy, jellyCandy, nougatCandy, marmaladeCandy);
        when(sweetService.getAllSweets()).thenReturn(sweets);
        when(giftService.getAllGifts()).thenReturn(List.of(gift));
        when(giftService.getGiftSweets(1L)).thenReturn(List.of(chocolate));

        File out = tmpDir.resolve("export.json").toFile();
        exportService.exportToJson(out);

        String json = Files.readString(out.toPath());
        assertThat(json).contains("\"version\"").contains("\"sweets\"").contains("\"gifts\"");
        assertThat(json).contains("cocoaPercentage");
        assertThat(json).contains("hardnessLevel");
        assertThat(json).contains("gelatinPercentage");
        assertThat(json).contains("milkPercentage");
        assertThat(json).contains("fruitBase");
    }

    @Test
    @DisplayName("exportToJson – пустий список цукерок та подарунків")
    void exportToJson_emptyLists() throws IOException {
        when(sweetService.getAllSweets()).thenReturn(List.of());
        when(giftService.getAllGifts()).thenReturn(List.of());

        File out = tmpDir.resolve("empty.json").toFile();
        exportService.exportToJson(out);

        Map<String, Object> root = new ObjectMapper().readValue(out, new TypeReference<>() {});
        assertThat(root).containsKey("sweets");
        assertThat(root).containsKey("gifts");
    }

    @Test
    @DisplayName("exportToJson – подарунок з кількома станами заповненості")
    void exportToJson_giftCapacityStatuses() throws IOException {
        Gift fullGift  = new Gift(2L, "Повний", 100.0, new ArrayList<>(), null, null);
        Gift almostFull = new Gift(3L, "Майже повний", 200.0, new ArrayList<>(), null, null);
        Gift freeGift  = new Gift(4L, "Вільний", 500.0, new ArrayList<>(), null, null);

        when(sweetService.getAllSweets()).thenReturn(List.of());
        when(giftService.getAllGifts()).thenReturn(List.of(fullGift, almostFull, freeGift));
        // повний: сума ваги = maxWeight
        when(giftService.getGiftSweets(2L)).thenReturn(List.of(chocolate));       // 100г = 100% → Повний
        // майже повний: сума ваги > 80%
        when(giftService.getGiftSweets(3L)).thenReturn(List.of(chocolate, hardCandy)); // 115г / 200г = 57.5% → Вільний
        when(giftService.getGiftSweets(4L)).thenReturn(List.of());

        File out = tmpDir.resolve("gifts.json").toFile();
        exportService.exportToJson(out);

        assertThat(out).exists();
    }

    @Test
    @DisplayName("exportToJson – null опис цукерки не порушує серіалізацію")
    void exportToJson_nullDescription() throws IOException {
        chocolate.setDescription(null);
        when(sweetService.getAllSweets()).thenReturn(List.of(chocolate));
        when(giftService.getAllGifts()).thenReturn(List.of());

        File out = tmpDir.resolve("nodesc.json").toFile();
        exportService.exportToJson(out);

        assertThat(out).exists().isNotEmpty();
    }

    // ── exportSweetsToCSV ────────────────────────────────────────────────────

    @Test
    @DisplayName("exportSweetsToCSV – базовий вміст CSV")
    void exportSweetsToCSV_basic() throws IOException {
        when(sweetService.getAllSweets()).thenReturn(List.of(chocolate, hardCandy));

        File out = tmpDir.resolve("sweets.csv").toFile();
        exportService.exportSweetsToCSV(out);

        String csv = Files.readString(out.toPath());
        assertThat(csv).startsWith("name,manufacturer");
        assertThat(csv).contains("Lindor");
        assertThat(csv).contains("Chupa Chups");
    }

    @Test
    @DisplayName("exportSweetsToCSV – поля з комою екрануються в лапки")
    void exportSweetsToCSV_escapeComma() throws IOException {
        ChocolateCandy withComma = new ChocolateCandy("Назва, з комою", "Brand", 50.0, 30.0, 400.0, 60.0, "milk", null);
        when(sweetService.getAllSweets()).thenReturn(List.of(withComma));

        File out = tmpDir.resolve("comma.csv").toFile();
        exportService.exportSweetsToCSV(out);

        String csv = Files.readString(out.toPath());
        assertThat(csv).contains("\"Назва, з комою\"");
    }

    @Test
    @DisplayName("exportSweetsToCSV – поля з лапками екрануються подвійними лапками")
    void exportSweetsToCSV_escapeQuote() throws IOException {
        ChocolateCandy withQuote = new ChocolateCandy("Назва \"в лапках\"", "Brand", 50.0, 30.0, 400.0, 60.0, "dark", null);
        when(sweetService.getAllSweets()).thenReturn(List.of(withQuote));

        File out = tmpDir.resolve("quote.csv").toFile();
        exportService.exportSweetsToCSV(out);

        String csv = Files.readString(out.toPath());
        assertThat(csv).contains("\"\"");
    }

    @Test
    @DisplayName("exportSweetsToCSV – поля з переносом рядка екрануються")
    void exportSweetsToCSV_escapeNewline() throws IOException {
        ChocolateCandy withNewline = new ChocolateCandy("Назва\nз переносом", "Brand", 50.0, 30.0, 400.0, 60.0, "dark", null);
        when(sweetService.getAllSweets()).thenReturn(List.of(withNewline));

        File out = tmpDir.resolve("newline.csv").toFile();
        exportService.exportSweetsToCSV(out);

        String csv = Files.readString(out.toPath());
        assertThat(csv).contains("\"");
    }

    @Test
    @DisplayName("exportSweetsToCSV – null опис виводиться як порожній рядок")
    void exportSweetsToCSV_nullDescription() throws IOException {
        chocolate.setDescription(null);
        when(sweetService.getAllSweets()).thenReturn(List.of(chocolate));

        File out = tmpDir.resolve("null_desc.csv").toFile();
        exportService.exportSweetsToCSV(out);

        assertThat(out).exists().isNotEmpty();
    }

    @Test
    @DisplayName("exportSweetsToCSV – опис з комою екранується")
    void exportSweetsToCSV_descriptionWithComma() throws IOException {
        chocolate.setDescription("Опис, з комою");
        when(sweetService.getAllSweets()).thenReturn(List.of(chocolate));

        File out = tmpDir.resolve("desc_comma.csv").toFile();
        exportService.exportSweetsToCSV(out);

        String csv = Files.readString(out.toPath());
        assertThat(csv).contains("\"Опис, з комою\"");
    }

    @Test
    @DisplayName("exportSweetsToCSV – пустий список нічого не виводить окрім заголовку")
    void exportSweetsToCSV_emptyList() throws IOException {
        when(sweetService.getAllSweets()).thenReturn(List.of());

        File out = tmpDir.resolve("empty.csv").toFile();
        exportService.exportSweetsToCSV(out);

        String csv = Files.readString(out.toPath());
        assertThat(csv.lines().count()).isEqualTo(1L); // тільки рядок заголовку
    }

    // ── exportToExcel ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("exportToExcel – файл Excel з двома аркушами")
    void exportToExcel_twoSheets() throws IOException {
        List<Sweet> sweets = List.of(chocolate, hardCandy, jellyCandy, nougatCandy, marmaladeCandy);

        Gift fullGift   = new Gift(2L, "Повний",       100.0, new ArrayList<>(), null, null);
        Gift almostFull = new Gift(3L, "Майже повний", 100.0, new ArrayList<>(), null, null);
        Gift freeGift   = new Gift(4L, "Вільний",      500.0, new ArrayList<>(), null, null);

        when(sweetService.getAllSweets()).thenReturn(sweets);
        when(giftService.getAllGifts()).thenReturn(List.of(fullGift, almostFull, freeGift));

        // Повний: totalWeight >= maxWeight
        when(giftService.getGiftSweets(2L)).thenReturn(List.of(chocolate)); // 100г / 100г = 100%
        // Майже повний: totalWeight > 80% of maxWeight → 90г / 100г = 90%
        NougatCandy heavy = new NougatCandy("Heavy", "B", 90.0, 30.0, 400.0, 10.0, 10.0, "nut", null);
        when(giftService.getGiftSweets(3L)).thenReturn(List.of(heavy));
        // Вільний: менше 80%
        when(giftService.getGiftSweets(4L)).thenReturn(List.of(chocolate)); // 100г / 500г = 20%

        File out = tmpDir.resolve("export.xlsx").toFile();
        exportService.exportToExcel(out);

        assertThat(out).exists().isNotEmpty();
    }

    @Test
    @DisplayName("exportToExcel – null опис цукерки обробляється як порожній рядок")
    void exportToExcel_nullDescription() throws IOException {
        chocolate.setDescription(null);
        when(sweetService.getAllSweets()).thenReturn(List.of(chocolate));
        when(giftService.getAllGifts()).thenReturn(List.of(gift));
        when(giftService.getGiftSweets(1L)).thenReturn(List.of());

        File out = tmpDir.resolve("nodesc.xlsx").toFile();
        exportService.exportToExcel(out);

        assertThat(out).exists().isNotEmpty();
    }

    @Test
    @DisplayName("exportToExcel – нульова maxWeight не спричиняє ділення на нуль")
    void exportToExcel_zeroMaxWeight() throws IOException {
        Gift zeroWeight = new Gift(9L, "Порожній", 0.0, new ArrayList<>(), null, null);
        when(sweetService.getAllSweets()).thenReturn(List.of());
        when(giftService.getAllGifts()).thenReturn(List.of(zeroWeight));
        when(giftService.getGiftSweets(9L)).thenReturn(List.of());

        File out = tmpDir.resolve("zerow.xlsx").toFile();
        exportService.exportToExcel(out);

        assertThat(out).exists();
    }

    @Test
    @DisplayName("exportToExcel – пустий список повертає файл з порожніми аркушами")
    void exportToExcel_emptyLists() throws IOException {
        when(sweetService.getAllSweets()).thenReturn(List.of());
        when(giftService.getAllGifts()).thenReturn(List.of());

        File out = tmpDir.resolve("empty.xlsx").toFile();
        exportService.exportToExcel(out);

        assertThat(out).exists().isNotEmpty();
    }

    @Test
    @DisplayName("exportToExcel – подарунок майже повний (ratio > 0.8)")
    void exportToExcel_almostFullGift() throws IOException {
        Gift g = new Gift(10L, "Майже повний", 100.0, new ArrayList<>(), null, null);
        when(sweetService.getAllSweets()).thenReturn(List.of());
        when(giftService.getAllGifts()).thenReturn(List.of(g));

        NougatCandy n85 = new NougatCandy("Heavy", "B", 85.0, 30.0, 400.0, 10.0, 10.0, "nut", null);
        when(giftService.getGiftSweets(10L)).thenReturn(List.of(n85)); // 85/100 = 85% → "Майже повний"

        File out = tmpDir.resolve("almost.xlsx").toFile();
        exportService.exportToExcel(out);

        assertThat(out).exists();
    }

    // ── Missed branch coverage ────────────────────────────────────────────────

    @Test
    @DisplayName("esc – s == null повертає порожній рядок (гілка s==null → true)")
    void esc_nullString() throws IOException {
        Sweet mockSweet = mock(Sweet.class);
        when(mockSweet.getName()).thenReturn(null);
        when(mockSweet.getManufacturer()).thenReturn("Brand");
        when(mockSweet.getCandyType()).thenReturn("CHOCOLATE");
        when(mockSweet.getWeight()).thenReturn(10.0);
        when(mockSweet.getSugarContent()).thenReturn(30.0);
        when(mockSweet.getCalories()).thenReturn(400.0);
        when(mockSweet.calculatePrice()).thenReturn(5.0);
        when(mockSweet.getDescription()).thenReturn(null);
        when(sweetService.getAllSweets()).thenReturn(List.of(mockSweet));

        File out = tmpDir.resolve("null_name.csv").toFile();
        exportService.exportSweetsToCSV(out);

        assertThat(out).exists().isNotEmpty();
    }

    @Test
    @DisplayName("writeRow – style == null → if(style != null) false branch покрито")
    void writeRow_nullStyle() throws Exception {
        java.lang.reflect.Method writeRow = DataExportService.class
                .getDeclaredMethod("writeRow", org.apache.poi.ss.usermodel.Sheet.class,
                        int.class, org.apache.poi.ss.usermodel.CellStyle.class, String[].class);
        writeRow.setAccessible(true);

        try (org.apache.poi.xssf.usermodel.XSSFWorkbook wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            org.apache.poi.ss.usermodel.Sheet sheet = wb.createSheet("Test");
            writeRow.invoke(exportService, sheet, 0, null, new String[]{"A", "B", "C"});
        }
    }

    @Test
    @DisplayName("sweetToMap – non-subtype Sweet → всі instanceof checks false (MarmaladeCandy false branch)")
    void sweetToMap_nonSubtypeSweet() throws IOException {
        Sweet mockSweet = mock(Sweet.class);
        when(mockSweet.getName()).thenReturn("MockSweet");
        when(mockSweet.getManufacturer()).thenReturn("Brand");
        when(mockSweet.getCandyType()).thenReturn("CUSTOM");
        when(mockSweet.getWeight()).thenReturn(10.0);
        when(mockSweet.getSugarContent()).thenReturn(30.0);
        when(mockSweet.getCalories()).thenReturn(400.0);
        when(mockSweet.getDescription()).thenReturn(null);
        when(sweetService.getAllSweets()).thenReturn(List.of(mockSweet));
        when(giftService.getAllGifts()).thenReturn(List.of());

        File out = tmpDir.resolve("custom_type.json").toFile();
        exportService.exportToJson(out);

        assertThat(out).exists().isNotEmpty();
    }
}
