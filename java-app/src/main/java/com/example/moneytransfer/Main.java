package com.example.moneytransfer;

import com.example.moneytransfer.config.AppConfig;
import com.example.moneytransfer.service.TransferService;

public class Main {
    public static void main(String[] args) {
        var repo = AppConfig.createRepository(AppConfig.RepoType.POSTGRES);
        // To change database from mongo to postgres or from postgres to mongo we just write instead of MONGO POSTGRES

        var service = new TransferService(repo);

        System.out.println("=== CREATE ===");
        service.create("KZ123", "KZ999", 150.00, "Completed");
        service.create("KZ555", "KZ777", 320.50, "Completed");

        System.out.println("\n=== READ ALL ===");
        service.getAll().forEach(System.out::println);

        System.out.println("\n=== UPDATE id=1 (если есть) ===");
        service.getById(1).ifPresent(t -> {
            service.update(1, t.getSenderAccount(), t.getReceiverAccount(), 999.99, "Updated");
            System.out.println("Updated!");
        });

        System.out.println("\n=== READ ALL AFTER UPDATE ===");
        service.getAll().forEach(System.out::println);

        System.out.println("\n=== DELETE id=2 (если есть) ===");
        service.delete(2);

        System.out.println("\n=== FINAL LIST ===");
        service.getAll().forEach(System.out::println);
    }
}
