package com.voidmain.analytics.service;

import com.voidmain.analytics.model.OrderRecord;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class OrderProcessor {

    public List<OrderRecord> loadFromCsv(Path csvPath) throws IOException {
        if (!Files.exists(csvPath)) {
            throw new IOException("Input CSV file not found: " + csvPath);
        }

        try (BufferedReader reader = Files.newBufferedReader(csvPath)) {
            return reader.lines()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .map(this::parseLine)
                    .toList();
        }
    }

    private OrderRecord parseLine(String line) {
        String[] parts = line.split(",");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Malformed CSV row: " + line);
        }
        double amount;
        try {
            amount = Double.parseDouble(parts[3].trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid amount in row: " + line, ex);
        }
        return new OrderRecord(parts[0], parts[1], parts[2], amount);
    }

    public Set<String> getUniqueCategories(List<OrderRecord> orders) {
        return orders.stream()
                .map(OrderRecord::getCategory)
                .collect(Collectors.toSet());
    }

    public List<OrderRecord> sortByAmountDesc(List<OrderRecord> orders) {
        return orders.stream()
                .sorted(Comparator.comparingDouble(OrderRecord::getAmount).reversed())
                .toList();
    }

    public Map<String, Double> totalByCategory(List<OrderRecord> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        OrderRecord::getCategory,
                        Collectors.summingDouble(OrderRecord::getAmount)
                ));
    }

    public void writeSummaryReport(Path outputPath, List<OrderRecord> orders) throws IOException {
        Map<String, Double> totals = totalByCategory(orders);
        Set<String> categories = getUniqueCategories(orders);
        List<OrderRecord> sorted = sortByAmountDesc(orders);

        try (BufferedWriter writer = Files.newBufferedWriter(outputPath)) {
            writer.write("ORDER ANALYTICS REPORT\n");
            writer.write("======================\n");
            writer.write("Unique Categories: " + categories + "\n\n");
            writer.write("Totals by Category:\n");
            totals.forEach((cat, sum) -> {
                try {
                    writer.write(String.format("  - %s: $%.2f%n", cat, sum));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            writer.write("\nOrders Sorted by Amount (High to Low):\n");
            for (OrderRecord rec : sorted) {
                writer.write("  " + rec + "\n");
            }
        }
    }
}