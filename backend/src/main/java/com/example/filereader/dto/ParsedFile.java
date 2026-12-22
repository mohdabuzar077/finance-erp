package com.example.filereader.dto;

import java.util.List;

/**
 * type = "text" -> lines is populated
 * type = "excel" -> sheets is populated
 */
public record ParsedFile(String fileName, String type, List<String> lines, List<SheetData> sheets) {

    public record SheetData(String name, List<String> headers, List<List<String>> rows) {}
}
