package com.app.sweetgift.service;

import com.app.sweetgift.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Сервіс для експорту даних (цукерки та подарунки) у форматах JSON, CSV та Excel.
 */
public class DataExportService {
    private static final Logger log = LoggerFactory.getLogger(DataExportService.class);

    private final SweetService sweetService;
    private final GiftService  giftService;

    public DataExportService(SweetService sweetService, GiftService giftService) {
        this.sweetService = sweetService;
        this.giftService  = giftService;
    }

    // ── JSON ──────────────────────────────────────────────────────────────────

    public void exportToJson(File file) throws IOException {
        List<Sweet> sweets = sweetService.getAllSweets();
        List<Gift>  gifts  = giftService.getAllGifts();

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("version", "1.0");
        root.put("sweets", sweets.stream().map(this::sweetToMap).toList());
        root.put("gifts", gifts.stream().map(g -> {
            List<Sweet> gs = giftService.getGiftSweets(g.getId());
            return giftToMap(g, gs);
        }).toList());

        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.writeValue(file, root);
        log.info("Експортовано {} цукерок + {} подарунків у JSON: {}", sweets.size(), gifts.size(), file);
    }

    // ── CSV ───────────────────────────────────────────────────────────────────

    public void exportSweetsToCSV(File file) throws IOException {
        List<Sweet> sweets = sweetService.getAllSweets();
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            pw.println("name,manufacturer,candyType,weight,sugarContent,calories,price,description");
            for (Sweet s : sweets) {
                pw.printf("%s,%s,%s,%.2f,%.2f,%.2f,%.2f,%s%n",
                        esc(s.getName()),
                        esc(s.getManufacturer()),
                        s.getCandyType(),
                        s.getWeight(),
                        s.getSugarContent(),
                        s.getCalories(),
                        s.calculatePrice(),
                        esc(s.getDescription() != null ? s.getDescription() : ""));
            }
        }
        log.info("Експортовано {} цукерок у CSV: {}", sweets.size(), file);
    }

    // ── Excel ─────────────────────────────────────────────────────────────────

    public void exportToExcel(File file) throws IOException {
        List<Sweet> sweets = sweetService.getAllSweets();
        List<Gift>  gifts  = giftService.getAllGifts();

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            CellStyle hdr = headerStyle(wb);

            // Sheet 1 — Цукерки
            Sheet ss = wb.createSheet("Цукерки");
            writeRow(ss, 0, hdr, "Назва", "Виробник", "Тип", "Вага (г)", "Цукор (%)", "Ккал", "Ціна (грн)", "Опис");
            for (int i = 0; i < sweets.size(); i++) {
                Sweet s = sweets.get(i);
                Row r = ss.createRow(i + 1);
                r.createCell(0).setCellValue(s.getName());
                r.createCell(1).setCellValue(s.getManufacturer());
                r.createCell(2).setCellValue(s.getCandyType());
                r.createCell(3).setCellValue(s.getWeight());
                r.createCell(4).setCellValue(s.getSugarContent());
                r.createCell(5).setCellValue(s.getCalories());
                r.createCell(6).setCellValue(s.calculatePrice());
                r.createCell(7).setCellValue(s.getDescription() != null ? s.getDescription() : "");
            }
            for (int i = 0; i < 8; i++) ss.autoSizeColumn(i);

            // Sheet 2 — Подарунки
            Sheet gs = wb.createSheet("Подарунки");
            writeRow(gs, 0, hdr, "Назва", "Макс вага (г)", "Поточна вага (г)", "К-сть цукерок", "Статус");
            for (int i = 0; i < gifts.size(); i++) {
                Gift g = gifts.get(i);
                List<Sweet> gSweets = giftService.getGiftSweets(g.getId());
                double totalW = gSweets.stream().mapToDouble(Sweet::getWeight).sum();
                double ratio  = g.getMaxWeight() > 0 ? totalW / g.getMaxWeight() : 0;
                String status = ratio >= 1.0 ? "Повний" : ratio > 0.8 ? "Майже повний" : "Вільний";
                Row r = gs.createRow(i + 1);
                r.createCell(0).setCellValue(g.getGiftName());
                r.createCell(1).setCellValue(g.getMaxWeight());
                r.createCell(2).setCellValue(totalW);
                r.createCell(3).setCellValue(gSweets.size());
                r.createCell(4).setCellValue(status);
            }
            for (int i = 0; i < 5; i++) gs.autoSizeColumn(i);

            try (FileOutputStream fos = new FileOutputStream(file)) { wb.write(fos); }
        }
        log.info("Експортовано {} цукерок + {} подарунків у Excel: {}", sweets.size(), gifts.size(), file);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Map<String, Object> sweetToMap(Sweet s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name",         s.getName());
        m.put("manufacturer", s.getManufacturer());
        m.put("candyType",    s.getCandyType());
        m.put("weight",       s.getWeight());
        m.put("sugarContent", s.getSugarContent());
        m.put("calories",     s.getCalories());
        m.put("description",  s.getDescription());
        if (s instanceof ChocolateCandy c) {
            m.put("cocoaPercentage", c.getCocoaPercentage());
            m.put("chocolateType",   c.getChocolateType());
            m.put("fillingType",     c.getFillingType());
        } else if (s instanceof HardCandy h) {
            m.put("flavor",        h.getFlavor());
            m.put("hardnessLevel", h.getHardnessLevel());
            m.put("shape",         h.getShape());
        } else if (s instanceof JellyCandy j) {
            m.put("gelatinPercentage", j.getGelatinPercentage());
            m.put("jellType",          j.getJellType());
            m.put("hasSugarCoating",   j.getHasSugarCoating());
            m.put("fruitType",         j.getFruitType());
        } else if (s instanceof NougatCandy n) {
            m.put("milkPercentage", n.getMilkPercentage());
            m.put("nutPercentage",  n.getNutPercentage());
            m.put("nutType",        n.getNutType());
            m.put("coating",        n.getCoating());
        } else if (s instanceof MarmaladeCandy mc) {
            m.put("fruitBase",        mc.getFruitBase());
            m.put("pectinPercentage", mc.getPectinPercentage());
            m.put("isGelified",       mc.getIsGelified());
            m.put("coating",          mc.getCoating());
        }
        return m;
    }

    private Map<String, Object> giftToMap(Gift g, List<Sweet> sweets) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("giftName",  g.getGiftName());
        m.put("maxWeight", g.getMaxWeight());
        m.put("sweets", sweets.stream().map(Sweet::getName).toList());
        return m;
    }

    private void writeRow(Sheet sheet, int rowIdx, CellStyle style, String... values) {
        Row row = sheet.createRow(rowIdx);
        for (int i = 0; i < values.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(values[i]);
            if (style != null) cell.setCellStyle(style);
        }
    }

    private CellStyle headerStyle(Workbook wb) {
        CellStyle cs = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        cs.setFont(font);
        cs.setFillForegroundColor(IndexedColors.LAVENDER.getIndex());
        cs.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return cs;
    }

    private String esc(String s) {
        if (s == null || s.isEmpty()) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }
}
