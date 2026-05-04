package com.app.sweetgift.service;

import com.app.sweetgift.model.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Сервіс для імпорту цукерок з файлів у форматах JSON, CSV та Excel.
 * Для JSON відновлює повну структуру об'єктів; для CSV/Excel — базові поля з типовими значеннями.
 */
public class DataImportService {
    private static final Logger log = LoggerFactory.getLogger(DataImportService.class);

    // ── JSON ──────────────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    public List<Sweet> importSweetsFromJson(File file) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> root = mapper.readValue(file, new TypeReference<>() {});
        List<Map<String, Object>> maps =
                (List<Map<String, Object>>) root.getOrDefault("sweets", List.of());

        List<Sweet> result = new ArrayList<>();
        for (Map<String, Object> m : maps) {
            Sweet s = buildSweetFromMap(m);
            if (s != null) result.add(s);
        }
        log.info("Імпортовано {} цукерок з JSON: {}", result.size(), file);
        return result;
    }

    // ── CSV ───────────────────────────────────────────────────────────────────

    public List<Sweet> importSweetsFromCSV(File file) throws IOException {
        List<Sweet> result = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            if (br.readLine() == null) return result; // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = parseCsv(line);
                if (p.length < 6) continue;
                try {
                    String name     = p[0];
                    String mfr      = p[1];
                    String type     = p[2];
                    double weight   = Double.parseDouble(p[3]);
                    double sugar    = Double.parseDouble(p[4]);
                    double cal      = Double.parseDouble(p[5]);
                    String desc     = p.length > 7 ? p[7] : null;
                    Sweet s = defaultSweet(type, name, mfr, weight, sugar, cal, desc);
                    if (s != null) result.add(s);
                } catch (NumberFormatException e) {
                    log.warn("Пропускаємо рядок CSV: {}", line);
                }
            }
        }
        log.info("Імпортовано {} цукерок з CSV: {}", result.size(), file);
        return result;
    }

    // ── Excel ─────────────────────────────────────────────────────────────────

    public List<Sweet> importSweetsFromExcel(File file) throws IOException {
        List<Sweet> result = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(file);
             XSSFWorkbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet("Цукерки");
            if (sheet == null && wb.getNumberOfSheets() > 0) sheet = wb.getSheetAt(0);
            if (sheet == null) return result;

            boolean first = true;
            for (Row row : sheet) {
                if (first) { first = false; continue; }
                try {
                    String name   = cellStr(row, 0);
                    String mfr    = cellStr(row, 1);
                    String type   = cellStr(row, 2);
                    double weight = cellDbl(row, 3);
                    double sugar  = cellDbl(row, 4);
                    double cal    = cellDbl(row, 5);
                    String desc   = cellStr(row, 7);
                    if (name.isBlank()) continue;
                    Sweet s = defaultSweet(type, name, mfr, weight, sugar, cal, desc.isBlank() ? null : desc);
                    if (s != null) result.add(s);
                } catch (Exception e) {
                    log.warn("Пропускаємо рядок Excel {}: {}", row.getRowNum(), e.getMessage());
                }
            }
        }
        log.info("Імпортовано {} цукерок з Excel: {}", result.size(), file);
        return result;
    }

    // ── Build helpers ─────────────────────────────────────────────────────────

    private Sweet buildSweetFromMap(Map<String, Object> m) {
        try {
            String name  = str(m, "name");
            String mfr   = str(m, "manufacturer");
            String type  = str(m, "candyType");
            double w     = dbl(m, "weight");
            double sugar = dbl(m, "sugarContent");
            double cal   = dbl(m, "calories");
            String desc  = (String) m.get("description");

            Sweet s = switch (type) {
                case "CHOCOLATE" -> new ChocolateCandy(name, mfr, w, sugar, cal,
                        dbl(m, "cocoaPercentage"),
                        strOr(m, "chocolateType", "DARK"),
                        (String) m.get("fillingType"));
                case "HARD_CANDY" -> new HardCandy(name, mfr, w, sugar, cal,
                        strOr(m, "flavor", "Невідомо"),
                        (int) dbl(m, "hardnessLevel"),
                        (String) m.get("shape"));
                case "JELLY_CANDY" -> new JellyCandy(name, mfr, w, sugar, cal,
                        dbl(m, "gelatinPercentage"),
                        strOr(m, "jellType", "Невідомо"),
                        Boolean.TRUE.equals(m.get("hasSugarCoating")),
                        (String) m.get("fruitType"));
                case "NOUGAT_CANDY" -> new NougatCandy(name, mfr, w, sugar, cal,
                        dbl(m, "milkPercentage"),
                        dbl(m, "nutPercentage"),
                        strOr(m, "nutType", "Горіх"),
                        (String) m.get("coating"));
                case "MARMALADE_CANDY" -> new MarmaladeCandy(name, mfr, w, sugar, cal,
                        strOr(m, "fruitBase", "Фрукт"),
                        dbl(m, "pectinPercentage"),
                        Boolean.TRUE.equals(m.get("isGelified")),
                        (String) m.get("coating"));
                default -> defaultSweet(type, name, mfr, w, sugar, cal, desc);
            };
            if (s != null) s.setDescription(desc);
            return s;
        } catch (Exception e) {
            log.warn("Не вдалося розібрати цукерку з даних: {}", e.getMessage());
            return null;
        }
    }

    private Sweet defaultSweet(String type, String name, String mfr,
                                double w, double sugar, double cal, String desc) {
        Sweet s = switch (type.toUpperCase()) {
            case "CHOCOLATE"       -> new ChocolateCandy(name, mfr, w, sugar, cal, 50.0, "DARK", null);
            case "HARD_CANDY"      -> new HardCandy(name, mfr, w, sugar, cal, "Невідомо", 5, null);
            case "JELLY_CANDY"     -> new JellyCandy(name, mfr, w, sugar, cal, 10.0, "Невідомо", false, null);
            case "NOUGAT_CANDY"    -> new NougatCandy(name, mfr, w, sugar, cal, 20.0, 20.0, "Горіх", null);
            case "MARMALADE_CANDY" -> new MarmaladeCandy(name, mfr, w, sugar, cal, "Фрукт", 5.0, false, null);
            default                -> new ChocolateCandy(name, mfr, w, sugar, cal, 50.0, "DARK", null);
        };
        s.setDescription(desc);
        return s;
    }

    // ── Low-level helpers ─────────────────────────────────────────────────────

    private String str(Map<String, Object> m, String key) {
        Object v = m.get(key);
        return v != null ? v.toString() : "";
    }

    private String strOr(Map<String, Object> m, String key, String def) {
        Object v = m.get(key);
        return (v != null && !v.toString().isBlank()) ? v.toString() : def;
    }

    private double dbl(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (v == null) return 0.0;
        if (v instanceof Number n) return n.doubleValue();
        try { return Double.parseDouble(v.toString()); } catch (NumberFormatException e) { return 0.0; }
    }

    private String cellStr(Row row, int col) {
        Cell c = row.getCell(col);
        if (c == null) return "";
        return switch (c.getCellType()) {
            case STRING  -> c.getStringCellValue();
            case NUMERIC -> String.valueOf((long) c.getNumericCellValue());
            default      -> "";
        };
    }

    private double cellDbl(Row row, int col) {
        Cell c = row.getCell(col);
        if (c == null) return 0.0;
        return switch (c.getCellType()) {
            case NUMERIC -> c.getNumericCellValue();
            case STRING  -> { try { yield Double.parseDouble(c.getStringCellValue()); } catch (NumberFormatException e) { yield 0.0; } }
            default      -> 0.0;
        };
    }

    private String[] parseCsv(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQ = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQ && i + 1 < line.length() && line.charAt(i + 1) == '"') { sb.append('"'); i++; }
                else inQ = !inQ;
            } else if (ch == ',' && !inQ) {
                out.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(ch);
            }
        }
        out.add(sb.toString().trim());
        return out.toArray(new String[0]);
    }
}
