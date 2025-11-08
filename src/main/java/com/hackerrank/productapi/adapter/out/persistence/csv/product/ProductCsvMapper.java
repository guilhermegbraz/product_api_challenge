package com.hackerrank.productapi.adapter.out.persistence.csv.product;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackerrank.productapi.domain.model.Product;

import java.math.BigDecimal;
import java.util.*;

import static com.hackerrank.productapi.adapter.out.persistence.csv.CsvRepository.SEPARATOR;

public class ProductCsvMapper {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final String QUOTE = "\"";
    private static final String ESCAPED_QUOTE = "\"\"";

    public static String serialize(Product product) {
        StringBuilder sb = new StringBuilder();
        sb.append(product.getId()).append(SEPARATOR);
        sb.append(escapeAndQuote(product.getName())).append(SEPARATOR);
        sb.append(escapeAndQuote(product.getDescription())).append(SEPARATOR);
        sb.append(product.getPrice()).append(SEPARATOR);
        sb.append(escapeAndQuote(product.getImageUrl())).append(SEPARATOR);
        sb.append(product.getRating()).append(SEPARATOR);
        sb.append(escapeAndQuote(serializeMap(product.getSpecifications())));
        return sb.toString();
    }

    // DESERIALIZER: from CSV line to Product
    public static Product deserialize(String line) {
        String[] parts = splitCsvLine(line);
        if (parts.length < 7) {
            throw new IllegalArgumentException("Invalid CSV line format. Expected 7 fields, got " + parts.length);
        }

        try {
            UUID id = UUID.fromString(parts[0].trim());
            String name = unquoteAndUnescape(parts[1]);
            String description = unquoteAndUnescape(parts[2]);
            BigDecimal price = new BigDecimal(parts[3].trim());
            String imageUrl = unquoteAndUnescape(parts[4]);
            Float rating = Float.parseFloat(parts[5].trim());
            Map<String, String> specs = deserializeMap(unquoteAndUnescape(parts[6]));

            return Product.createWithId(id, name, description, price, imageUrl, rating, specs);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error deserializing product from CSV line: " + line, e);
        }
    }

    /**
     * Serializa Map como JSON.
     */
    private static String serializeMap(Map<String, String> map) {
        if (map == null || map.isEmpty()) {
            return "{}";
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing specifications", e);
        }
    }

    /**
     * Deserializa JSON para Map.
     */
    private static Map<String, String> deserializeMap(String json) {
        if (json == null || json.trim().isEmpty() || json.equals("{}")) {
            return new HashMap<>();
        }
        try {
            return OBJECT_MAPPER.readValue(json, Map.class);
        } catch (JsonProcessingException e) {
            return new HashMap<>();
        }
    }

    /**
     * Escapa aspas duplas e envolve o valor em aspas se necessário.
     * Segue RFC 4180 (padrão CSV).
     */
    private static String escapeAndQuote(String value) {
        if (value == null || value.isEmpty()) {
            return QUOTE + QUOTE; // Campo vazio = ""
        }

        // Se contém vírgula, quebra de linha ou aspas, deve ser quoted
        boolean needsQuoting = value.contains(SEPARATOR)
                || value.contains(QUOTE)
                || value.contains("\n")
                || value.contains("\r");

        if (needsQuoting) {
            // Escapa aspas duplas duplicando-as
            String escaped = value.replace(QUOTE, ESCAPED_QUOTE);
            return QUOTE + escaped + QUOTE;
        }

        return value;
    }

    /**
     * Remove aspas externas e desescapa aspas internas.
     */
    private static String unquoteAndUnescape(String value) {
        if (value == null) {
            return "";
        }

        String trimmed = value.trim();

        // Remove aspas externas se existirem
        if (trimmed.startsWith(QUOTE) && trimmed.endsWith(QUOTE) && trimmed.length() >= 2) {
            trimmed = trimmed.substring(1, trimmed.length() - 1);
        }

        // Desescapa aspas duplas
        return trimmed.replace(ESCAPED_QUOTE, QUOTE);
    }

    /**
     * Split CSV line respeitando campos quoted (RFC 4180).
     * Implementação robusta que lida com vírgulas dentro de campos quoted.
     */
    private static String[] splitCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char currentChar = line.charAt(i);
            char nextChar = (i + 1 < line.length()) ? line.charAt(i + 1) : '\0';

            if (currentChar == '"') {
                if (insideQuotes && nextChar == '"') {
                    // Escaped quote ("")
                    currentField.append('"');
                    i++; // Skip next quote
                } else {
                    // Toggle quote state
                    insideQuotes = !insideQuotes;
                    currentField.append(currentChar);
                }
            } else if (currentChar == ',' && !insideQuotes) {
                // Field separator
                fields.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(currentChar);
            }
        }

        // Add last field
        fields.add(currentField.toString());

        return fields.toArray(new String[0]);
    }
}

