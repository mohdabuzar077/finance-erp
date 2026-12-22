package com.example.filereader.service;

import com.example.filereader.dto.ParsedFile;
import com.example.filereader.dto.ParsedFile.SheetData;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class FileParserService {

    private static final int MAX_ROWS_PER_SHEET = 10_000;

    public ParsedFile parse(MultipartFile file) throws IOException {
        String name = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String lower = name.toLowerCase(Locale.ROOT);

        if (lower.endsWith(".txt") || lower.endsWith(".csv") || lower.endsWith(".log")) {
            return parseText(name, file.getInputStream());
        }
        if (lower.endsWith(".xlsx") || lower.endsWith(".xls")) {
            return parseExcel(name, file.getInputStream());
        }
        throw new IllegalArgumentException("Unsupported file type. Please upload .txt, .xlsx or .xls");
    }

    private ParsedFile parseText(String name, InputStream in) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null && lines.size() < MAX_ROWS_PER_SHEET) {
                lines.add(line);
            }
        }
        return new ParsedFile(name, "text", lines, null);
    }

    private ParsedFile parseExcel(String name, InputStream in) throws IOException {
        List<SheetData> sheets = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();
        try (Workbook wb = WorkbookFactory.create(in)) {
            FormulaEvaluator evaluator = wb.getCreationHelper().createFormulaEvaluator();
            for (Sheet sheet : wb) {
                List<List<String>> all = new ArrayList<>();
                int maxCols = 0;
                for (Row row : sheet) {
                    if (all.size() >= MAX_ROWS_PER_SHEET) break;
                    int last = Math.max(row.getLastCellNum(), 0);
                    List<String> cells = new ArrayList<>(last);
                    for (int c = 0; c < last; c++) {
                        Cell cell = row.getCell(c, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                        cells.add(cell == null ? "" : formatter.formatCellValue(cell, evaluator));
                    }
                    maxCols = Math.max(maxCols, cells.size());
                    all.add(cells);
                }
                if (all.isEmpty()) {
                    sheets.add(new SheetData(sheet.getSheetName(), List.of(), List.of()));
                    continue;
                }
                // pad rows so every row has the same number of columns
                for (List<String> r : all) while (r.size() < maxCols) r.add("");
                List<String> headers = all.get(0);
                List<List<String>> rows = all.subList(1, all.size());
                sheets.add(new SheetData(sheet.getSheetName(), headers, new ArrayList<>(rows)));
            }
        }
        return new ParsedFile(name, "excel", null, sheets);
    }
}
