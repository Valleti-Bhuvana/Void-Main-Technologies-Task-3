package com.voidmain.analytics;

import com.voidmain.analytics.model.OrderRecord;
import com.voidmain.analytics.repository.Repository;
import com.voidmain.analytics.service.OrderProcessor;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Path inputFile = Path.of("data/orders.csv");
        Path reportFile = Path.of("data/report.txt");

        OrderProcessor processor = new OrderProcessor();
        Repository<OrderRecord, String> repo = new Repository<>(OrderRecord::getOrderId);

        try {
            List<OrderRecord> loaded = processor.loadFromCsv(inputFile);
            loaded.forEach(repo::save);

            System.out.println("--- Sorted Orders (Amount Desc) ---");
            processor.sortByAmountDesc(repo.findAll()).forEach(System.out::println);

            System.out.println("\n--- Unique Categories ---");
            System.out.println(processor.getUniqueCategories(repo.findAll()));

            System.out.println("\n--- Lookup with Optional ---");
            repo.findById("ORD-104").ifPresentOrElse(
                    order -> System.out.println("Found: " + order),
                    () -> System.out.println("Order not found.")
            );
            System.out.println("Missing lookup fallback: " +
                    repo.findById("ORD-999").map(OrderRecord::getOrderId).orElse("Not Present"));

            processor.writeSummaryReport(reportFile, repo.findAll());
            System.out.println("\nReport written to: " + reportFile.toAbsolutePath());
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("Processing failed: " + ex.getMessage());
        }
    }
}