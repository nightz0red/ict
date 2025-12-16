package com.example.moneytransfer.service;

import com.example.moneytransfer.model.MoneyTransfer;
import com.example.moneytransfer.repository.MoneyTransferRepository;

import java.util.List;
import java.util.Optional;

public class TransferService {
    private final MoneyTransferRepository repo;

    public TransferService(MoneyTransferRepository repo) {
        this.repo = repo;
    }

    public MoneyTransfer create(String sender, String receiver, double amount, String status) {
        return repo.create(new MoneyTransfer(sender, receiver, amount, status));
    }

    public Optional<MoneyTransfer> getById(int id) {
        return repo.findById(id);
    }

    public List<MoneyTransfer> getAll() {
        return repo.findAll();
    }

    public MoneyTransfer update(int id, String sender, String receiver, double amount, String status) {
        MoneyTransfer t = new MoneyTransfer(sender, receiver, amount, status);
        t.setId(id);
        return repo.update(t);
    }

    public void delete(int id) {
        repo.delete(id);
    }
}
