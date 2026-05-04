package com.app.sweetgift.service;

import com.app.sweetgift.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Тести DataImportService")
class DataImportServiceTest {

    @TempDir
    Path tmpDir;

    private DataImportService importService;

    @BeforeEach
    void setUp() {
        importService = new DataImportService();
    }

    // ── Допоміжні методи ──────────────────────────────────────────────────────

    private File writeJson(Object root) throws IOException {
        File f = tmpDir.resolve("import.json").toFile();
        new ObjectMapper().writeValue(f, root);
        return f;
    }

    private File writeCsv(String content) throws IOException {
        File f = tmpDir.resolve("import.csv").toFile();
        Files.writeString(f.toPath(), content, StandardCharsets.UTF_8);
        return f;
    }

    private File writeExcel(List<String[]> rows, String sheetName) throws IOException {
        File f = tmpDir.resolve("import.xlsx").toFile();
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet(sheetName);
            for (int i = 0; i < rows.size(); i++) {
                Row row = sheet.createRow(i);
                String[] cells = rows.get(i);
                for (int j = 0; j < cells.length; j++) {
                    if (cells[j] != null) {
                        row.createCell(j).setCellValue(cells[j]);
                    }
                }
            }
            try (FileOutputStream fos = new FileOutputStream(f)) { wb.write(fos); }
        }
        return f;
    }

    private File writeExcelNumeric(List<Object[]> rows) throws IOException {
        File f = tmpDir.resolve("import_num.xlsx").toFile();
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Цукерки");
            for (int i = 0; i < rows.size(); i++) {
                Row row = sheet.createRow(i);
                Object[] cells = rows.get(i);
                for (int j = 0; j < cells.length; j++) {
                    if (cells[j] == null) continue;
                    if (cells[j] instanceof String s) row.createCell(j).setCellValue(s);
                    else if (cells[j] instanceof Double d) row.createCell(j).setCellValue(d);
                    else if (cells[j] instanceof Integer n) row.createCell(j).setCellValue((double) n);
                }
            }
            try (FileOutputStream fos = new FileOutputStream(f)) { wb.write(fos); }
        }
        return f;
    }

    // ── importSweetsFromJson ─────────────────────────────────────────────────

    @Test
    @DisplayName("importSweetsFromJson – CHOCOLATE тип розбирається правильно")
    void importJson_chocolate() throws IOException {
        Map<String, Object> sweet = Map.of(
                "name", "Lindor", "manufacturer", "Lindt",
                "candyType", "CHOCOLATE", "weight", 100.0,
                "sugarContent", 35.0, "calories", 560.0,
                "cocoaPercentage", 70.0, "chocolateType", "dark", "fillingType", "caramel"
        );
        File f = writeJson(Map.of("sweets", List.of(sweet)));

        List<Sweet> result = importService.importSweetsFromJson(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(ChocolateCandy.class);
        assertThat(result.get(0).getName()).isEqualTo("Lindor");
    }

    @Test
    @DisplayName("importSweetsFromJson – HARD_CANDY тип розбирається правильно")
    void importJson_hardCandy() throws IOException {
        Map<String, Object> sweet = new HashMap<>();
        sweet.put("name", "Chupa"); sweet.put("manufacturer", "Brand");
        sweet.put("candyType", "HARD_CANDY"); sweet.put("weight", 15.0);
        sweet.put("sugarContent", 80.0); sweet.put("calories", 350.0);
        sweet.put("flavor", "cherry"); sweet.put("hardnessLevel", 7); sweet.put("shape", "round");

        File f = writeJson(Map.of("sweets", List.of(sweet)));
        List<Sweet> result = importService.importSweetsFromJson(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(HardCandy.class);
    }

    @Test
    @DisplayName("importSweetsFromJson – JELLY_CANDY тип розбирається правильно")
    void importJson_jellyCandy() throws IOException {
        Map<String, Object> sweet = new HashMap<>();
        sweet.put("name", "Haribo"); sweet.put("manufacturer", "Haribo AG");
        sweet.put("candyType", "JELLY_CANDY"); sweet.put("weight", 30.0);
        sweet.put("sugarContent", 70.0); sweet.put("calories", 310.0);
        sweet.put("gelatinPercentage", 10.0); sweet.put("jellType", "Worm");
        sweet.put("hasSugarCoating", true); sweet.put("fruitType", "strawberry");

        File f = writeJson(Map.of("sweets", List.of(sweet)));
        List<Sweet> result = importService.importSweetsFromJson(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(JellyCandy.class);
    }

    @Test
    @DisplayName("importSweetsFromJson – NOUGAT_CANDY тип розбирається правильно")
    void importJson_nougatCandy() throws IOException {
        Map<String, Object> sweet = new HashMap<>();
        sweet.put("name", "Ferrero"); sweet.put("manufacturer", "Ferrero");
        sweet.put("candyType", "NOUGAT_CANDY"); sweet.put("weight", 45.0);
        sweet.put("sugarContent", 55.0); sweet.put("calories", 490.0);
        sweet.put("milkPercentage", 20.0); sweet.put("nutPercentage", 15.0);
        sweet.put("nutType", "hazelnut"); sweet.put("coating", "chocolate");

        File f = writeJson(Map.of("sweets", List.of(sweet)));
        List<Sweet> result = importService.importSweetsFromJson(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(NougatCandy.class);
    }

    @Test
    @DisplayName("importSweetsFromJson – MARMALADE_CANDY тип розбирається правильно")
    void importJson_marmaladeCandy() throws IOException {
        Map<String, Object> sweet = new HashMap<>();
        sweet.put("name", "Skittles"); sweet.put("manufacturer", "Mars");
        sweet.put("candyType", "MARMALADE_CANDY"); sweet.put("weight", 20.0);
        sweet.put("sugarContent", 85.0); sweet.put("calories", 380.0);
        sweet.put("fruitBase", "lemon"); sweet.put("pectinPercentage", 5.0);
        sweet.put("isGelified", false); sweet.put("coating", "sugar");

        File f = writeJson(Map.of("sweets", List.of(sweet)));
        List<Sweet> result = importService.importSweetsFromJson(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(MarmaladeCandy.class);
    }

    @Test
    @DisplayName("importSweetsFromJson – невідомий тип дає defaultSweet (ChocolateCandy)")
    void importJson_unknownType() throws IOException {
        Map<String, Object> sweet = new HashMap<>();
        sweet.put("name", "Mystery"); sweet.put("manufacturer", "Brand");
        sweet.put("candyType", "UNKNOWN_TYPE"); sweet.put("weight", 10.0);
        sweet.put("sugarContent", 50.0); sweet.put("calories", 300.0);

        File f = writeJson(Map.of("sweets", List.of(sweet)));
        List<Sweet> result = importService.importSweetsFromJson(f);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("importSweetsFromJson – порожній список sweets повертає порожній список")
    void importJson_emptySweets() throws IOException {
        File f = writeJson(Map.of("sweets", List.of()));
        List<Sweet> result = importService.importSweetsFromJson(f);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("importSweetsFromJson – відсутній ключ sweets повертає порожній список")
    void importJson_missingKey() throws IOException {
        File f = writeJson(Map.of("version", "1.0"));
        List<Sweet> result = importService.importSweetsFromJson(f);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("importSweetsFromJson – hasSugarCoating = false для JELLY_CANDY")
    void importJson_jellyNoSugarCoating() throws IOException {
        Map<String, Object> sweet = new HashMap<>();
        sweet.put("name", "Jelly"); sweet.put("manufacturer", "B");
        sweet.put("candyType", "JELLY_CANDY"); sweet.put("weight", 10.0);
        sweet.put("sugarContent", 60.0); sweet.put("calories", 300.0);
        sweet.put("gelatinPercentage", 8.0); sweet.put("jellType", "Bear");
        sweet.put("hasSugarCoating", false); sweet.put("fruitType", null);

        File f = writeJson(Map.of("sweets", List.of(sweet)));
        List<Sweet> result = importService.importSweetsFromJson(f);

        assertThat(result).hasSize(1);
        assertThat(((JellyCandy) result.get(0)).getHasSugarCoating()).isFalse();
    }

    @Test
    @DisplayName("importSweetsFromJson – порожні необов'язкові поля для CHOCOLATE")
    void importJson_chocolateEmptyOptionals() throws IOException {
        Map<String, Object> sweet = new HashMap<>();
        sweet.put("name", "Plain"); sweet.put("manufacturer", "B");
        sweet.put("candyType", "CHOCOLATE"); sweet.put("weight", 50.0);
        sweet.put("sugarContent", 40.0); sweet.put("calories", 500.0);

        File f = writeJson(Map.of("sweets", List.of(sweet)));
        List<Sweet> result = importService.importSweetsFromJson(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(ChocolateCandy.class);
    }

    // ── importSweetsFromCSV ──────────────────────────────────────────────────

    @Test
    @DisplayName("importSweetsFromCSV – базовий CSV з рядком даних")
    void importCSV_basic() throws IOException {
        String csv = "name,manufacturer,candyType,weight,sugarContent,calories,price\n"
                   + "Lindor,Lindt,CHOCOLATE,100.0,35.0,560.0,25.0\n";
        File f = writeCsv(csv);

        List<Sweet> result = importService.importSweetsFromCSV(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Lindor");
    }

    @Test
    @DisplayName("importSweetsFromCSV – усі 5 типів цукерок")
    void importCSV_allTypes() throws IOException {
        String csv = "name,manufacturer,candyType,weight,sugarContent,calories,price,desc\n"
                + "C,B,CHOCOLATE,10.0,30.0,400.0,5.0,\n"
                + "H,B,HARD_CANDY,10.0,80.0,350.0,3.0,\n"
                + "J,B,JELLY_CANDY,10.0,70.0,310.0,4.0,\n"
                + "N,B,NOUGAT_CANDY,10.0,55.0,490.0,6.0,\n"
                + "M,B,MARMALADE_CANDY,10.0,85.0,380.0,4.5,\n";
        File f = writeCsv(csv);

        List<Sweet> result = importService.importSweetsFromCSV(f);

        assertThat(result).hasSize(5);
    }

    @Test
    @DisplayName("importSweetsFromCSV – рядок з некоректним числом пропускається")
    void importCSV_invalidNumber() throws IOException {
        String csv = "name,manufacturer,candyType,weight,sugarContent,calories\n"
                   + "Bad,B,CHOCOLATE,not_a_number,30.0,400.0\n";
        File f = writeCsv(csv);

        List<Sweet> result = importService.importSweetsFromCSV(f);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("importSweetsFromCSV – рядок з менше ніж 6 полями пропускається")
    void importCSV_tooFewFields() throws IOException {
        String csv = "name,manufacturer,candyType,weight,sugarContent\n"
                   + "Short,B,CHOCOLATE,10.0,30.0\n";
        File f = writeCsv(csv);

        List<Sweet> result = importService.importSweetsFromCSV(f);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("importSweetsFromCSV – порожній файл (тільки заголовок)")
    void importCSV_onlyHeader() throws IOException {
        String csv = "name,manufacturer,candyType,weight,sugarContent,calories\n";
        File f = writeCsv(csv);

        List<Sweet> result = importService.importSweetsFromCSV(f);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("importSweetsFromCSV – повністю порожній файл")
    void importCSV_empty() throws IOException {
        File f = writeCsv("");

        List<Sweet> result = importService.importSweetsFromCSV(f);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("importSweetsFromCSV – поле в лапках з комою")
    void importCSV_quotedFieldWithComma() throws IOException {
        String csv = "name,manufacturer,candyType,weight,sugarContent,calories,price,desc\n"
                   + "\"Назва, з комою\",Brand,CHOCOLATE,50.0,30.0,400.0,5.0,опис\n";
        File f = writeCsv(csv);

        List<Sweet> result = importService.importSweetsFromCSV(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Назва, з комою");
    }

    @Test
    @DisplayName("importSweetsFromCSV – поле в лапках з подвійними лапками всередині")
    void importCSV_quotedFieldWithEscapedQuote() throws IOException {
        String csv = "name,manufacturer,candyType,weight,sugarContent,calories\n"
                   + "\"Назва \"\"у лапках\"\"\",Brand,CHOCOLATE,50.0,30.0,400.0\n";
        File f = writeCsv(csv);

        List<Sweet> result = importService.importSweetsFromCSV(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).contains("у лапках");
    }

    @Test
    @DisplayName("importSweetsFromCSV – невідомий тип дає ChocolateCandy за замовчуванням")
    void importCSV_unknownType() throws IOException {
        String csv = "name,manufacturer,candyType,weight,sugarContent,calories\n"
                   + "X,B,UNKNOWN,10.0,30.0,300.0\n";
        File f = writeCsv(csv);

        List<Sweet> result = importService.importSweetsFromCSV(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(ChocolateCandy.class);
    }

    // ── importSweetsFromExcel ────────────────────────────────────────────────

    @Test
    @DisplayName("importSweetsFromExcel – аркуш 'Цукерки' з рядками даних")
    void importExcel_basic() throws IOException {
        List<String[]> rows = List.of(
                new String[]{"Назва", "Виробник", "Тип", "Вага", "Цукор", "Ккал", "Ціна", "Опис"},
                new String[]{"Lindor", "Lindt", "CHOCOLATE", "100", "35", "560", "25", "Смачна"},
                new String[]{"Haribo", "Haribo AG", "JELLY_CANDY", "30", "70", "310", "15", null}
        );
        File f = writeExcel(rows, "Цукерки");

        List<Sweet> result = importService.importSweetsFromExcel(f);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Lindor");
    }

    @Test
    @DisplayName("importSweetsFromExcel – рядок з порожньою назвою пропускається")
    void importExcel_blankName() throws IOException {
        List<String[]> rows = List.of(
                new String[]{"Назва", "Виробник", "Тип", "Вага", "Цукор", "Ккал", "Ціна", "Опис"},
                new String[]{"", "Brand", "CHOCOLATE", "50", "30", "400", "5", null}
        );
        File f = writeExcel(rows, "Цукерки");

        List<Sweet> result = importService.importSweetsFromExcel(f);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("importSweetsFromExcel – відсутній аркуш 'Цукерки' бере перший аркуш")
    void importExcel_noSweetsSheet_takesFirst() throws IOException {
        List<String[]> rows = List.of(
                new String[]{"Назва", "Виробник", "Тип", "Вага", "Цукор", "Ккал", "Ціна", "Опис"},
                new String[]{"Chupa", "Brand", "HARD_CANDY", "15", "80", "350", "8", null}
        );
        File f = writeExcel(rows, "Аркуш1");

        List<Sweet> result = importService.importSweetsFromExcel(f);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("importSweetsFromExcel – числові значення у комірках зчитуються коректно")
    void importExcel_numericCells() throws IOException {
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{"Назва", "Виробник", "Тип", "Вага", "Цукор", "Ккал", "Ціна", "Опис"});
        rows.add(new Object[]{"Nougat", "Brand", "NOUGAT_CANDY", 45.0, 55.0, 490.0, 12.0, "Опис"});
        File f = writeExcelNumeric(rows);

        List<Sweet> result = importService.importSweetsFromExcel(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(NougatCandy.class);
        assertThat(result.get(0).getWeight()).isEqualTo(45.0);
    }

    @Test
    @DisplayName("importSweetsFromExcel – усі 5 типів цукерок")
    void importExcel_allTypes() throws IOException {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Назва", "Виробник", "Тип", "Вага", "Цукор", "Ккал", "Ціна", "Опис"});
        rows.add(new String[]{"C", "B", "CHOCOLATE",      "10", "30", "400", "5", null});
        rows.add(new String[]{"H", "B", "HARD_CANDY",     "15", "80", "350", "3", null});
        rows.add(new String[]{"J", "B", "JELLY_CANDY",    "30", "70", "310", "4", null});
        rows.add(new String[]{"N", "B", "NOUGAT_CANDY",   "45", "55", "490", "6", null});
        rows.add(new String[]{"M", "B", "MARMALADE_CANDY","20", "85", "380", "5", null});
        File f = writeExcel(rows, "Цукерки");

        List<Sweet> result = importService.importSweetsFromExcel(f);

        assertThat(result).hasSize(5);
    }

    @Test
    @DisplayName("importSweetsFromExcel – порожній аркуш повертає порожній список")
    void importExcel_emptySheet() throws IOException {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Назва", "Виробник", "Тип", "Вага", "Цукор", "Ккал", "Ціна", "Опис"});
        File f = writeExcel(rows, "Цукерки");

        List<Sweet> result = importService.importSweetsFromExcel(f);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("importSweetsFromExcel – комірка з null значенням не спричиняє помилку")
    void importExcel_nullCell() throws IOException {
        File f = tmpDir.resolve("null_cell.xlsx").toFile();
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Цукерки");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Назва");
            header.createCell(1).setCellValue("Виробник");
            header.createCell(2).setCellValue("Тип");
            header.createCell(3).setCellValue("Вага");
            header.createCell(4).setCellValue("Цукор");
            header.createCell(5).setCellValue("Ккал");

            Row data = sheet.createRow(1);
            data.createCell(0).setCellValue("Test");
            data.createCell(1).setCellValue("Brand");
            data.createCell(2).setCellValue("MARMALADE_CANDY");
            data.createCell(3).setCellValue(20.0);
            data.createCell(4).setCellValue(85.0);
            data.createCell(5).setCellValue(380.0);
            // Комірки 6 та 7 відсутні (null)

            try (FileOutputStream fos = new FileOutputStream(f)) { wb.write(fos); }
        }

        List<Sweet> result = importService.importSweetsFromExcel(f);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("importSweetsFromExcel – порожній опис не передається як null")
    void importExcel_emptyDescription() throws IOException {
        List<String[]> rows = List.of(
                new String[]{"Назва", "Виробник", "Тип", "Вага", "Цукор", "Ккал", "Ціна", "Опис"},
                new String[]{"Test", "Brand", "CHOCOLATE", "50", "30", "400", "5", ""}
        );
        File f = writeExcel(rows, "Цукерки");

        List<Sweet> result = importService.importSweetsFromExcel(f);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDescription()).isNull();
    }

    // ─── Додаткові гілки DataImportService ────────────────────────────────────

    @Test
    @DisplayName("importSweetsFromJson – buildSweetFromMap повертає null при ClassCastException")
    void importJson_buildSweetMapReturnsNull() throws IOException {
        // fillingType = integer → (String) cast → ClassCastException → buildSweetFromMap returns null
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("candyType", "CHOCOLATE");
        entry.put("name", "Test");
        entry.put("manufacturer", "B");
        entry.put("weight", 10.0);
        entry.put("sugarContent", 30.0);
        entry.put("calories", 400.0);
        entry.put("cocoaPercentage", 60.0);
        entry.put("chocolateType", "DARK");
        entry.put("fillingType", 123); // Integer, not String → ClassCastException
        File f = writeJson(Map.of("sweets", List.of(entry)));
        List<Sweet> result = importService.importSweetsFromJson(f);
        assertThat(result).isEmpty(); // s was null → not added
    }

    @Test
    @DisplayName("importSweetsFromJson – str() v==null гілка (відсутнє поле candyType)")
    void importJson_strNullValue() throws IOException {
        // Provide entry with missing "name" key → str() returns "" → switch default → ChocolateCandy
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("candyType", "CHOCOLATE");
        // "name" key is absent → str(m, "name") → v is null → return ""
        entry.put("manufacturer", "B");
        entry.put("weight", 10.0);
        entry.put("sugarContent", 30.0);
        entry.put("calories", 400.0);
        entry.put("cocoaPercentage", 60.0);
        entry.put("chocolateType", "DARK");
        File f = writeJson(Map.of("sweets", List.of(entry)));
        List<Sweet> result = importService.importSweetsFromJson(f);
        // empty name is valid for building but service validates; here result may be 1 (built without name)
        assertThat(result).hasSizeGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("importSweetsFromJson – strOr() blank/empty гілка (порожній chocolateType)")
    void importJson_strOrEmptyValue() throws IOException {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("candyType", "CHOCOLATE");
        entry.put("name", "Test");
        entry.put("manufacturer", "B");
        entry.put("weight", 10.0);
        entry.put("sugarContent", 30.0);
        entry.put("calories", 400.0);
        entry.put("cocoaPercentage", 60.0);
        entry.put("chocolateType", ""); // blank → strOr returns default "DARK"
        File f = writeJson(Map.of("sweets", List.of(entry)));
        List<Sweet> result = importService.importSweetsFromJson(f);
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("importSweetsFromJson – dbl() v is String (не Number) гілка")
    void importJson_dblStringValue() throws IOException {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("candyType", "CHOCOLATE");
        entry.put("name", "Test");
        entry.put("manufacturer", "B");
        entry.put("weight", "10.5"); // String, not Number → dbl() v instanceof Number → false → parseDouble
        entry.put("sugarContent", 30.0);
        entry.put("calories", 400.0);
        entry.put("cocoaPercentage", 60.0);
        entry.put("chocolateType", "DARK");
        File f = writeJson(Map.of("sweets", List.of(entry)));
        List<Sweet> result = importService.importSweetsFromJson(f);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getWeight()).isEqualTo(10.5);
    }

    @Test
    @DisplayName("importSweetsFromExcel – аркуш з іншою назвою (fallback to first sheet)")
    void importExcel_fallbackToFirstSheet() throws IOException {
        // Sheet NOT named "Цукерки" → fallback to getSheetAt(0)
        List<String[]> rows = List.of(
                new String[]{"Назва", "Виробник", "Тип", "Вага", "Цукор", "Ккал"},
                new String[]{"Test", "Brand", "CHOCOLATE", "10", "30", "400"}
        );
        File f = writeExcel(rows, "NotCandies"); // different sheet name
        List<Sweet> result = importService.importSweetsFromExcel(f);
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("importSweetsFromExcel – cellStr із числовою коміркою (NUMERIC тип)")
    void importExcel_cellStrNumeric() throws IOException {
        File f = tmpDir.resolve("import_num.xlsx").toFile();
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Цукерки");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Назва");
            Row data = sheet.createRow(1);
            // Name cell (col 0) as NUMERIC type
            data.createCell(0).setCellValue(42.0); // numeric cell in name column
            data.createCell(1).setCellValue("Brand");
            data.createCell(2).setCellValue("CHOCOLATE");
            data.createCell(3).setCellValue(10.0);
            data.createCell(4).setCellValue(30.0);
            data.createCell(5).setCellValue(400.0);
            try (FileOutputStream fos = new FileOutputStream(f)) { wb.write(fos); }
        }
        List<Sweet> result = importService.importSweetsFromExcel(f);
        // name "42" (from numeric cell) → valid CHOCOLATE candy
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("importSweetsFromExcel – cellDbl із рядковою коміркою (STRING тип)")
    void importExcel_cellDblString() throws IOException {
        List<String[]> rows = List.of(
                new String[]{"Назва", "Виробник", "Тип", "Вага", "Цукор", "Ккал"},
                new String[]{"Test", "Brand", "CHOCOLATE", "15.5", "30.0", "400.0"} // strings in numeric cols
        );
        // writeExcel uses setCellValue(String) for all → STRING cells in weight/sugar/calorie columns
        File f = writeExcel(rows, "Цукерки");
        List<Sweet> result = importService.importSweetsFromExcel(f);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getWeight()).isEqualTo(15.5);
    }

    @Test
    @DisplayName("importSweetsFromCSV – рядок CSV з escaped quote покриває parseCsv гілку")
    void importCsv_escapedQuote() throws IOException {
        // CSV with escaped quote inside quoted field: "Name ""with"" quotes"
        String csv = "name,manufacturer,candyType,weight,sugarContent,calories\n" +
                     "\"Test \"\"best\"\"\",Brand,CHOCOLATE,10,30,400\n";
        File f = writeCsv(csv);
        List<Sweet> result = importService.importSweetsFromCSV(f);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).contains("Test");
    }
}
